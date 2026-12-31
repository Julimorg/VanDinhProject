package com.example.service;

import org.springframework.security.access.prepost.PreAuthorize;
import com.example.common.dto.ImportExcelFile.Request.ImportColumnReq;
import com.example.common.dto.ImportExcelFile.Response.ImportSaveResult;
import com.example.common.dto.product.request.CreateProductReq;
import com.example.common.dto.product.request.CreateProductVariantReq;
import com.example.common.dto.product.request.ProductExcelRow;
import com.example.common.dto.product.request.UpdateProductReq;
import com.example.common.dto.product.request.UpdateProductVariantReq;
import com.example.common.enums.ErrorCode;
import com.example.common.exception.AppException;
import com.example.common.interfaces.category.CategoryInternalService;
import com.example.common.interfaces.color.ColorInternalService;
import com.example.common.interfaces.importExcel.ImportableExcel;
import com.example.common.interfaces.supplier.SupplierInternalService;
import com.example.persistence.entity.Category;
import com.example.persistence.entity.Color;
import com.example.persistence.entity.Product;
import com.example.persistence.entity.ProductVariant;
import com.example.persistence.entity.Supplier;
import com.example.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
public class ProductImportService implements ImportableExcel<ProductExcelRow> {

    private static final List<String> COMMON_UNITS = List.of(
            "Lít", "Kg", "Cái", "Thùng", "Hộp", "Cây", "Bộ", "Tuýp", "Thanh", "Bao", "Cuộn"
    );

    private final ProductService productService;
    private final ProductRepository productRepository;
    private final com.example.repository.ProductVariantRepository productVariantRepository;
    private final CategoryInternalService categoryInternalService;
    private final SupplierInternalService supplierInternalService;
    private final ColorInternalService colorInternalService;

    //* Cache tam thoi cho 1 lan import - mapRow() duoc goi cho tung dong (co the hang nghin dong),
    //* neu khong cache thi se query lai toan bo supplier/category/color tu dau cho MOI dong, rat
    //* cham tren file lon. ThreadLocal vi ProductImportService la singleton bean dung chung cho
    //* nhieu request - beforeImport()/afterImport() dam bao cache chi song trong dung 1 lan import.
    private final ThreadLocal<List<Supplier>> supplierCache = new ThreadLocal<>();
    private final ThreadLocal<List<Category>> categoryCache = new ThreadLocal<>();
    private final ThreadLocal<List<Color>> colorCache = new ThreadLocal<>();

    //* Cache rieng cho saveAll() - khac voi 3 cache tren (chi dung de resolve ten->id trong
    //* mapRow()), cache nay tranh N+1 o chinh buoc GHI: truoc day moi dong goi
    //* productService.createProduct()/createProductVariant(), ca 2 ham nay deu tu rieng query
    //* existsBySku()/findById() tu DB - tren file hang nghin dong thi thanh hang nghin round-trip
    //* toi DB, chinh la nguyen nhan import cham (thay duoc qua debug SQL log: 1 select truoc
    //* moi insert). Preload het 1 lan trong beforeImport(), cap nhat dan trong luc loop qua
    //* saveAll() (khong query lai DB giua chung). Rieng viec biet SKU nao da ton tai de
    //* update-thay-vi-insert duoc lam ngay dau saveAll() bang 1 query duy nhat theo dung tap SKU
    //* cua file dang import (xem saveAll()), khong preload o day vi co the rat lon so voi file.
    private final ThreadLocal<Map<String, Product>> productByNameCache = new ThreadLocal<>();

    @Override
    public void beforeImport() {
        List<Supplier> suppliers = supplierInternalService.getAllSuppliers();
        List<Category> categories = categoryInternalService.getAllCategories();
        List<Color> colors = colorInternalService.getAllColors();
        supplierCache.set(suppliers);
        categoryCache.set(categories);
        colorCache.set(colors);

        Map<String, Product> productsByName = new HashMap<>();
        for (Product product : productRepository.findAll()) {
            productsByName.putIfAbsent(product.getProductName(), product);
        }
        productByNameCache.set(productsByName);

        log.info("Preloaded import lookup cache: {} suppliers, {} categories, {} colors, {} products",
                suppliers.size(), categories.size(), colors.size(), productsByName.size());
    }

    @Override
    public void afterImport() {
        supplierCache.remove();
        categoryCache.remove();
        colorCache.remove();
        productByNameCache.remove();
    }

