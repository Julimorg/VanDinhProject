package com.example.mapper;

import com.example.common.dto.product.request.UpdateProductVariantReq;
import com.example.common.dto.product.response.ToolDetailDto;
import com.example.persistence.entity.ToolDetail;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ToolDetailMapper {

    ToolDetailDto toDto(ToolDetail toolDetail);


    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "variantId", ignore = true)
    @Mapping(target = "variant",   ignore = true)
    @Mapping(target = "extraSpecs", ignore = true)
    @Mapping(target = "size",      source = "toolSize")
    void updateToolDetailEntity(@MappingTarget ToolDetail toolDetail,
                                UpdateProductVariantReq request);


}
