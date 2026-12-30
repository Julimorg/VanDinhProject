package com.example.service;

import com.example.common.dto.product.request.CreateProductReq;
import com.example.common.dto.product.request.CreateProductVariantReq;
import com.example.common.dto.product.request.UpdateProductVariantReq;
import com.example.common.enums.ErrorCode;
import com.example.common.exception.AppException;
import com.example.common.interfaces.color.ColorInternalService;
import com.example.mapper.ChemicalDetailMapper;
import com.example.mapper.PaintDetailMapper;
import com.example.mapper.ToolDetailMapper;
import com.example.persistence.entity.*;
import com.example.persistence.enumTable.ProducType;
import com.example.repository.ChemicalDetailRepository;
import com.example.repository.PaintDetailRepository;
import com.example.repository.ToolDetailRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * Tao/cap nhat detail-table (paint/tool/chemical) tuong ung voi mot ProductVariant, dua tren
 * productType cua Product cha. Moi detail gio gan vao variant (khong con gan vao product nua),
 * vi mau/dung tich la thuoc tinh rieng cua tung variant.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductSelfTypeService {

    private final ColorInternalService colorInternalService;

    private final PaintDetailRepository  paintDetailRepository;

    private final ToolDetailRepository toolDetailRepository;

    private final ChemicalDetailRepository chemicalDetailRepository;

    private final PaintDetailMapper paintDetailMapper;

    private final ChemicalDetailMapper  chemicalDetailMapper;

    private final ToolDetailMapper toolDetailMapper;

    private final ObjectMapper objectMapper;

    private Map<String, Object> parseExtraSpecs(String extraSpecsJson) {
        if (extraSpecsJson == null || extraSpecsJson.isBlank()) {
            return new HashMap<>();
        }
        try {
            return objectMapper.readValue(extraSpecsJson,
                    new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            throw new AppException(ErrorCode.INVALID_EXTRA_SPECS);
        }
    }

    private void requireColorFitsSupplier(Color color, Product product) {
        if (!color.getSupplier().getSupplierId().equals(product.getSupplier().getSupplierId())) {
            throw new AppException(ErrorCode.COLOR_DOES_NOT_FIT_WITH_SUPPLIER);
        }
    }

    /** Tao detail cho variant moi, dua tren productType cua product cha. Dung chung cho ca
     * CreateProductReq (variant dau tien) lan CreateProductVariantReq (them variant sau nay). */
    public void attachNewDetailByType(Product product,
                                      ProductVariant variant,
                                      String colorId,
                                      String surfaceType,
                                      String toolType,
                                      String toolSize,
                                      String chemicalType,
                                      String extraSpecsJson) {
        // colorId chi bat buoc khi san pham co mau co dinh/da dat ten (vd Bach Tuyet).
        // Son pha mau theo Base (A/B/C/D) khong co mau co dinh nen khong co colorId -
        // ma Base duoc luu o ProductVariant.variantLabel.
        Color color = StringUtils.hasText(colorId) ? colorInternalService.getColorById(colorId) : null;
        attachNewDetailByType(product, variant, color, surfaceType, toolType, toolSize, chemicalType, extraSpecsJson);
    }

    /** Ban entity-truc-tiep cua ham tren - dung khi caller (vd import Excel hang loat) da san co
     * Color trong cache cua rieng no, tranh phai fetch lai tung dong tu DB. */
    public void attachNewDetailByType(Product product,
                                      ProductVariant variant,
                                      Color color,
                                      String surfaceType,
                                      String toolType,
                                      String toolSize,
                                      String chemicalType,
                                      String extraSpecsJson) {
        switch (product.getProductType()) {
            case PAINT -> {
                if (!StringUtils.hasText(surfaceType)) {
                    throw new AppException(ErrorCode.PRODUCT_TYPE_FIELDS_REQUIRED);
                }
                if (color != null) {
                    requireColorFitsSupplier(color, product);
                }

                PaintDetail detail = PaintDetail.builder()
                        .variant(variant)
                        .color(color)
                        .surfaceType(surfaceType)
                        .extraSpecs(parseExtraSpecs(extraSpecsJson))
                        .build();
                paintDetailRepository.save(detail);
            }
            case TOOL -> {
                if (!StringUtils.hasText(toolType)) {
                    throw new AppException(ErrorCode.PRODUCT_TYPE_FIELDS_REQUIRED);
                }
                ToolDetail detail = ToolDetail.builder()
                        .variant(variant)
                        .toolType(toolType)
                        .size(toolSize)
                        .extraSpecs(parseExtraSpecs(extraSpecsJson))
                        .build();
                toolDetailRepository.save(detail);
            }
            case CHEMICAL -> {
                if (!StringUtils.hasText(chemicalType)) {
                    throw new AppException(ErrorCode.PRODUCT_TYPE_FIELDS_REQUIRED);
                }
                ChemicalDetail detail = ChemicalDetail.builder()
                        .variant(variant)
                        .chemicalType(chemicalType)
                        .extraSpecs(parseExtraSpecs(extraSpecsJson))
                        .build();
                chemicalDetailRepository.save(detail);
            }
            case OTHER -> {
                // Khong co detail-table ky thuat cho loai nay (vd do trang tri, heo dat...).
            }
        }
    }

    public void attachNewDetailByType(Product product, ProductVariant variant, CreateProductReq req) {
        attachNewDetailByType(product, variant, req.getColorId(), req.getSurfaceType(),
                req.getToolType(), req.getToolSize(), req.getChemicalType(), req.getExtraSpecs());
    }

    public void attachNewDetailByType(Product product, ProductVariant variant, CreateProductVariantReq req) {
        attachNewDetailByType(product, variant, req.getColorId(), req.getSurfaceType(),
                req.getToolType(), req.getToolSize(), req.getChemicalType(), req.getExtraSpecs());
    }

    public void updateDetailByType(Product product, ProductVariant variant, UpdateProductVariantReq request) {
        Color color = request.getColorId() != null ? colorInternalService.getColorById(request.getColorId()) : null;
        updateDetailByType(product, variant, request, color);
    }

    /** Ban entity-truc-tiep cua ham tren - dung khi caller (vd import Excel hang loat) da san co
     * Color trong cache cua rieng no, tranh phai fetch lai tung dong tu DB. */
    public void updateDetailByType(Product product, ProductVariant variant, UpdateProductVariantReq request, Color color) {
        switch (product.getProductType()) {
            case PAINT -> {
                PaintDetail detail = paintDetailRepository.findById(variant.getVariantId())
                        .orElseThrow(() -> new AppException(ErrorCode.VARIANT_NOT_FOUND));

                if (color != null) {
                    requireColorFitsSupplier(color, product);
                    detail.setColor(color);
                }

                paintDetailMapper.updatePaintDetailEntity(detail, request);

                if (request.getExtraSpecs() != null) {
                    detail.setExtraSpecs(parseExtraSpecs(request.getExtraSpecs()));
                }

                paintDetailRepository.save(detail);
            }
            case TOOL -> {
                ToolDetail detail = toolDetailRepository.findById(variant.getVariantId())
                        .orElseThrow(() -> new AppException(ErrorCode.VARIANT_NOT_FOUND));

                toolDetailMapper.updateToolDetailEntity(detail, request);

                if (request.getExtraSpecs() != null) {
                    detail.setExtraSpecs(parseExtraSpecs(request.getExtraSpecs()));
                }

                toolDetailRepository.save(detail);
            }
            case CHEMICAL -> {
                ChemicalDetail detail = chemicalDetailRepository.findById(variant.getVariantId())
                        .orElseThrow(() -> new AppException(ErrorCode.VARIANT_NOT_FOUND));

                chemicalDetailMapper.updateChemicalDetailEntity(detail, request);

                if (request.getExtraSpecs() != null) {
                    detail.setExtraSpecs(parseExtraSpecs(request.getExtraSpecs()));
                }

                chemicalDetailRepository.save(detail);
            }
            case OTHER -> {
                // Khong co detail-table ky thuat cho loai nay.
            }
        }
    }
}