    private List<Supplier> allSuppliers() {
        List<Supplier> cached = supplierCache.get();
        return cached != null ? cached : supplierInternalService.getAllSuppliers();
    }

    private List<Category> allCategories() {
        List<Category> cached = categoryCache.get();
        return cached != null ? cached : categoryInternalService.getAllCategories();
    }

    private List<Color> allColors() {
        List<Color> cached = colorCache.get();
        return cached != null ? cached : colorInternalService.getAllColors();
    }

    //* Lay THANG entity tu cache theo id (allSuppliers()/allCategories()/allColors() da co san
    //* trong bo nho tu beforeImport()) - dung cho saveAll() de truyen entity thang vao
    //* ProductService.createProductBulk()/createProductVariantBulk(), tranh phai
    //* getSupplierById()/getCategory()/getColorById() query lai DB cho tung dong.
    private Supplier supplierById(String supplierId) {
        if (!StringUtils.hasText(supplierId)) return null;
        return allSuppliers().stream()
                .filter(s -> supplierId.equals(s.getSupplierId()))
                .findFirst()
                .orElseGet(() -> supplierInternalService.getSupplierById(supplierId));
    }

    private Category categoryById(String categoryId) {
        if (!StringUtils.hasText(categoryId)) return null;
        return allCategories().stream()
                .filter(c -> categoryId.equals(c.getCategoryId()))
                .findFirst()
                .orElseGet(() -> categoryInternalService.getCategory(categoryId));
    }

    private Color colorById(String colorId) {
        if (!StringUtils.hasText(colorId)) return null;
        return allColors().stream()
                .filter(c -> colorId.equals(c.getColorId()))
                .findFirst()
                .orElseGet(() -> colorInternalService.getColorById(colorId));
    }

    private Product findExistingProductByName(String productName) {
        Map<String, Product> cached = productByNameCache.get();
        if (cached != null) return cached.get(productName);
        return productRepository.findByProductName(productName).orElse(null);
    }

    @Override
    public List<ImportColumnReq> getColumns() {
        List<String> categoryLabels = allCategories().stream()
                .map(Category::getCategoryName)
                .filter(StringUtils::hasText)
                .distinct()
                .sorted()
                .toList();

        List<String> supplierLabels = allSuppliers().stream()
                .map(Supplier::getSupplierName)
                .filter(StringUtils::hasText)
                .distinct()
                .sorted()
                .toList();

        List<String> colorLabels = allColors().stream()
                .map(this::colorLabel)
                .distinct()
                .sorted()
                .toList();

        return List.of(
                ImportColumnReq.builder().field("productName").header("Tên sản phẩm").required(true)
                        .note("Tên hiển thị của sản phẩm (product line)").sample("Sơn nước ngoại thất cao cấp").build(),
                ImportColumnReq.builder().field("sku").header("Mã sản phẩm (SKU)").required(true)
                        .note("Mã duy nhất, không được trùng với variant đã có").sample("SP-001").build(),
                ImportColumnReq.builder().field("price").header("Giá").required(true)
                        .note("Đơn vị VNĐ, phải lớn hơn 0").sample("150000").build(),
                ImportColumnReq.builder().field("quantity").header("Số lượng").required(true)
                        .note("Số nguyên, từ 1 đến 10.000.000").sample("100").build(),
                ImportColumnReq.builder().field("supplierName").header("Nhà cung cấp").required(true)
                        .note("Chọn từ danh sách sổ xuống. Xem chi tiết tại sheet 'Nhà cung cấp'")
                        .options(supplierLabels)
                        .sample(supplierLabels.isEmpty() ? null : supplierLabels.get(0)).build(),
                ImportColumnReq.builder().field("categoryName").header("Danh mục").required(true)
                        .note("Chọn từ danh sách sổ xuống. Loại danh mục (PAINT/TOOL/CHEMICAL/OTHER) quyết định " +
                                "cột nào bên phải là bắt buộc — xem chi tiết tại sheet 'Danh mục'")
                        .options(categoryLabels)
                        .sample(categoryLabels.isEmpty() ? null : categoryLabels.get(0)).build(),
                ImportColumnReq.builder().field("productDescription").header("Mô tả").required(false)
                        .sample("Sơn bền màu, chống thấm tốt").build(),
                ImportColumnReq.builder().field("discount").header("Giảm giá (%)").required(false)
                        .note("Từ 0 đến 100").sample("10").build(),
                ImportColumnReq.builder().field("variantLabel").header("Phân loại variant").required(false)
                        .note("Vd Base A, Trắng, Màu: Bạc...").sample("Base A").build(),
                ImportColumnReq.builder().field("packSpec").header("Quy cách").required(false)
                        .sample("5L").build(),
                ImportColumnReq.builder().field("unit").header("Đơn vị").required(false)
                        .note("Có thể chọn trong danh sách gợi ý hoặc tự nhập đơn vị khác")
                        .options(COMMON_UNITS)
                        .sample("Lít").build(),
                ImportColumnReq.builder().field("colorName").header("Màu sắc (Paint)").required(false)
                        .note("Chỉ điền khi sản phẩm có màu cố định/đã đặt tên (vd Bạch Tuyết). " +
                                "Sơn pha màu theo Base (A/B/C/D) thì để trống cột này, ghi Base vào cột " +
                                "'Phân loại variant'. Chọn từ danh sách sổ xuống — xem chi tiết tại sheet 'Màu sắc'")
                        .options(colorLabels)
                        .build(),
                ImportColumnReq.builder().field("surfaceType").header("Bề mặt (Paint)").required(false)
                        .note("Bắt buộc nếu danh mục thuộc loại PAINT").sample("Mịn").build(),
                ImportColumnReq.builder().field("toolType").header("Loại dụng cụ (Tool)").required(false)
                        .note("Bắt buộc nếu danh mục thuộc loại TOOL").sample("Cọ sơn").build(),
                ImportColumnReq.builder().field("toolSize").header("Kích thước (Tool)").required(false)
                        .sample("5cm").build(),
                ImportColumnReq.builder().field("chemicalType").header("Loại hóa chất (Chemical)").required(false)
                        .note("Bắt buộc nếu danh mục thuộc loại CHEMICAL").sample("Dung môi pha sơn").build(),
                ImportColumnReq.builder().field("extraSpecs").header("Thông số thêm (JSON)").required(false)
                        .note("Định dạng JSON, ví dụ: {\"key\":\"value\"}. Bỏ trống nếu không có").build()
        );
    }

