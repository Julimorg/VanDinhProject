package com.example.common.dto.product.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductForCartItem {
    private String productId;
    private String variantId;
    private String productName;
    private List<String> productImage;
    private String variantLabel;
    private String packSpec;
    private String unit;
    private String sku;
    // Luu y: day la so luong trong gio hang (cart quantity), khong phai ton kho cua variant.
    private int productQuantity;
    private double discount;
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private BigDecimal productPrice;
    private String categoryName;
}
