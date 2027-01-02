package com.example.mapper;

import com.example.common.dto.color.request.CreateAlbumReq;
import com.example.common.dto.color.request.CreateColorReq;
import com.example.common.dto.color.request.UpdateColorReq;
import com.example.common.dto.color.response.*;
import com.example.persistence.entity.Album;
import com.example.persistence.entity.Color;
import com.example.persistence.entity.Supplier;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ColorMapper {
    //* =========================== GET MAPPER ===========================
    GetColorRes toGetColorRes(Color color);

    GetColorWithSupplierRes toGetColorWithSupplier(Color color);

    SupplierInColorDetailRes toSupplierInColorDetailRes(Supplier supplier);

    Color toGetColorByIdWithInterface(Color color);

    @Mapping(source = "colorId", target = "colorId")
    @Mapping(source = "colorName", target = "colorName")
    GetColorDetailRes toGetColorDetailRes(Color color);


    @Mapping(source = "colorId", target = "colorId")
    @Mapping(source = "colorName", target = "colorName")
    @Mapping(source = "colorCode", target = "colorCode")
    GetColorRes toSearchColor(Color color);

    GetColorSummaryRes toColorSummary(Color color);

    @Mapping(target = "colors", ignore = true)
    GetAlbumWithColorRes toAlbumWithColors(Album album);

    //* =========================== CREATE MAPPER ===========================

    CreateColorRes toCreateColorRes(Color color);

    @Mapping(target = "colorImg", ignore = true)
    Color toCreateColorReq(CreateColorReq request);

    //* =========================== UPDATE MAPPER ===========================

    // IGNORE: field khong gui trong request (null) se giu nguyen gia tri cu trong DB thay vi
    // bi ghi de thanh null - UpdateColorReq co the chi gui 1 vai field khi sua.
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "colorImg", ignore = true)
    void toUpdateColor(@MappingTarget Color color, UpdateColorReq request);

    UpdateColorRes toUpdateColorRes(Color color);

}