    //* "Tên màu (Nhà cung cấp)" - mau cua moi NCC co the trung ten nen can NCC de phan biet trong dropdown.
    private String colorLabel(Color color) {
        String supplierName = color.getSupplier() != null ? color.getSupplier().getSupplierName() : "";
        return color.getColorName() + " (" + supplierName + ")";
    }

    @Override
    public ProductExcelRow mapRow(Map<String, String> rawRow, int rowNumber) {
        String supplierLabel = rawRow.get("Nhà cung cấp");
        String categoryLabel = rawRow.get("Danh mục");
        String colorLabel = rawRow.get("Màu sắc (Paint)");

        return ProductExcelRow.builder()
                .productName(rawRow.get("Tên sản phẩm"))
                .sku(rawRow.get("Mã sản phẩm (SKU)"))
                .price(parseBigDecimal(rawRow.get("Giá")))
                .quantity(parseInt(rawRow.get("Số lượng")))
                .supplierId(resolveSupplierId(supplierLabel))
                .categoryId(resolveCategoryId(categoryLabel))
                .productDescription(rawRow.get("Mô tả"))
                .discount(parseDouble(rawRow.get("Giảm giá (%)")))
                .variantLabel(rawRow.get("Phân loại variant"))
                .packSpec(rawRow.get("Quy cách"))
                .unit(rawRow.get("Đơn vị"))
                .colorId(resolveColorId(colorLabel))
                .surfaceType(rawRow.get("Bề mặt (Paint)"))
                .toolType(rawRow.get("Loại dụng cụ (Tool)"))
                .toolSize(rawRow.get("Kích thước (Tool)"))
                .chemicalType(rawRow.get("Loại hóa chất (Chemical)"))
                .extraSpecs(rawRow.get("Thông số thêm (JSON)"))
                .build();
    }

