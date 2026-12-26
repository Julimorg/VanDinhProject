package com.example.mapper;

import com.example.common.dto.product.request.CreateProductReq;
import com.example.common.dto.product.request.UpdateProductReq;
import com.example.common.dto.product.response.*;
import com.example.persistence.entity.Product;
import com.example.persistence.entity.ProductVariant;
import org.mapstruct.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Mapper(
        componentModel = "spring",
        uses = {
                ProductVariantMapper.class
        }
)
public interface ProductMapper {

    //* =========================== GET MAPPER ===========================

    @Mapping(source = "supplier.supplierName", target = "supplierName")
    @Mapping(source = "category.categoryName", target = "categoryName")
    @Mapping(target = "minPrice", ignore = true)
    ProductNewArrivalRes toGetProductNewArrivalRes(Product product);

    @AfterMapping
    default void fillNewArrivalPrice(Product product, @MappingTarget ProductNewArrivalRes res) {
        res.setMinPrice(minPriceOf(product));
    }

    @Mapping(target = "productImage", ignore = true)
    Product toCreateProduct(CreateProductReq request);

    @Mapping(source = "supplier.supplierName", target = "supplierName")
    @Mapping(source = "category.categoryName", target = "categoryName")
    ProductRes toProductResponse(Product product);

    @Mapping(source = "supplier.supplierName", target = "supplierName")
    @Mapping(source = "category.categoryName", target = "categoryName")
    @Mapping(target = "variantCount",   ignore = true)
    @Mapping(target = "minPrice",       ignore = true)
    @Mapping(target = "maxPrice",       ignore = true)
    @Mapping(target = "totalQuantity",  ignore = true)
    GetProductsRes toGetProductsResponses(Product products);

    @AfterMapping
    default void fillListAggregates(Product product, @MappingTarget GetProductsRes res) {
        List<ProductVariant> variants = product.getVariants() == null ? List.of() : product.getVariants();
        res.setVariantCount(variants.size());
        res.setMinPrice(minPriceOf(product));
        res.setMaxPrice(variants.stream().map(ProductVariant::getPrice).filter(Objects::nonNull)
                .max(BigDecimal::compareTo).orElse(null));
        res.setTotalQuantity(variants.stream().mapToInt(ProductVariant::getQuantity).sum());
    }

    Product toGetProductByIdWithInterface(Product product);

    //* =========================== UPDATE MAPPER ===========================

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "productId",       ignore = true)
    @Mapping(target = "productType",     ignore = true)
    @Mapping(target = "productImage",    ignore = true)
    @Mapping(target = "supplier",        ignore = true)
    @Mapping(target = "category",        ignore = true)
    @Mapping(target = "variants",        ignore = true)
    @Mapping(target = "createAt",        ignore = true)
    @Mapping(target = "updateAt",        ignore = true)
    void updateProduct(@MappingTarget Product product, UpdateProductReq request);

    @Mapping(source = "supplier.supplierName", target = "supplierName")
    @Mapping(source = "category.categoryName", target = "categoryName")
    UpdateProductRes toUpdateProductRes(Product product);

    @Mapping(source = "supplier.supplierName", target = "supplierName")
    GetProductSelectionRes toGetProductSelection(Product product);

    default BigDecimal minPriceOf(Product product) {
        if (product.getVariants() == null) return null;
        return product.getVariants().stream()
                .map(ProductVariant::getPrice)
                .filter(Objects::nonNull)
                .min(BigDecimal::compareTo)
                .orElse(null);
    }
}
