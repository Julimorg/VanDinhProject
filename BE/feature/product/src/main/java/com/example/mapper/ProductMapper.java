package com.example.mapper;

import com.example.common.dto.product.request.CreateProductReq;
import com.example.common.dto.product.request.UpdateProductReq;
import com.example.common.dto.product.response.*;
import com.example.persistence.entity.Product;
import com.example.persistence.entity.ProductVariant;
import com.example.persistence.enumTable.ProductStatusType;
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

    //* Khong dung @AfterMapping o day: trong setup cua project nay (MapStruct 1.5.5.Final),
    //* callback @AfterMapping tren default-method ngay trong mapper interface khong duoc goi
    //* (da xac nhan qua class ProductMapperImpl sinh ra - fillNewArrivalPrice()/fillListAggregates()
    //* khong bao gio xuat hien trong ham duoc generate, du annotation va chu ky dung chuan). Goi
    //* thang tay trong default method thay vi dua vao MapStruct tu lifecycle-hook de chac chan
    //* chay duoc.
    @Mapping(source = "supplier.supplierName", target = "supplierName")
    @Mapping(source = "category.categoryName", target = "categoryName")
    @Mapping(target = "minPrice", ignore = true)
    ProductNewArrivalRes toGetProductNewArrivalResBase(Product product);

    default ProductNewArrivalRes toGetProductNewArrivalRes(Product product) {
        ProductNewArrivalRes res = toGetProductNewArrivalResBase(product);
        res.setMinPrice(minPriceOf(product));
        return res;
    }

    @Mapping(target = "productImage", ignore = true)
    Product toCreateProduct(CreateProductReq request);

    @Mapping(source = "supplier.supplierName", target = "supplierName")
    @Mapping(source = "category.categoryName", target = "categoryName")
    ProductRes toProductResponse(Product product);

    @Mapping(source = "supplier.supplierName", target = "supplierName")
    @Mapping(source = "category.categoryName", target = "categoryName")
    @Mapping(target = "variantCount",       ignore = true)
    @Mapping(target = "minPrice",           ignore = true)
    @Mapping(target = "maxPrice",           ignore = true)
    @Mapping(target = "totalQuantity",      ignore = true)
    @Mapping(target = "onlineVariantCount", ignore = true)
    @Mapping(target = "lowStockCount",      ignore = true)
    @Mapping(target = "maxDiscount",        ignore = true)
    GetProductsRes toGetProductsResponsesBase(Product products);

    default GetProductsRes toGetProductsResponses(Product products) {
        GetProductsRes res = toGetProductsResponsesBase(products);
        fillListAggregates(products, res);
        return res;
    }

    default void fillListAggregates(Product product, GetProductsRes res) {
        List<ProductVariant> variants = product.getVariants() == null ? List.of() : product.getVariants();
        res.setVariantCount(variants.size());
        res.setMinPrice(minPriceOf(product));
        res.setMaxPrice(variants.stream().map(ProductVariant::getPrice).filter(Objects::nonNull)
                .max(BigDecimal::compareTo).orElse(null));
        res.setTotalQuantity(variants.stream().mapToInt(ProductVariant::getQuantity).sum());
        res.setOnlineVariantCount((int) variants.stream()
                .filter(v -> v.getStatus() == ProductStatusType.ONLINE).count());
        res.setLowStockCount((int) variants.stream()
                .filter(v -> v.getQuantity() > 0 && v.getQuantity() <= ProductVariantMapper.LOW_STOCK_THRESHOLD)
                .count());
        res.setMaxDiscount(variants.stream().mapToDouble(ProductVariant::getDiscount).max().orElse(0));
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