    private String resolveSupplierId(String supplierName) {
        if (!StringUtils.hasText(supplierName)) return null;
        List<Supplier> matches = allSuppliers().stream()
                .filter(s -> supplierName.trim().equalsIgnoreCase(s.getSupplierName()))
                .toList();
        if (matches.isEmpty()) {
            throw new RuntimeException("Không tìm thấy nhà cung cấp: " + supplierName);
        }
        if (matches.size() == 1) {
            return matches.get(0).getSupplierId();
        }
        // Ten nha cung cap bi trung (du lieu cu con sot lai) -> uu tien ban ghi tao som nhat,
        // vi day thuong la ban ghi goc, con cac ban ghi trung sau thuong la du lieu import lai bi rong.
        Supplier oldest = matches.stream()
                .min(Comparator.comparing(Supplier::getCreateAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .orElseThrow();
        log.warn("Ten nha cung cap '{}' bi trung cho {} ban ghi, chon ban ghi tao som nhat (id={})",
                supplierName, matches.size(), oldest.getSupplierId());
        return oldest.getSupplierId();
    }

    private String resolveCategoryId(String categoryName) {
        if (!StringUtils.hasText(categoryName)) return null;
        List<Category> matches = allCategories().stream()
                .filter(c -> categoryName.trim().equalsIgnoreCase(c.getCategoryName()))
                .toList();
        if (matches.isEmpty()) {
            throw new RuntimeException("Không tìm thấy danh mục: " + categoryName);
        }
        if (matches.size() > 1) {
            throw new RuntimeException("Tên danh mục '" + categoryName + "' bị trùng cho nhiều danh mục, " +
                    "vui lòng đổi tên cho rõ ràng trước khi import");
        }
        return matches.get(0).getCategoryId();
    }

    private String resolveColorId(String colorLabelValue) {
        if (!StringUtils.hasText(colorLabelValue)) return null;
        List<Color> matches = allColors().stream()
                .filter(c -> colorLabelValue.trim().equalsIgnoreCase(colorLabel(c)))
                .toList();
        if (matches.isEmpty()) {
            throw new RuntimeException("Không tìm thấy màu: " + colorLabelValue);
        }
        return matches.get(0).getColorId();
    }

    @Override
    public List<String> validateRow(ProductExcelRow row, int rowNumber) {
        List<String> errors = new ArrayList<>();

        if (!StringUtils.hasText(row.getProductName())) errors.add("Tên sản phẩm không được trống");
        if (!StringUtils.hasText(row.getSku())) errors.add("Mã sản phẩm (SKU) không được trống");
        if (row.getPrice() == null || row.getPrice().compareTo(BigDecimal.ZERO) <= 0)
            errors.add("Giá phải lớn hơn 0");
        if (row.getQuantity() <= 0 || row.getQuantity() > 10_000_000)
            errors.add("Số lượng phải > 0 và <= 10.000.000");
        if (!StringUtils.hasText(row.getSupplierId())) errors.add("Nhà cung cấp không được trống");
        if (!StringUtils.hasText(row.getCategoryId())) errors.add("Danh mục không được trống");

        // Validate chi tiet theo loai (paint/tool/chemical) duoc thuc hien o ProductSelfTypeService
        // khi luu (createProduct) vi can tra cuu category.getType() moi biet loai thuc su.

        return errors;
    }

    @Override
    public ImportSaveResult saveAll(List<ProductExcelRow> validData) {
        Set<String> skusInFile = new HashSet<>();
        for (ProductExcelRow row : validData) {
            if (!skusInFile.add(row.getSku())) {
                throw new AppException(ErrorCode.VARIANT_SKU_DUPLICATED, "Mã sản phẩm (SKU) bị trùng trong file: " + row.getSku());
            }
        }

        //* Tim truoc CAC SKU cua file nay da ton tai san trong DB - 1 query duy nhat (JOIN FETCH
        //* san product) thay vi tung dong tu goi findBySku()/lazy-load product rieng le (N+1).
        //* Chi fetch dung tap SKU cua file dang import, khong preload toan bo bang nhu truoc day,
        //* vi file co the nho hon rat nhieu so voi tong so SKU trong DB.
        Map<String, ProductVariant> existingVariantBySku = productVariantRepository
                .findAllWithProductBySkuIn(skusInFile).stream()
                .collect(java.util.stream.Collectors.toMap(ProductVariant::getSku, v -> v));

        // Theo dung nghiep vu that: nhieu dong trong file co the cung 1 product line (vd
        // cung "NP WEATHERGUARD SIEU BONG" nhung khac Base/quy cach) - dong nao gap ten
        // san pham lan dau thi tao Product moi, dong sau cung ten thi gan them lam variant
        // cua product do (ca trong file lan product da co san tu truoc trong DB).
        Map<String, Product> productByName = new HashMap<>();
        int insertedCount = 0;
        int updatedCount = 0;

        for (ProductExcelRow row : validData) {
            ProductVariant existingVariant = existingVariantBySku.get(row.getSku());

            //* SKU nay da ton tai san trong DB - PATCH-update thong tin cua item do (product +
            //* variant) thay vi bo qua hoac bao loi "da ton tai", cho phep import lai CUNG 1 file
            //* nhieu lan (vd lan truoc bi timeout/dut giua chung, hoac file co thong tin can sua)
            //* ma khong can loc thu cong. Chi field nao o Excel co du lieu moi duoc ghi de - field
            //* nao de trong thi giu nguyen gia tri hien co trong DB (giong PATCH, khac PUT) - xem
            //* toUpdateProductReq()/toUpdateProductVariantReq() va NullValuePropertyMappingStrategy.IGNORE
            //* o ProductMapper/ProductVariantMapper.
            if (existingVariant != null) {
                Product existingProduct = existingVariant.getProduct();
                Color color = colorById(row.getColorId());
                Supplier supplier = supplierById(row.getSupplierId());
                Category category = categoryById(row.getCategoryId());

                productService.updateProductBulk(existingProduct, toUpdateProductReq(row), supplier, category);
                productService.updateProductVariantBulk(existingVariant, toUpdateProductVariantReq(row), color);

                productByName.put(existingProduct.getProductName(), existingProduct);
                updatedCount++;
                continue;
            }

            Product product = productByName.get(row.getProductName());
            if (product == null) {
                product = findExistingProductByName(row.getProductName());
            }

            Color color = colorById(row.getColorId());

            if (product == null) {
                Supplier supplier = supplierById(row.getSupplierId());
                Category category = categoryById(row.getCategoryId());
                Product created = productService.createProductBulk(toCreateProductReq(row), supplier, category, color);
                productByName.put(row.getProductName(), created);
            } else {
                productService.createProductVariantBulk(product, toCreateProductVariantReq(row), color);
                productByName.put(row.getProductName(), product);
            }
            insertedCount++;
        }
        return ImportSaveResult.builder().insertedCount(insertedCount).updatedCount(updatedCount).build();
    }

    private UpdateProductReq toUpdateProductReq(ProductExcelRow row) {
        return UpdateProductReq.builder()
                .productName(row.getProductName())
                .productDescription(StringUtils.hasText(row.getProductDescription()) ? row.getProductDescription() : null)
                .supplierId(row.getSupplierId())
                .categoryId(row.getCategoryId())
                .build();
    }

    private UpdateProductVariantReq toUpdateProductVariantReq(ProductExcelRow row) {
        return UpdateProductVariantReq.builder()
                .price(row.getPrice())
                .quantity(row.getQuantity())
                .discount(row.getDiscount())
                .variantLabel(StringUtils.hasText(row.getVariantLabel()) ? row.getVariantLabel() : null)
                .packSpec(StringUtils.hasText(row.getPackSpec()) ? row.getPackSpec() : null)
                .unit(StringUtils.hasText(row.getUnit()) ? row.getUnit() : null)
                .colorId(StringUtils.hasText(row.getColorId()) ? row.getColorId() : null)
                .surfaceType(StringUtils.hasText(row.getSurfaceType()) ? row.getSurfaceType() : null)
                .toolType(StringUtils.hasText(row.getToolType()) ? row.getToolType() : null)
                .toolSize(StringUtils.hasText(row.getToolSize()) ? row.getToolSize() : null)
                .chemicalType(StringUtils.hasText(row.getChemicalType()) ? row.getChemicalType() : null)
                .extraSpecs(StringUtils.hasText(row.getExtraSpecs()) ? row.getExtraSpecs() : null)
                .build();
    }

    private CreateProductVariantReq toCreateProductVariantReq(ProductExcelRow row) {
        return CreateProductVariantReq.builder()
                .sku(row.getSku())
                .price(row.getPrice())
                .quantity(row.getQuantity())
                .discount(row.getDiscount() != null ? row.getDiscount() : 0)
                .variantLabel(row.getVariantLabel())
                .packSpec(row.getPackSpec())
                .unit(row.getUnit())
                .colorId(row.getColorId())
                .surfaceType(row.getSurfaceType())
                .toolType(row.getToolType())
                .toolSize(row.getToolSize())
                .chemicalType(row.getChemicalType())
                .extraSpecs(row.getExtraSpecs())
                .build();
    }

    private CreateProductReq toCreateProductReq(ProductExcelRow row) {
        return CreateProductReq.builder()
                .productName(row.getProductName())
                .sku(row.getSku())
                .price(row.getPrice())
                .quantity(row.getQuantity())
                .supplierId(row.getSupplierId())
                .categoryId(row.getCategoryId())
                .productDescription(row.getProductDescription())
                .discount(row.getDiscount() != null ? row.getDiscount() : 0)
                .variantLabel(row.getVariantLabel())
                .packSpec(row.getPackSpec())
                .unit(row.getUnit())
                .colorId(row.getColorId())
                .surfaceType(row.getSurfaceType())
                .toolType(row.getToolType())
                .toolSize(row.getToolSize())
                .chemicalType(row.getChemicalType())
                .extraSpecs(row.getExtraSpecs())
                .build();
    }

    //* ============================ REFERENCE SHEETS ============================
    //* Them sheet tra cuu de admin biet loai cua tung danh muc / SDT nha cung cap / NCC cua tung mau
    //* trong luc dien file, thay vi phai mo app rieng de tra cuu.

    @Override
    public void addReferenceSheets(XSSFWorkbook workbook) {
        buildCategoryReferenceSheet(workbook);
        buildSupplierReferenceSheet(workbook);
        buildColorReferenceSheet(workbook);
    }

    private void buildCategoryReferenceSheet(XSSFWorkbook workbook) {
        Sheet sheet = workbook.createSheet("Danh mục");
        writeReferenceHeader(workbook, sheet, "Tên danh mục", "Loại (quyết định cột bắt buộc)");

        List<Category> categories = allCategories().stream()
                .sorted(Comparator.comparing(Category::getCategoryName, Comparator.nullsLast(String::compareTo)))
                .toList();

        int rowIdx = 1;
        for (Category category : categories) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(category.getCategoryName());
            row.createCell(1).setCellValue(category.getType() != null ? category.getType().name() : "");
        }
        sheet.setColumnWidth(0, 35 * 256);
        sheet.setColumnWidth(1, 25 * 256);
    }

    private void buildSupplierReferenceSheet(XSSFWorkbook workbook) {
        Sheet sheet = workbook.createSheet("Nhà cung cấp");
        writeReferenceHeader(workbook, sheet, "Tên nhà cung cấp", "Số điện thoại");

        List<Supplier> suppliers = allSuppliers().stream()
                .sorted(Comparator.comparing(Supplier::getSupplierName, Comparator.nullsLast(String::compareTo)))
                .toList();

        int rowIdx = 1;
        for (Supplier supplier : suppliers) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(supplier.getSupplierName());
            row.createCell(1).setCellValue(supplier.getSupplierPhone() != null ? supplier.getSupplierPhone() : "");
        }
        sheet.setColumnWidth(0, 35 * 256);
        sheet.setColumnWidth(1, 20 * 256);
    }

