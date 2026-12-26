package com.example.common.service;

import com.example.common.dto.ImportExcelFile.Request.ImportColumnReq;
import com.example.common.interfaces.importExcel.ImportableExcel;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExcelImportServiceTest {

    @Test
    void generateTemplate_withLongOptionList_doesNotThrow() {
        List<String> longOptions = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            longOptions.add("Màu sắc test số " + i + " (Nhà cung cấp dài dòng số " + i + ")");
        }
        assertTrue(String.join(",", longOptions).length() > 255);

        ImportableExcel<String> importable = new ImportableExcel<>() {
            @Override
            public List<ImportColumnReq> getColumns() {
                return List.of(
                        ImportColumnReq.builder().field("a").header("Cột A").required(true).build(),
                        ImportColumnReq.builder().field("b").header("Cột màu").required(false)
                                .options(longOptions).build()
                );
            }

            @Override
            public String mapRow(Map<String, String> rawRow, int rowNumber) {
                return "";
            }

            @Override
            public List<String> validateRow(String data, int rowNumber) {
                return List.of();
            }

            @Override
            public void saveAll(List<String> validData) {
            }
        };

        byte[] bytes = assertDoesNotThrow(() -> new ExcelImportService().generateTemplate(importable));
        assertTrue(bytes.length > 0);
    }
}
