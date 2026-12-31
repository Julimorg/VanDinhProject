package com.example.service;

import org.springframework.security.access.prepost.PreAuthorize;
import com.example.common.dto.ImportExcelFile.Request.ImportColumnReq;
import com.example.common.dto.ImportExcelFile.Response.ImportSaveResult;
import com.example.common.dto.supplier.request.CreateSupplierReq;
import com.example.common.dto.supplier.request.SupplierExcelRow;
import com.example.common.interfaces.importExcel.ImportableExcel;
import com.example.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
public class SupplierImportService implements ImportableExcel<SupplierExcelRow> {

    private final SupplierService supplierService;
    private final SupplierRepository supplierRepository;

    @Override
    public List<ImportColumnReq> getColumns() {
        return List.of(
                ImportColumnReq.builder().field("supplierName").header("Tên nhà cung cấp").required(true)
                        .note("Tên hãng/nhà cung cấp, không nên trùng với nhà cung cấp đã có")
                        .sample("Nippon").build(),
                ImportColumnReq.builder().field("supplierAddress").header("Địa chỉ").required(false)
                        .sample("123 Nguyễn Trãi, Q.1, TP.HCM").build(),
                ImportColumnReq.builder().field("supplierPhone").header("Số điện thoại").required(false)
                        .note("Phải duy nhất trong hệ thống nếu có điền - để trống nếu chưa có")
                        .sample("0900000000").build(),
                ImportColumnReq.builder().field("supplierEmail").header("Email").required(false)
                        .note("Phải duy nhất trong hệ thống nếu có điền - để trống nếu chưa có")
                        .sample("contact@nippon.com").build()
        );
    }

    @Override
    public SupplierExcelRow mapRow(Map<String, String> rawRow, int rowNumber) {
        return SupplierExcelRow.builder()
                .supplierName(rawRow.get("Tên nhà cung cấp"))
                .supplierAddress(rawRow.get("Địa chỉ"))
                .supplierPhone(rawRow.get("Số điện thoại"))
                .supplierEmail(rawRow.get("Email"))
                .build();
    }

    @Override
    public List<String> validateRow(SupplierExcelRow row, int rowNumber) {
        List<String> errors = new ArrayList<>();

        if (!StringUtils.hasText(row.getSupplierName())) errors.add("Tên nhà cung cấp không được trống");
        else if (supplierRepository.existsBySupplierNameIgnoreCase(row.getSupplierName()))
            errors.add("Nhà cung cấp '" + row.getSupplierName() + "' đã tồn tại");

        if (StringUtils.hasText(row.getSupplierPhone()) && supplierRepository.existsBySupplierPhone(row.getSupplierPhone()))
            errors.add("Số điện thoại '" + row.getSupplierPhone() + "' đã được dùng bởi nhà cung cấp khác");

        if (StringUtils.hasText(row.getSupplierEmail()) && supplierRepository.existsBySupplierEmail(row.getSupplierEmail()))
            errors.add("Email '" + row.getSupplierEmail() + "' đã được dùng bởi nhà cung cấp khác");

        return errors;
    }

    @Override
    public ImportSaveResult saveAll(List<SupplierExcelRow> validData) {
        Set<String> namesInFile = new HashSet<>();
        Set<String> phonesInFile = new HashSet<>();
        Set<String> emailsInFile = new HashSet<>();

        for (SupplierExcelRow row : validData) {
            String normalizedName = row.getSupplierName().trim().toLowerCase();
            if (!namesInFile.add(normalizedName)) {
                throw new RuntimeException("Tên nhà cung cấp bị trùng trong file: " + row.getSupplierName());
            }
            if (StringUtils.hasText(row.getSupplierPhone()) && !phonesInFile.add(row.getSupplierPhone())) {
                throw new RuntimeException("Số điện thoại bị trùng trong file: " + row.getSupplierPhone());
            }
            if (StringUtils.hasText(row.getSupplierEmail()) && !emailsInFile.add(row.getSupplierEmail())) {
                throw new RuntimeException("Email bị trùng trong file: " + row.getSupplierEmail());
            }

            supplierService.createSupplier(CreateSupplierReq.builder()
                    .supplierName(row.getSupplierName())
                    .supplierAddress(row.getSupplierAddress())
                    .supplierPhone(row.getSupplierPhone())
                    .supplierEmail(row.getSupplierEmail())
                    .build());
        }
        return ImportSaveResult.allInserted(validData.size());
    }

    @Override
    public void addReferenceSheets(XSSFWorkbook workbook) {
        Sheet sheet = workbook.createSheet("Nhà cung cấp đã có");
        CellStyle headerStyle = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(font);
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Tên nhà cung cấp");
        header.createCell(1).setCellValue("SĐT");
        header.createCell(2).setCellValue("Email");
        for (int i = 0; i < 3; i++) header.getCell(i).setCellStyle(headerStyle);

        int rowIdx = 1;
        for (var supplier : supplierRepository.findAll().stream()
                .sorted((a, b) -> a.getSupplierName().compareToIgnoreCase(b.getSupplierName())).toList()) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(supplier.getSupplierName());
            row.createCell(1).setCellValue(supplier.getSupplierPhone() != null ? supplier.getSupplierPhone() : "");
            row.createCell(2).setCellValue(supplier.getSupplierEmail() != null ? supplier.getSupplierEmail() : "");
        }
        sheet.setColumnWidth(0, 35 * 256);
        sheet.setColumnWidth(1, 20 * 256);
        sheet.setColumnWidth(2, 30 * 256);
    }
}
