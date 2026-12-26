package com.example.common.dto.product.response;

import com.example.persistence.enumTable.ProducType;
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
public class GetProductsRes {
    private String        productId;

    private String        productName;

    private ProducType    productType;

    private List<String>  productImage;

    private String        supplierName;

    private String        categoryName;

    // Tom tat gia/ton kho qua tat ca cac variant - danh cho man hinh list, khong chi tiet tung variant.
    private int            variantCount;

    private BigDecimal    minPrice;

    private BigDecimal    maxPrice;

    private int            totalQuantity;

    private String createAt;

    private String updateAt;

}

