package com.example.repository;

import com.example.persistence.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, String>, JpaSpecificationExecutor<Supplier> {

    boolean existsBySupplierPhone(String supplierPhone);

    boolean existsBySupplierEmail(String supplierEmail);

    boolean existsBySupplierNameIgnoreCase(String supplierName);

    Optional<Supplier> findBySupplierNameIgnoreCase(String supplierName);
}
