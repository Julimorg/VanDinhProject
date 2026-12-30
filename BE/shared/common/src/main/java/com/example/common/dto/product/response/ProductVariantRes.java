package com.example.common.dto.product.response;

import com.example.persistence.enumTable.ProductStatusType;
import com.fasterxml.jackson.annotation.JsonProperty;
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

    // @JsonProperty rõ ràng vì Jackson tự strip "is" khỏi tên getter boolean (isLowStock() ->
    // field JSON mặc định là "lowStock"), dễ gây lệch ngầm với FE nếu không khai báo rõ.
    @JsonProperty("isLowStock")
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
