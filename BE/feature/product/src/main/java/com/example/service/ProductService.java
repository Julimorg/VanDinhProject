package com.example.service;

import com.example.common.dto.product.request.CreateProductReq;
import com.example.common.dto.product.request.CreateProductVariantReq;
import com.example.common.dto.product.request.UpdateProductQuantityReq;
import com.example.common.dto.product.request.UpdateProductReq;
import com.example.common.dto.product.request.UpdateProductVariantReq;
import com.example.common.dto.product.response.*;
import com.example.common.enums.ErrorCode;
import com.example.common.exception.AppException;
import com.example.common.interfaces.cart.CartInternalService;
import com.example.common.interfaces.product.ProductInternalService;
import com.example.common.interfaces.product.ProductPublicService;
import com.example.common.interfaces.wishlist.WishlistInternalService;
import com.example.common.service.ExcelExportService;
import com.example.common.service.FileUploadService;
import com.example.config.ProductSpecification;
import com.example.mapper.ProductMapper;
import com.example.mapper.ProductVariantMapper;
import com.example.persistence.entity.Category;
import com.example.persistence.entity.Color;
import com.example.persistence.entity.Product;
import com.example.persistence.entity.ProductVariant;
import com.example.persistence.entity.Supplier;
import com.example.repository.ProductRepository;
import com.example.repository.ProductVariantRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.context.ApplicationEventPublisher;
import com.example.common.events.search.SearchIndexEvent;
import com.example.common.events.search.SearchDeleteEvent;

import java.util.ArrayList;
import java.util.List;


@Service
@Slf4j
@RequiredArgsConstructor
public class ProductService implements ProductPublicService {

    private final ProductRepository productRepository;

    private final ProductVariantRepository productVariantRepository;

    private final ProductMapper  productMapper;

    private final ProductVariantMapper productVariantMapper;

    private final ProductInternalService productQueryInternalService;

    private final FileUploadService fileUploadService;

    private final ExcelExportService excelExportService;

    private final ApplicationEventPublisher publisher;

    private final ProductSelfTypeService productSelfTypeService;

    private final ProductHelpClassService productHelpClassService;

    private final CartInternalService cartInternalService;

    private final WishlistInternalService wishlistInternalService;

    // Dung truoc khi xoa 1 variant - CartItem/WishList co FK that su toi ProductVariant, xoa
    // thang se 500 (DataIntegrityViolationException) neu con ai dang giu variant nay trong
    // gio/wishlist. Chan som bang check nay, giong pattern existsByCategoryId/existsBySupplierId
    // da co san o Category/Supplier.
    private boolean variantHasDependents(String variantId) {
        return cartInternalService.existsByVariantId(variantId)
                || wishlistInternalService.existsByVariantId(variantId);
    }

    @Override
    public List<ProductNewArrivalRes> getProductNewArrival() {

        var products = productQueryInternalService.findTop10ByOrderByCreateAtDesc();

        return products
                .stream()
                .map(productMapper::toGetProductNewArrivalRes)
                .toList();
    }

    @Override
    public List<GetProductSelectionRes> getProductSelection(String keyword,
                                                            String categoryName,
                                                            String supplierName,
                                                            String productType,
                                                            Double minPrice,
                                                            Double maxPrice) {
        Specification<Product> specification = ProductSpecification.from(
                ProductSpecification.ProductFilter.full(
                        keyword,
                        categoryName,
                        supplierName,
                        productType,
                        minPrice,
                        maxPrice
                )
        );
        return productRepository.findAll(specification)
                .stream()
                .map(productMapper::toGetProductSelection)
                .toList();
    }

    @Override
    public Page<GetProductsRes> getProducts(String keyword,
                                            String categoryName,
                                            String supplierName,
                                            String productType,
                                            Double minPrice,
                                            Double maxPrice,
                                            Pageable pageable) {
        Specification<Product> specification = ProductSpecification.from(
                ProductSpecification.ProductFilter.full(
                        keyword,
                        categoryName,
                        supplierName,
                        productType,
                        minPrice,
                        maxPrice
                )
        );

        return productRepository.findAll(specification, pageable).map(productMapper::toGetProductsResponses);
    }

