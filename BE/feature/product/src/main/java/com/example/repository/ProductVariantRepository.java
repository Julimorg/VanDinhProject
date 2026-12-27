package com.example.repository;

import com.example.persistence.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, String> {

    boolean existsBySku(String sku);

    List<ProductVariant> findByProductProductId(String productId);

    @Query("SELECT pv.sku FROM ProductVariant pv")
    List<String> findAllSkus();

}
