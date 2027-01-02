package com.example.service;

import com.example.common.dto.color.request.*;
import com.example.common.dto.color.response.*;
import com.example.common.enums.ErrorCode;
import com.example.common.exception.AppException;
import com.example.common.interfaces.color.ColorPublicService;
import com.example.common.interfaces.product.ProductInternalService;
import com.example.common.interfaces.supplier.SupplierInternalService;
import com.example.common.service.CloudinaryService;
import com.example.common.service.ExcelExportService;
import com.example.common.service.FileUploadService;
import com.example.config.ColorSpecification;
import com.example.mapper.AlbumMapper;
import com.example.mapper.ColorMapper;
import com.example.persistence.entity.Album;
import com.example.persistence.entity.Color;
import com.example.persistence.entity.Supplier;
import com.example.repository.AlbumRepository;
import com.example.repository.ColorRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class ColorService implements ColorPublicService {

    private final ColorRepository colorRepository;

    private final AlbumRepository albumRepository;

    private final ColorMapper  colorMapper;

    private final AlbumMapper albumMapper;

    private final CloudinaryService  cloudinaryService;

    private final SupplierInternalService supplierInternalService;

    private final ProductInternalService productInternalService;

    private final FileUploadService fileUploadService;

    private final ColorImportHandler colorImportHandler;

    private final ObjectMapper objectMapper;

    private final ExcelExportService excelExportService;

    @Override
    public List<GetColorWithSupplierRes> getColorWithSupplier(String supplierId){

        supplierInternalService.validateSupplierExists(supplierId);

        return colorRepository
                .findBySupplier_SupplierId(supplierId)
                .stream()
                .map(colorMapper::toGetColorWithSupplier)
                .toList();
    }

    @Override
    public Page<GetColorRes> getColorBySupplier(String keyword,
                                                String supplierId,
                                                Pageable pageable) {

        supplierInternalService.getSupplierById(supplierId);

        Specification<Color> spec = ColorSpecification.hasSupplierId(supplierId)
                .and(ColorSpecification.from(ColorSpecification.ColorFilter.of(keyword)));

        return colorRepository.findAll(spec, pageable)
                .map(colorMapper::toGetColorRes);
    }

    // API public (for-public/get-color) loc theo TEN nha cung cap chu khong phai ID - bo trong
    // thi khong loc (khong goi getSupplierById(null) nhu getColorBySupplier() se lam).
    @Override
    public Page<GetColorRes> getColorBySupplierName(String keyword, String supplierName, Pageable pageable) {

        String supplierId = null;
        if (StringUtils.hasText(supplierName)) {
            supplierId = supplierInternalService.findBySupplierName(supplierName)
                    .map(Supplier::getSupplierId)
                    .orElseThrow(() -> new AppException(ErrorCode.SUPPLIER_NOT_FOUND));
        }

        Specification<Color> spec = ColorSpecification.hasSupplierId(supplierId)
                .and(ColorSpecification.from(ColorSpecification.ColorFilter.of(keyword)));

        return colorRepository.findAll(spec, pageable)
                .map(colorMapper::toGetColorRes);
    }


    @Override
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_USER','ROLE_STAFF')")
    public GetColorDetailRes getColorDetail(String colorId){

        Color color = colorRepository.findById(colorId)
                .orElseThrow(() -> new RuntimeException("Color not found!"));

        return colorMapper.toGetColorDetailRes(color);
    }

    @Override
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public CreateColorRes createColor(CreateColorReq request){

        Supplier supplier = supplierInternalService
                .getSupplierById(request
                        .getSupplierId());

        Color color = colorMapper.toCreateColorReq(request);

        color.setSupplier(supplier);

        if(StringUtils.hasText(request.getAlbumId())){
            Album album = albumRepository.
                    findById(request.getAlbumId())
                    .orElseThrow(() -> new RuntimeException(String.valueOf(ErrorCode.ALBUM_NOT_FOUND)));

            if (!album.getSupplier().getSupplierId().equals(request.getSupplierId())) {
                throw new RuntimeException(String.valueOf(ErrorCode.ALBUM_SUPPLIER_MISMATCH));
            }

            color.setAlbum(album);
        }

        color.setColorImg(fileUploadService
                .uploadImageIfPresent(request.getColorImg(), request.getColorName()));

        color = colorRepository.save(color);

        return colorMapper.toCreateColorRes(color);
    }

    @Override
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public UpdateColorRes updateColor(String colorId, UpdateColorReq request) {

        Color color = colorRepository
                .findById(colorId)
                .orElseThrow(() -> new RuntimeException("Color not Found!"));

        // uploadImageIfPresent tra ve null khi khong co file moi - chi ghi de anh khi thuc su
        // co anh moi, tranh xoa mat anh cu luc sua cac field khac ma khong kem anh.
        String newColorImg = fileUploadService.uploadImageIfPresent(request.getColorImg(), request.getColorName());
        if (newColorImg != null) {
            color.setColorImg(newColorImg);
        }

        colorMapper.toUpdateColor(color, request);

        color = colorRepository.save(color);

        return colorMapper.toUpdateColorRes(color);

    }

    @Override
    public ImportColorRes importColorFromJson(MultipartFile files) {

        List<ColorImportItemReq> items;
        try {
            CreateImportJsonReq payload = objectMapper.readValue(files.getInputStream(), CreateImportJsonReq.class);
            items = payload.getColors();
        } catch (IOException e) {
            throw new AppException(ErrorCode.COLOR_IMPORT_INVALID_FORMAT);
        }

        if (items == null || items.isEmpty()) {
            throw new AppException(ErrorCode.COLOR_IMPORT_FILE_EMPTY);
        }

        // albumId la optional (giong Excel import) - truoc day check khong dieu kien nen
        // moi dong thieu albumId (hop le) deu bi bao ALBUM_NOT_FOUND.
        for( ColorImportItemReq i : items) {
            if (StringUtils.hasText(i.getAlbumId()) && !albumRepository.existsAlbumByAlbumId(i.getAlbumId())) {
                throw new AppException(ErrorCode.ALBUM_NOT_FOUND);
            }
        }

        List<String> errors = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            errors.addAll(colorImportHandler.validateRow(items.get(i), i + 1));
        }

        if (!errors.isEmpty()) {
            return ImportColorRes.builder()
                    .totalRows(items.size())
                    .successCount(0)
                    .success(false)
                    .errors(errors)
                    .build();
        }

        colorImportHandler.saveAll(items);

        return ImportColorRes.builder()
                .totalRows(items.size())
                .successCount(items.size())
                .success(true)
                .errors(List.of())
                .build();
    }

    @Override
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public void deleteColor(String colorId){
        if(!colorRepository.existsById(colorId)){
            throw new AppException(ErrorCode.COLOR_NOT_FOUND);
        }
        // Tu choi xoa neu con ProductVariant (paint) dang tham chieu mau nay, tranh 500 do
        // FK violation - giong pattern existsByCategoryId/existsBySupplierId.
        if (productInternalService.existsByColorId(colorId)) {
            throw new AppException(ErrorCode.COLOR_HAS_DEPENDENTS);
        }
        colorRepository.deleteById(colorId);
    }

    @Override
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public CreateAlbumRes createAlbum(CreateAlbumReq request) {

        Supplier supplier = supplierInternalService.getSupplierById(request.getSupplierId());

        Album album = albumMapper.toAlbum(request);

        album.setSupplier(supplier);

        Album saved = albumRepository.save(album);

        return albumMapper.toCreateAlbum(saved);
    }

    @Override
    public UpdateAlbumRes updateAlbum(String albumId, UpdateAlbumReq request) {

        Album album = albumRepository.findById(albumId)
                .orElseThrow( () -> new RuntimeException(String.valueOf(ErrorCode.ALBUM_NOT_FOUND)));

        albumMapper.toUpdateAlbum(album, request);

        Album saved = albumRepository.save(album);

        return albumMapper.toUpdateAlbumRes(saved);
    }

    @Override
    public List<GetListAlbumRes> getListAlbum() {
        return albumRepository
                .findAll()
                .stream()
                .map(c -> albumMapper.toGetListAlbumRes(c))
                .toList();
    }

    @Override
    public void deleteAlbum(String albumId) {
        if (!albumRepository.existsById(albumId)){
            throw new AppException(ErrorCode.ALBUM_NOT_FOUND);
        }

        // Tu choi xoa neu con Color dang tham chieu album nay, tranh 500 do FK violation.
        if (colorRepository.existsByAlbumAlbumId(albumId)) {
            throw new AppException(ErrorCode.ALBUM_HAS_DEPENDENTS);
        }

        albumRepository.deleteById(albumId);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportColorsToExcel() {
        List<Color> colors = colorRepository.findAllWithSupplier().stream()
                .sorted(Comparator.comparing(Color::getColorName, Comparator.nullsLast(String::compareTo)))
                .toList();

        List<String> headers = List.of(
                "ID", "Tên màu", "Mã màu", "Mã Hex", "Dòng màu", "Bộ sưu tập", "Kiểu hoàn thiện",
                "Kích hoạt", "Nhà cung cấp", "Supplier ID", "Album", "Album ID", "Ngày tạo", "Ngày cập nhật"
        );

        List<List<Object>> rows = new ArrayList<>();
        for (Color color : colors) {
            rows.add(List.of(
                    nullSafe(color.getColorId()),
                    nullSafe(color.getColorName()),
                    nullSafe(color.getColorCode()),
                    nullSafe(color.getHexCode()),
                    nullSafe(color.getColorFamily()),
                    nullSafe(color.getColorCollection()),
                    nullSafe(color.getFinishType()),
                    color.getIsActive() != null ? color.getIsActive() : true,
                    color.getSupplier() != null ? color.getSupplier().getSupplierName() : "",
                    color.getSupplier() != null ? nullSafe(color.getSupplier().getSupplierId()) : "",
                    color.getAlbum() != null ? color.getAlbum().getAlbumName() : "",
                    color.getAlbum() != null ? nullSafe(color.getAlbum().getAlbumId()) : "",
                    color.getCreateAt() != null ? color.getCreateAt() : "",
                    color.getUpdateAt() != null ? color.getUpdateAt() : ""
            ));
        }

        return excelExportService.exportToExcel("Màu sắc", headers, rows);
    }

    private String nullSafe(String value) {
        return value != null ? value : "";
    }

}
