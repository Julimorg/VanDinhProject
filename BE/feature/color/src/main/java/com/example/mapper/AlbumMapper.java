package com.example.mapper;

import com.example.common.dto.color.request.CreateAlbumReq;
import com.example.common.dto.color.request.UpdateAlbumReq;
import com.example.common.dto.color.response.CreateAlbumRes;
import com.example.common.dto.color.response.GetListAlbumRes;
import com.example.common.dto.color.response.UpdateAlbumRes;
import com.example.persistence.entity.Album;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface AlbumMapper {

    //* =========================== GET MAPPER ===========================

    GetListAlbumRes toGetListAlbumRes(Album album);


    //* =========================== CREATE MAPPER ===========================

    @Mapping(target = "supplier.supplierId", source = "supplierId")
    Album toAlbum(CreateAlbumReq request);

    CreateAlbumRes toCreateAlbum(Album album);


    //* =========================== UPDATE MAPPER ===========================

    // IGNORE: field khong gui trong request (null) se giu nguyen gia tri cu, khong ghi de thanh null.
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void toUpdateAlbum(@MappingTarget Album album, UpdateAlbumReq request);

    UpdateAlbumRes toUpdateAlbumRes(Album album);

}
