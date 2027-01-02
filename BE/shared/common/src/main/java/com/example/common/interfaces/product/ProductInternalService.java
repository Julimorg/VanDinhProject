package com.example.common.interfaces.product;

import com.example.persistence.entity.Color;
import com.example.persistence.entity.Product;
import com.example.persistence.entity.ProductVariant;
import com.example.common.dto.search.ProductIndexData;
import java.util.List;

public interface ProductInternalService {

    void  validateProductExistById(String productId);

    void saveProductData(Product product);

    List<Product> findTop10ByOrderByCreateAtDesc();

    List<Product> saveAllProductData(List<Product> products);

    Product getProductById(String productId);

    List<ProductIndexData> fetchProductsForIndex();

    boolean existsByCategoryId(String categoryId);

    boolean existsBySupplierId(String supplierId);

    boolean existsByColorId(String colorId);

    ProductVariant getVariantById(String variantId);

    void saveVariantData(ProductVariant variant);

    java.util.Optional<ProductVariant> findVariantBySku(String sku);

}
