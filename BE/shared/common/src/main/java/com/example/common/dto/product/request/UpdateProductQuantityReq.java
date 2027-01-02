package com.example.common.dto.product.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Min;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateProductQuantityReq {
    @Min(value = 0, message = "PRODUCT_QUANTITY_CAN_NOT_BE_NEGATIVE")
    private int productQuantity;
}
