package com.example.mapper;

import com.example.common.dto.product.request.UpdateProductVariantReq;
import com.example.common.dto.product.response.ChemicalDetailDto;
import com.example.persistence.entity.ChemicalDetail;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ChemicalDetailMapper {

    ChemicalDetailDto toDto(ChemicalDetail chemicalDetail);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "variantId", ignore = true)
    @Mapping(target = "variant",   ignore = true)
    @Mapping(target = "extraSpecs", ignore = true)
    void updateChemicalDetailEntity(@MappingTarget ChemicalDetail chemicalDetail,
                                    UpdateProductVariantReq request);

}
