package com.example.service;

import com.example.common.dto.ImportExcelFile.Request.ImportColumnReq;
import com.example.common.dto.product.request.CreateProductReq;
import com.example.common.dto.product.request.ProductExcelRow;
import com.example.common.interfaces.importExcel.ImportableExcel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductImportService implements ImportableExcel<ProductExcelRow> {

    private final ProductService productService;
    @Override
    public List<ImportColumnReq> getColumns() {
        return List.of(
                ImportColumnReq.builder().field("productName").header("Tên sản phẩm").required(true)
                        .note("Tên hiển thị của sản phẩm (product line)").sample("Sơn nước ngoại thất cao cấp").build(),
                ImportColumnReq.builder().field("sku").header("Mã sản phẩm (SKU)").required(true)
                        .note("Mã duy nhất, không được trùng với variant đã có").sample("SP-001").build(),
                ImportColumnReq.builder().field("price").header("Giá").required(true)
                        .note("Đơn vị VNĐ, phải lớn hơn 0").sample("150000").build(),
                ImportColumnReq.builder().field("quantity").header("Số lượng").required(true)
                        .note("Số nguyên, từ 1 đến 10.000.000").sample("100").build(),
                ImportColumnReq.builder().field("supplierId").header("Mã nhà cung cấp").required(true)
                        .note("Lấy mã tại màn hình Quản lý nhà cung cấp").sample("supplier-id-here").build(),
                ImportColumnReq.builder().field("categoryId").header("Mã danh mục").required(true)
                        .note("Loại sản phẩm (PAINT/TOOL/CHEMICAL/OTHER) được suy ra từ danh mục này")
                        .sample("category-id-here").build(),
                ImportColumnReq.builder().field("productDescription").header("Mô tả").required(false)
                        .sample("Sơn bền màu, chống thấm tốt").build(),
                ImportColumnReq.builder().field("discount").header("Giảm giá (%)").required(false)
                        .note("Từ 0 đến 100").sample("10").build(),
                ImportColumnReq.builder().field("variantLabel").header("Phân loại variant").required(false)
                        .note("Vd Base A, Trắng, Màu: Bạc...").sample("Base A").build(),
                ImportColumnReq.builder().field("packSpec").header("Quy cách").required(false)
                        .sample("5L").build(),
                ImportColumnReq.builder().field("unit").header("Đơn vị").required(false)
                        .sample("Lít").build(),
                ImportColumnReq.builder().field("colorId").header("Mã màu (Paint)").required(false)
                        .note("Bắt buộc nếu danh mục thuộc loại PAINT").sample("color-id-here").build(),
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

    @Override
    public ProductExcelRow mapRow(Map<String, String> rawRow, int rowNumber) {
        return ProductExcelRow.builder()
                .productName(rawRow.get("Tên sản phẩm"))
                .sku(rawRow.get("Mã sản phẩm (SKU)"))
                .price(parseBigDecimal(rawRow.get("Giá")))
                .quantity(parseInt(rawRow.get("Số lượng")))
                .supplierId(rawRow.get("Mã nhà cung cấp"))
                .categoryId(rawRow.get("Mã danh mục"))
                .productDescription(rawRow.get("Mô tả"))
                .discount(parseDouble(rawRow.get("Giảm giá (%)")))
                .variantLabel(rawRow.get("Phân loại variant"))
                .packSpec(rawRow.get("Quy cách"))
                .unit(rawRow.get("Đơn vị"))
                .colorId(rawRow.get("Mã màu (Paint)"))
                .surfaceType(rawRow.get("Bề mặt (Paint)"))
                .toolType(rawRow.get("Loại dụng cụ (Tool)"))
                .toolSize(rawRow.get("Kích thước (Tool)"))
                .chemicalType(rawRow.get("Loại hóa chất (Chemical)"))
                .extraSpecs(rawRow.get("Thông số thêm (JSON)"))
                .build();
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
        if (!StringUtils.hasText(row.getSupplierId())) errors.add("Mã nhà cung cấp không được trống");
        if (!StringUtils.hasText(row.getCategoryId())) errors.add("Mã danh mục không được trống");

        // Validate chi tiet theo loai (paint/tool/chemical) duoc thuc hien o ProductSelfTypeService
        // khi luu (createProduct) vi can tra cuu category.getType() moi biet loai thuc su.

        return errors;
    }

    @Override
    public void saveAll(List<ProductExcelRow> validData) {
        Set<String> skusInFile = new HashSet<>();

        for (ProductExcelRow row : validData) {
            if (!skusInFile.add(row.getSku())) {
                throw new RuntimeException("Mã sản phẩm (SKU) bị trùng trong file: " + row.getSku());
            }
            productService.createProduct(toCreateProductReq(row));
        }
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
                .discount(row.getDiscount())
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

    private double parseDouble(String value) {
        if (!StringUtils.hasText(value)) return 0;
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

}
