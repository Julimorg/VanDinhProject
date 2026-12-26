package com.example.common.dto.wishlist.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetWishList {
    private String wishListId;
    private String productId;
    private String variantId;
    private String productName;
    private String productDescription;

    private BigDecimal productPrice;
    private double discount;

    private List<String> productImage;
    private String variantLabel;
    private String packSpec;
    private String unit;

    private int productQuantity;

    private LocalDateTime createAt;
}
