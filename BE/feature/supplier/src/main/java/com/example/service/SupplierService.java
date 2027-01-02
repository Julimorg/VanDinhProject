package com.example.service;

import com.example.common.dto.supplier.request.CreateSupplierReq;
import com.example.common.dto.supplier.request.UpdateSupplierReq;
import com.example.common.dto.supplier.response.*;
import com.example.common.enums.ErrorCode;
import com.example.common.exception.AppException;
import com.example.common.interfaces.color.ColorInternalService;
import com.example.common.interfaces.product.ProductInternalService;
import com.example.common.interfaces.supplier.SupplierPublicService;
import com.example.common.service.ExcelExportService;
import com.example.common.service.FileUploadService;
import com.example.config.SupplierSpecification;
import com.example.mapper.SupplierMapper;
import com.example.persistence.entity.Supplier;
import com.example.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import com.example.common.events.search.SearchIndexEvent;
import com.example.common.events.search.SearchDeleteEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierService implements SupplierPublicService {

    private final SupplierRepository supplierRepository;

    private final ColorInternalService colorQueryInternalService;

    private final ProductInternalService productInternalService;

    private final SupplierMapper supplierMapper;

    private final FileUploadService fileUploadService;

    private final ExcelExportService excelExportService;

    private final ApplicationEventPublisher publisher;

    /* TODO ELASTIC-SEARCH
    * Nhớ config elastic search cho supplier
    * */

    @Override
    public List<GetSupplierSelectionRes> getSupplierSelection(String keyword){
        Specification<Supplier> spec = SupplierSpecification
                .supported((SupplierSpecification.SupplierFilter.keywordOnly(keyword)));

        return supplierRepository.findAll(spec)
                .stream()
                .map(supplier -> supplierMapper.toGetSuppliersSelection(supplier))
                .toList();
    }

    @Override
    public Page<GetSupplierRes> getSuppliers(String keyword, Pageable pageable){

        Specification<Supplier> spec = SupplierSpecification
                .from(SupplierSpecification
                        .SupplierFilter
                        .keywordOnly(keyword));

        return supplierRepository.findAll(spec,pageable)
                .map(supplier -> supplierMapper.toGetSuppliers(supplier));
    }

    @Override
    public GetSupplierDetailRes getSupplierDetailRes(String supplierId){

        return supplierMapper.toGetSupplierDetailRes(supplierRepository
                .findById(supplierId)
                .orElseThrow(() -> new RuntimeException(ErrorCode.SUPPLIER_NOT_FOUND.getMessage())));
    }

    @Override
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public CreateSupplierRes createSupplier(CreateSupplierReq request){

        if (supplierRepository.existsBySupplierNameIgnoreCase(request.getSupplierName())) {
            throw new AppException(ErrorCode.SUPPLIER_EXISTED);
        }

        var supplier = supplierMapper.toCreateSupplierReq(request);

        supplier.setSupplierImg(fileUploadService
                .uploadImageIfPresent(
                        request.getSupplierImg(),
                        supplier.getSupplierName())
        );

        supplier = supplierRepository.save(supplier);

//        elasticSearchService.saveSupplier(supplier);
        publisher.publishEvent(SearchIndexEvent.builder()
                .id("S_" + supplier.getSupplierId())
                .type("SUPPLIER")
                .entityId(supplier.getSupplierId())
                .name(supplier.getSupplierName())
                .image(supplier.getSupplierImg())
                .build());

        return supplierMapper.toCreateSupplierRes(supplier);
    }

    @Override
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public UpdateSupplierRes updateSupplier(String supplierId, UpdateSupplierReq request){

        Supplier supplier = supplierRepository.findById(supplierId).orElseThrow(()
                -> new RuntimeException("Supplier not found"));

        supplierMapper.toUpdateSupplierReq(supplier, request);

        // uploadImageIfPresent tra ve null khi khong co file moi - chi ghi de anh khi thuc su
        // co anh moi, tranh xoa mat anh cu luc sua cac field khac ma khong kem anh.
        String newSupplierImg = fileUploadService
                .uploadImageIfPresent(
                        request.getSupplierImg(),
                        supplier.getSupplierName());
        if (newSupplierImg != null) {
            supplier.setSupplierImg(newSupplierImg);
        }

        supplier = supplierRepository.save(supplier);
//        elasticSearchService.saveSupplier(supplier);
        publisher.publishEvent(SearchIndexEvent.builder()
                .id("S_" + supplier.getSupplierId())
                .type("SUPPLIER")
                .entityId(supplier.getSupplierId())
                .name(supplier.getSupplierName())
                .image(supplier.getSupplierImg())
                .build());

        return supplierMapper.toUpdateSupplierRes(supplier);

    }

    public byte[] exportSuppliersToExcel() {
        List<Supplier> suppliers = supplierRepository.findAll(Sort.by(Sort.Direction.ASC, "supplierName"));

        List<String> headers = List.of("ID", "Tên nhà cung cấp", "Địa chỉ", "Số điện thoại", "Email", "Ngày tạo", "Ngày cập nhật");
        List<List<Object>> rows = new ArrayList<>();
        for (Supplier supplier : suppliers) {
            rows.add(List.of(
                    nullSafe(supplier.getSupplierId()),
                    nullSafe(supplier.getSupplierName()),
                    nullSafe(supplier.getSupplierAddress()),
                    nullSafe(supplier.getSupplierPhone()),
                    nullSafe(supplier.getSupplierEmail()),
                    supplier.getCreateAt() != null ? supplier.getCreateAt() : "",
                    supplier.getUpdateAt() != null ? supplier.getUpdateAt() : ""
            ));
        }

        return excelExportService.exportToExcel("Nhà cung cấp", headers, rows);
    }

    private String nullSafe(String value) {
        return value != null ? value : "";
    }

    @Override
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public void deleteSupplier(String supplier_id){

        if(!supplierRepository.existsById(supplier_id)){
            throw new AppException(ErrorCode.SUPPLIER_NOT_FOUND);
        }

        // Tu choi xoa neu con Product hoac Color dang tham chieu supplier nay,
        // tranh mat du lieu do cascade delete.
        if (productInternalService.existsBySupplierId(supplier_id)
                || !colorQueryInternalService.findColorBySupplierId(supplier_id).isEmpty()) {
            throw new AppException(ErrorCode.SUPPLIER_HAS_DEPENDENTS);
        }

        supplierRepository.deleteById(supplier_id);
        publisher.publishEvent(new SearchDeleteEvent("S_" + supplier_id));
//        elasticSearchService.delete("S_" + supplier_id);
    }

}
