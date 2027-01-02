package com.example.repository;

import com.example.persistence.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, String> {

    boolean existsBySku(String sku);

    Optional<ProductVariant> findBySku(String sku);

    List<ProductVariant> findByProductProductId(String productId);

    //* JOIN FETCH product de import Excel (ProductImportService) co the patch-update ca Product
    //* (supplier/category/mo ta) lan Variant cho cac dong trung SKU da co san, chi trong 1 query
    //* thay vi lazy-load product cho tung dong (N+1) hoac phai findById() rieng tung dong.
    @Query("SELECT pv FROM ProductVariant pv JOIN FETCH pv.product WHERE pv.sku IN :skus")
    List<ProductVariant> findAllWithProductBySkuIn(@Param("skus") Collection<String> skus);

}
