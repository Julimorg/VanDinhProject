package com.example.common.dto.product.request;

import com.example.persistence.enumTable.ProductStatusType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateProductVariantReq {

    private String sku;

    @DecimalMin(value = "0.0", inclusive = false, message = "PRICE_MUST_BE_POSITIVE")
    private BigDecimal price;

    @Min(value = 0, message = "PRODUCT_QUANTITY_CAN_NOT_BE_NEGATIVE")
    private Integer quantity;

    @Min(value = 0, message = "DISCOUNT_INVALID")
    @Max(value = 100, message = "DISCOUNT_INVALID")
    private Double discount;

    private String variantLabel;

    private String packSpec;

    private String unit;

    private ProductStatusType status;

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
