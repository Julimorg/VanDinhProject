package com.example.common.interfaces.importExcel;

import com.example.common.dto.ImportExcelFile.Request.ImportColumnReq;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.util.List;
import java.util.Map;

public interface ImportableExcel<T> {

    List<ImportColumnReq> getColumns();

    T mapRow(Map<String, String> rawRow, int rowNumber);

    List<String> validateRow(T data, int rowNumber);

    void saveAll(List<T> validData);

    default String getSheetName() {
        return "Sheet1";
    }

    //* Hook de them cac sheet tra cuu bo sung (vd danh sach danh muc/NCC/mau) vao file template.
    default void addReferenceSheets(XSSFWorkbook workbook) {
    }

}