    private void buildColorReferenceSheet(XSSFWorkbook workbook) {
        Sheet sheet = workbook.createSheet("Màu sắc");
        writeReferenceHeader(workbook, sheet, "Giá trị dropdown (Màu sắc (Paint))", "Nhà cung cấp");

        List<Color> colors = allColors().stream()
                .sorted(Comparator.comparing(this::colorLabel))
                .toList();

        int rowIdx = 1;
        for (Color color : colors) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(colorLabel(color));
            row.createCell(1).setCellValue(color.getSupplier() != null ? color.getSupplier().getSupplierName() : "");
        }
        sheet.setColumnWidth(0, 40 * 256);
        sheet.setColumnWidth(1, 30 * 256);
    }

    private void writeReferenceHeader(XSSFWorkbook workbook, Sheet sheet, String... headers) {
        CellStyle headerStyle = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(font);
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        Row row = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
    }

    private BigDecimal parseBigDecimal(String value) {
        if (!StringUtils.hasText(value)) return null;
        try {
            return new BigDecimal(value.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int parseInt(String value) {
        if (!StringUtils.hasText(value)) return 0;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    //* Tra ve null (khong phai 0) khi o blank, de phan biet duoc "khong ghi gi" (giu nguyen gia
    //* tri hien co khi update) voi "ghi ro 0%" (xoa giam gia hien co) - xem ProductExcelRow.discount.
    private Double parseDouble(String value) {
        if (!StringUtils.hasText(value)) return null;
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

}