    @Override
    public ProductRes getProductById(String id){
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        return productMapper.toProductResponse(product);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public CreateProductRes createProduct(CreateProductReq request) {

        if (request.getQuantity() > 10000000 ) {
            throw new AppException(ErrorCode.PRODUCT_EXCEED_LIMIT);
        }else if( request.getQuantity() <= 0) {
            throw new AppException(ErrorCode.PRODUCT_QUANTITY_CAN_NOT_BE_NEGATIVE);
        }

        if (productVariantRepository.existsBySku(request.getSku())) {
            throw new AppException(ErrorCode.VARIANT_SKU_DUPLICATED);
        }

        if (productRepository.existsByProductName(request.getProductName())) {
            throw new AppException(ErrorCode.PRODUCT_EXISTED);
        }

        Product product = productMapper.toCreateProduct(request);

        List<String> imageUrls = new ArrayList<>();

        if (request.getProductImage() != null && request.getProductImage().length > 0) {
            for (MultipartFile file : request.getProductImage()) {
                String url = fileUploadService
                        .uploadImageIfPresent(
                                file,
                                request.getProductName()
                        );
                if (url != null) {
                    imageUrls.add(url);
                }
            }
        }

        // Set supplier + category truoc - productType duoc derive tu category ngay trong buoc nay.
        productHelpClassService.checkSupplierCategoryAndSetThemIntoProduct(
                product,
                request.getSupplierId(),
                request.getCategoryId()
        );

        product.setProductImage(imageUrls);

        Product savedProduct = productRepository.save(product);

        ProductVariant variant = productVariantMapper.toCreateVariant(request);
        variant.setProduct(savedProduct);
        variant.setStatus(com.example.persistence.enumTable.ProductStatusType.ONLINE);
        ProductVariant savedVariant = productVariantRepository.save(variant);

        productSelfTypeService.attachNewDetailByType(savedProduct, savedVariant, request);

        // TODO
        //  CONFIG ELASTICSEARCH
        //  elasticSearchService.saveProduct(savedProduct);

        String image = (savedProduct.getProductImage() != null && !savedProduct.getProductImage().isEmpty())
                ? savedProduct.getProductImage().getFirst()
                : "https://placehold.net/default.png";

        publisher.publishEvent(SearchIndexEvent.builder()
                .id("P_" + savedProduct.getProductId())
                .type("PRODUCT")
                .entityId(savedProduct.getProductId())
                .name(savedProduct.getProductName())
                .image(image)
                .price(savedVariant.getPrice())
                .build());

        return CreateProductRes.builder()
                .productId(savedProduct.getProductId())
                .productName(savedProduct.getProductName())
                .productType(savedProduct.getProductType())
                .productImage(savedProduct.getProductImage())
                .supplierName(savedProduct.getSupplier() != null ? savedProduct.getSupplier().getSupplierName() : null)
                .categoryName(savedProduct.getCategory() != null ? savedProduct.getCategory().getCategoryName() : null)
                .variant(productVariantMapper.toDto(savedVariant))
                .build();
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public UpdateProductRes updateProduct(String productId,
                                          UpdateProductReq request){

        Product product = productRepository
                .findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        List<String> imageUrls = productHelpClassService.uploadImages(request);

        if (!imageUrls.isEmpty()) {
            product.setProductImage(imageUrls);
        }

        productMapper.updateProduct(product, request);

        productHelpClassService.checkSupplierCategoryAndSetThemIntoProductForUpdate(
                product,
                request.getSupplierId(),
                request.getCategoryId()
        );

        Product savedProduct = productRepository.save(product);

        // TODO
        //   CONFIG ELASTICSEARCH
        //   elasticSearchService.saveProduct(savedProduct);

        return productMapper.toUpdateProductRes(savedProduct);

    }

    @Transactional
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public ProductVariantRes createProductVariant(String productId, CreateProductVariantReq request) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        if (request.getQuantity() < 0) {
            throw new AppException(ErrorCode.PRODUCT_QUANTITY_CAN_NOT_BE_NEGATIVE);
        }

        if (productVariantRepository.existsBySku(request.getSku())) {
            throw new AppException(ErrorCode.VARIANT_SKU_DUPLICATED);
        }

        ProductVariant variant = productVariantMapper.toCreateVariant(request);
        variant.setProduct(product);
        variant.setStatus(com.example.persistence.enumTable.ProductStatusType.ONLINE);
        ProductVariant savedVariant = productVariantRepository.save(variant);

        productSelfTypeService.attachNewDetailByType(product, savedVariant, request);

        return productVariantMapper.toDto(savedVariant);
    }

    /** Ban "fast path" cua createProduct(), dung rieng cho import Excel hang loat: nhan thang
     * Supplier/Category/Color entity da duoc resolve san (vd tu cache cua ProductImportService)
     * thay vi tu fetch lai tung dong tu DB, va BO QUA cac check existsBySku/existsByProductName
     * - vi ProductImportService da tu kiem tra 2 dieu nay bang cache cua rieng no truoc khi goi
     * ham nay (xem ProductImportService.saveAll()). KHONG dung ham nay cho luong tao 1 san pham
     * rieng le (API /products) - luong do phai di qua createProduct() o tren de duoc kiem tra
     * day du. */
    @Transactional
    public Product createProductBulk(CreateProductReq request,
                                     com.example.persistence.entity.Supplier supplier,
                                     com.example.persistence.entity.Category category,
                                     com.example.persistence.entity.Color color) {

        if (request.getQuantity() > 10000000) {
            throw new AppException(ErrorCode.PRODUCT_EXCEED_LIMIT);
        } else if (request.getQuantity() <= 0) {
            throw new AppException(ErrorCode.PRODUCT_QUANTITY_CAN_NOT_BE_NEGATIVE);
        }

        Product product = productMapper.toCreateProduct(request);
        product.setProductImage(new ArrayList<>());

        productHelpClassService.checkSupplierCategoryAndSetThemIntoProduct(product, supplier, category);

        Product savedProduct = productRepository.save(product);

        ProductVariant variant = productVariantMapper.toCreateVariant(request);
        variant.setProduct(savedProduct);
        variant.setStatus(com.example.persistence.enumTable.ProductStatusType.ONLINE);
        ProductVariant savedVariant = productVariantRepository.save(variant);

        productSelfTypeService.attachNewDetailByType(savedProduct, savedVariant, color,
                request.getSurfaceType(), request.getToolType(), request.getToolSize(),
                request.getChemicalType(), request.getExtraSpecs());

        publisher.publishEvent(SearchIndexEvent.builder()
                .id("P_" + savedProduct.getProductId())
                .type("PRODUCT")
                .entityId(savedProduct.getProductId())
                .name(savedProduct.getProductName())
                .image("https://placehold.net/default.png")
                .price(savedVariant.getPrice())
                .build());

        return savedProduct;
    }

    /** Ban "fast path" cua createProductVariant() - xem javadoc cua createProductBulk() o tren. */
    @Transactional
    public ProductVariant createProductVariantBulk(Product product,
                                                   CreateProductVariantReq request,
                                                   com.example.persistence.entity.Color color) {

        if (request.getQuantity() < 0) {
            throw new AppException(ErrorCode.PRODUCT_QUANTITY_CAN_NOT_BE_NEGATIVE);
        }

        ProductVariant variant = productVariantMapper.toCreateVariant(request);
        variant.setProduct(product);
        variant.setStatus(com.example.persistence.enumTable.ProductStatusType.ONLINE);
        ProductVariant savedVariant = productVariantRepository.save(variant);

        productSelfTypeService.attachNewDetailByType(product, savedVariant, color,
                request.getSurfaceType(), request.getToolType(), request.getToolSize(),
                request.getChemicalType(), request.getExtraSpecs());

        return savedVariant;
    }

    /** Ban "fast path" cua updateProduct(), dung rieng cho import Excel hang loat khi 1 dong
     * trung SKU da co san: nhan thang Product/Supplier/Category entity da duoc resolve san (vd
     * tu cache cua ProductImportService) thay vi tu findById() lai tung dong tu DB. Ap dung PATCH
     * semantics (chi ghi de field nao request co gia tri, giu nguyen field con lai) thong qua
     * productMapper.updateProduct() - giong het nhu updateProduct() o tren. KHONG dung ham nay cho
     * luong sua 1 san pham rieng le (API /products/{id}) - luong do phai di qua updateProduct(). */
    @Transactional
    public Product updateProductBulk(Product product, UpdateProductReq request, Supplier supplier, Category category) {
        productMapper.updateProduct(product, request);
        productHelpClassService.checkSupplierCategoryAndSetThemIntoProductForUpdate(product, supplier, category);
        return productRepository.save(product);
    }

    /** Ban "fast path" cua updateProductVariant() - xem javadoc cua updateProductBulk() o tren. */
    @Transactional
    public ProductVariant updateProductVariantBulk(ProductVariant variant, UpdateProductVariantReq request, Color color) {
        if (request.getQuantity() != null && request.getQuantity() < 0) {
            throw new AppException(ErrorCode.PRODUCT_QUANTITY_CAN_NOT_BE_NEGATIVE);
        }

        productVariantMapper.updateVariantEntity(variant, request);
        productSelfTypeService.updateDetailByType(variant.getProduct(), variant, request, color);

        return productVariantRepository.save(variant);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public ProductVariantRes updateProductVariant(String variantId, UpdateProductVariantReq request) {

        ProductVariant variant = productVariantRepository.findById(variantId)
                .orElseThrow(() -> new AppException(ErrorCode.VARIANT_NOT_FOUND));

        if (request.getQuantity() != null && request.getQuantity() < 0) {
            throw new AppException(ErrorCode.PRODUCT_QUANTITY_CAN_NOT_BE_NEGATIVE);
        }

        if (request.getSku() != null && !request.getSku().equals(variant.getSku())
                && productVariantRepository.existsBySku(request.getSku())) {
            throw new AppException(ErrorCode.VARIANT_SKU_DUPLICATED);
        }

        productVariantMapper.updateVariantEntity(variant, request);

        productSelfTypeService.updateDetailByType(variant.getProduct(), variant, request);

        return productVariantMapper.toDto(productVariantRepository.save(variant));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public void deleteProductVariant(String variantId) {
        if (!productVariantRepository.existsById(variantId)) {
            throw new AppException(ErrorCode.VARIANT_NOT_FOUND);
        }
        if (variantHasDependents(variantId)) {
            throw new AppException(ErrorCode.VARIANT_HAS_DEPENDENTS);
        }
        productVariantRepository.deleteById(variantId);
    }

    @Override
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public UpdateProductQuantityRes updateProductQuantity(String id,
                                                          UpdateProductQuantityReq request){
        ProductVariant variant = productVariantRepository
                .findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.VARIANT_NOT_FOUND));


        if (request.getProductQuantity() < 0) {
            throw new AppException(ErrorCode.PRODUCT_QUANTITY_CAN_NOT_BE_NEGATIVE);
        }

        variant.setQuantity(request.getProductQuantity());

        ProductVariant saved = productVariantRepository.save(variant);

        return UpdateProductQuantityRes.builder()
                .variantId(saved.getVariantId())
                .productId(saved.getProduct().getProductId())
                .productName(saved.getProduct().getProductName())
                .sku(saved.getSku())
                .quantity(saved.getQuantity())
                .price(saved.getPrice())
                .updateAt(saved.getUpdateAt())
                .build();
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public void deleteProduct(String id){
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        // Xoa product se cascade xoa het variant cua no (Product.variants la CascadeType.ALL +
        // orphanRemoval) - neu bat ky variant nao dang trong gio/wishlist cua ai do thi DB se
        // bao FK violation (500). Chan som bang cach check tung variant truoc.
        boolean anyVariantHasDependents = product.getVariants().stream()
                .anyMatch(v -> variantHasDependents(v.getVariantId()));
        if (anyVariantHasDependents) {
            throw new AppException(ErrorCode.VARIANT_HAS_DEPENDENTS);
        }

        productRepository.deleteById(id);
        publisher.publishEvent(new SearchDeleteEvent("P_" + id));
        // TODO
        //  CONFIG ELASTICSEARCH
        //  elasticSearchService.delete("P_" + id);
    }

    //* 1 dong = 1 ProductVariant, cung cot voi template import (xem ProductImportService) de
    //* file xuat ra co the sua roi import lai duoc ngay neu can.
    @Transactional
    public byte[] exportProductsToExcel() {
        List<Product> products = productRepository.findAll(Sort.by(Sort.Direction.ASC, "productName"));

        List<String> headers = List.of(
                "Product ID", "Variant ID", "Tên sản phẩm", "SKU", "Giá", "Số lượng", "Giảm giá (%)", "Nhà cung cấp", "Danh mục",
                "Mô tả", "Phân loại variant", "Quy cách", "Đơn vị", "Màu sắc (Paint)", "Bề mặt (Paint)",
                "Loại dụng cụ (Tool)", "Kích thước (Tool)", "Loại hóa chất (Chemical)", "Trạng thái",
                "Ngày tạo", "Ngày cập nhật"
        );

        List<List<Object>> rows = new ArrayList<>();
        for (Product product : products) {
            String supplierName = product.getSupplier() != null ? product.getSupplier().getSupplierName() : "";
            String categoryName = product.getCategory() != null ? product.getCategory().getCategoryName() : "";

            for (ProductVariant variant : product.getVariants()) {
                String colorLabel = "";
                String surfaceType = "";
                String toolType = "";
                String toolSize = "";
                String chemicalType = "";

                if (variant.getPaintDetail() != null) {
                    surfaceType = nullSafe(variant.getPaintDetail().getSurfaceType());
                    if (variant.getPaintDetail().getColor() != null) {
                        var color = variant.getPaintDetail().getColor();
                        String colorSupplierName = color.getSupplier() != null ? color.getSupplier().getSupplierName() : "";
                        colorLabel = color.getColorName() + " (" + colorSupplierName + ")";
                    }
                } else if (variant.getToolDetail() != null) {
                    toolType = nullSafe(variant.getToolDetail().getToolType());
                    toolSize = nullSafe(variant.getToolDetail().getSize());
                } else if (variant.getChemicalDetail() != null) {
                    chemicalType = nullSafe(variant.getChemicalDetail().getChemicalType());
                }

                rows.add(List.of(
                        nullSafe(product.getProductId()),
                        nullSafe(variant.getVariantId()),
                        nullSafe(product.getProductName()),
                        nullSafe(variant.getSku()),
                        variant.getPrice() != null ? variant.getPrice() : "",
                        variant.getQuantity(),
                        variant.getDiscount(),
                        supplierName,
                        categoryName,
                        nullSafe(product.getProductDescription()),
                        nullSafe(variant.getVariantLabel()),
                        nullSafe(variant.getPackSpec()),
                        nullSafe(variant.getUnit()),
                        colorLabel,
                        surfaceType,
                        toolType,
                        toolSize,
                        chemicalType,
                        variant.getStatus() != null ? variant.getStatus().name() : "",
                        variant.getCreateAt() != null ? variant.getCreateAt() : "",
                        variant.getUpdateAt() != null ? variant.getUpdateAt() : ""
                ));
            }
        }

        return excelExportService.exportToExcel("Sản phẩm", headers, rows);
    }

    private String nullSafe(String value) {
        return value != null ? value : "";
    }
}
