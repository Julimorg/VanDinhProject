package com.example.common.dto.product.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Them 1 variant moi vao 1 Product (product line) co san - vd them Base B, them quy cach 18L.
 * Loai detail (paint/tool/chemical) duoc suy ra tu productType cua Product cha, giong
 * CreateProductReq ban dau.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateProductVariantReq {

    @NotBlank(message = "Mã sản phẩm (SKU) không được trống")
    private String sku;

    @NotNull(message = "Giá không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Giá phải lớn hơn 0")
    private BigDecimal price;

    @Min(value = 0, message = "Số lượng không được âm")
    private int quantity;

    private double discount;

    private String variantLabel;

    private String packSpec;

    private String unit;

    // ── Paint fields ──────
    private String colorId;
    private String surfaceType;

    // ── Tool fields────────
    private String toolType;
    private String toolSize;

    // ── Chemical fields
    private String chemicalType;

    private String extraSpecs;
}
