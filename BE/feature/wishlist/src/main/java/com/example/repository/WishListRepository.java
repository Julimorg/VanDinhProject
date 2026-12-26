package com.example.repository;

import com.example.persistence.entity.WishList;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface WishListRepository extends JpaRepository<WishList, String> {

    Page<WishList> findByUserId(String userId, Pageable pageable);

    Optional<WishList> findByUserIdAndVariantVariantId(String userId, String variantId);

    boolean existsByUserIdAndVariantVariantId(String userId, String variantId);

    void deleteByUserIdAndVariantVariantId(String userId, String variantId);

    @Query("SELECT COUNT(w) FROM WishList w WHERE w.variant.variantId = :variantId")
    long countByVariantId(@Param("variantId") String variantId);


}
