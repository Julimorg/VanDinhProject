package com.example.common.dto.product.response;

import com.example.persistence.enumTable.ProducType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateProductRes {

    private String        productId;

    private String        productName;

    private ProducType productType;

    private List<String>  productImage;

    private String        supplierName;

    private String        categoryName;

    private ProductVariantRes variant;
}
