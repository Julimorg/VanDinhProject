package com.example.common.interfaces.importExcel;

import com.example.common.dto.ImportExcelFile.Request.ImportColumnReq;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.util.List;
import java.util.Map;

public interface ImportableExcel<T> {

    List<ImportColumnReq> getColumns();

    T mapRow(Map<String, String> rawRow, int rowNumber);

    List<String> validateRow(T data, int rowNumber);

    //* Tra ve so dong THUC SU duoc luu (insert moi) - thuong bang validData.size(), nhung co the
    //* nho hon neu implementation chon bo qua mot so dong (vd da ton tai san trong DB) thay vi
    //* nem loi, de cho phep import lai cung 1 file nhieu lan ma khong bi chan boi du lieu da co.
    int saveAll(List<T> validData);

    default String getSheetName() {
        return "Sheet1";
    }

    //* Hook de them cac sheet tra cuu bo sung (vd danh sach danh muc/NCC/mau) vao file template.
    default void addReferenceSheets(XSSFWorkbook workbook) {
    }

    //* Hook chay 1 lan truoc khi doc tung dong (vd preload du lieu tra cuu de mapRow khong phai
    //* query lai tu dau cho moi dong - file vai nghin dong ma query lai moi dong se rat cham).
    default void beforeImport() {
    }

    //* Luon duoc goi sau khi import xong (ke ca khi loi) de don dep du lieu preload o beforeImport().
    default void afterImport() {
    }

}
