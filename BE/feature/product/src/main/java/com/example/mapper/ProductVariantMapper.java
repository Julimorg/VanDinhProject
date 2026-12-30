package com.example.mapper;

import com.example.common.dto.product.request.CreateProductReq;
import com.example.common.dto.product.request.CreateProductVariantReq;
import com.example.common.dto.product.request.UpdateProductVariantReq;
import com.example.common.dto.product.response.ProductVariantRes;
import com.example.persistence.entity.ProductVariant;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        uses = {
                PaintDetailMapper.class,
                ToolDetailMapper.class,
                ChemicalDetailMapper.class
        }
)
public interface ProductVariantMapper {

    // Nguong de coi 1 variant la "sap het hang" (con hang nhung thap) - dung chung cho ca
    // ProductVariantRes.isLowStock va GetProductsRes.lowStockCount ben ProductMapper.
    int LOW_STOCK_THRESHOLD = 10;

    @Mapping(target = "productId",  source = "product.productId")
    @Mapping(target = "isLowStock", expression = "java(variant.getQuantity() > 0 && variant.getQuantity() <= LOW_STOCK_THRESHOLD)")
    @Mapping(target = "paintDetail",    source = "paintDetail")
    @Mapping(target = "toolDetail",     source = "toolDetail")
    @Mapping(target = "chemicalDetail", source = "chemicalDetail")
    ProductVariantRes toDto(ProductVariant variant);

    @Mapping(target = "variantId",   ignore = true)
    @Mapping(target = "version",     ignore = true)
    @Mapping(target = "product",     ignore = true)
    @Mapping(target = "status",      ignore = true)
    @Mapping(target = "paintDetail",     ignore = true)
    @Mapping(target = "toolDetail",      ignore = true)
    @Mapping(target = "chemicalDetail",  ignore = true)
    @Mapping(target = "lastNotified", ignore = true)
    @Mapping(target = "createAt",    ignore = true)
    @Mapping(target = "updateAt",    ignore = true)
    ProductVariant toCreateVariant(CreateProductReq request);

    @Mapping(target = "variantId",   ignore = true)
    @Mapping(target = "version",     ignore = true)
    @Mapping(target = "product",     ignore = true)
    @Mapping(target = "status",      ignore = true)
    @Mapping(target = "paintDetail",     ignore = true)
    @Mapping(target = "toolDetail",      ignore = true)
    @Mapping(target = "chemicalDetail",  ignore = true)
    @Mapping(target = "lastNotified", ignore = true)
    @Mapping(target = "createAt",    ignore = true)
    @Mapping(target = "updateAt",    ignore = true)
    ProductVariant toCreateVariant(CreateProductVariantReq request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "variantId",   ignore = true)
    @Mapping(target = "version",     ignore = true)
    @Mapping(target = "product",     ignore = true)
    @Mapping(target = "paintDetail",     ignore = true)
    @Mapping(target = "toolDetail",      ignore = true)
    @Mapping(target = "chemicalDetail",  ignore = true)
    @Mapping(target = "lastNotified", ignore = true)
    @Mapping(target = "createAt",    ignore = true)
    @Mapping(target = "updateAt",    ignore = true)
    void updateVariantEntity(@MappingTarget ProductVariant variant, UpdateProductVariantReq request);
}
