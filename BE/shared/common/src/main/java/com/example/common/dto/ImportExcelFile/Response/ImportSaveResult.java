package com.example.common.dto.ImportExcelFile.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Ket qua cua ImportableExcel.saveAll() - thay the viec chi tra ve 1 so int de phan biet duoc
 * dong nao la INSERT moi va dong nao la UPDATE (vd Product import: 1 dong trung SKU da co san
 * thi duoc patch-update thay vi bi bo qua/loi - xem ProductImportService.saveAll()).
 * ExcelImportService dung insertedCount + updatedCount de tinh skippedCount va dung cho thong
 * bao tra ve FE (ImportSummaryRes).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImportSaveResult {

    private int insertedCount;

    private int updatedCount;

    public static ImportSaveResult allInserted(int count) {
        return ImportSaveResult.builder().insertedCount(count).updatedCount(0).build();
    }
}
