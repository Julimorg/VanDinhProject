package com.example.common.interfaces.supplier;
import com.example.persistence.entity.Supplier;
import com.example.common.dto.search.SupplierIndexData;
import java.util.Optional;
import java.util.List;

public interface SupplierInternalService {

    void validateSupplierExists(String supplierId);

    Supplier getSupplierById(String supplierID);

    Optional<Supplier> findBySupplierName(String supplierName);

    List<SupplierIndexData> fetchSuppliersForIndex();

    List<Supplier> getAllSuppliers();
}
