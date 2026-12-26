package com.example.common.dto.product.request;

import com.example.persistence.enumTable.ProductStatusType;
import jakarta.validation.constraints.DecimalMin;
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

    @DecimalMin(value = "0.0", inclusive = false, message = "Giá phải lớn hơn 0")
    private BigDecimal price;

    @Min(value = 0, message = "Số lượng không được âm")
    private Integer quantity;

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
