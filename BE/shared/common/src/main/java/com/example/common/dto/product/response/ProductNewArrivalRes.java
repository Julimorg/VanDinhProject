package com.example.common.dto.product.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductNewArrivalRes {
    private String productId;
    private String productName;
    private String productDescription;
    private List<String> productImage;
    private String supplierName;
    private String categoryName;
    private BigDecimal minPrice;
    private LocalDateTime createAt;
}
