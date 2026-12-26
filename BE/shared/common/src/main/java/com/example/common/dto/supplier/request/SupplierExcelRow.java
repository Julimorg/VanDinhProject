package com.example.common.dto.supplier.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 1 dong Excel = 1 Supplier moi. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierExcelRow {

    private String supplierName;
    private String supplierAddress;
    private String supplierPhone;
    private String supplierEmail;
}
