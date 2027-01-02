package com.example.common.dto.product.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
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

    @NotBlank(message = "SKU_REQUIRED")
    private String sku;

    @NotNull(message = "PRICE_REQUIRED")
    @DecimalMin(value = "0.0", inclusive = false, message = "PRICE_MUST_BE_POSITIVE")
    private BigDecimal price;

    @Min(value = 0, message = "PRODUCT_QUANTITY_CAN_NOT_BE_NEGATIVE")
    private int quantity;

    @Min(value = 0, message = "DISCOUNT_INVALID")
    @Max(value = 100, message = "DISCOUNT_INVALID")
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
