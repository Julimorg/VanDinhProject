package com.example.common.dto.product.response;

import com.example.persistence.enumTable.ProductStatusType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductVariantRes {
    private String variantId;
    private String productId;
    private String sku;
    private BigDecimal price;
    private int quantity;
    private double discount;
    private boolean isLowStock;
    private String variantLabel;
    private String packSpec;
    private String unit;
    private ProductStatusType status;

    private PaintDetailDto    paintDetail;
    private ToolDetailDto     toolDetail;
    private ChemicalDetailDto chemicalDetail;

    private LocalDateTime createAt;
    private LocalDateTime updateAt;
}
