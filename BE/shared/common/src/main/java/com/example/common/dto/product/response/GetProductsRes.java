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

    private String        productDescription;

    // Tom tat gia/ton kho qua tat ca cac variant - danh cho man hinh list, khong chi tiet tung variant.
    private int            variantCount;

    private BigDecimal    minPrice;

    private BigDecimal    maxPrice;

    private int            totalQuantity;

    // So variant dang ban (status = ONLINE) tren tong so variantCount - vd "3/5" cho biet con bao
    // nhieu variant da ngung ban ma khong phai mo tung variant de xem.
    private int            onlineVariantCount;

    // So variant con hang nhung da duoi nguong sap het (xem ProductVariantMapper.LOW_STOCK_THRESHOLD).
    private int            lowStockCount;

    // Muc giam gia cao nhat trong cac variant cua product nay (0 neu khong co variant nao giam gia).
    private double         maxDiscount;

    private String createAt;

    private String updateAt;

}

