package com.example.service;

import com.example.common.dto.product.request.CreateProductReq;
import com.example.common.dto.product.request.CreateProductVariantReq;
import com.example.common.dto.product.request.UpdateProductQuantityReq;
import com.example.common.dto.product.request.UpdateProductReq;
import com.example.common.dto.product.request.UpdateProductVariantReq;
import com.example.common.dto.product.response.*;
import com.example.common.enums.ErrorCode;
import com.example.common.exception.AppException;
import com.example.common.interfaces.product.ProductInternalService;
import com.example.common.interfaces.product.ProductPublicService;
import com.example.common.service.FileUploadService;
import com.example.config.ProductSpecification;
import com.example.mapper.ProductMapper;
import com.example.mapper.ProductVariantMapper;
import com.example.persistence.entity.Product;
import com.example.persistence.entity.ProductVariant;
import com.example.repository.ProductRepository;
import com.example.repository.ProductVariantRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    private final ApplicationEventPublisher publisher;

    private final ProductSelfTypeService productSelfTypeService;

    private final ProductHelpClassService productHelpClassService;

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
        productRepository.deleteById(id);
        publisher.publishEvent(new SearchDeleteEvent("P_" + id));
        // TODO
        //  CONFIG ELASTICSEARCH
        //  elasticSearchService.delete("P_" + id);
    }
}
