package com.example.common.dto.ImportExcelFile.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportSummaryRes {

    private int importedCount;

    //* So dong da ton tai san (vd trung SKU) nhung duoc patch-update thong tin thay vi insert moi
    //* hoac bi bo qua - xem ProductImportService.saveAll().
    private int updatedCount;

    //* So dong bi bo qua vi da ton tai san va khong co gi de cap nhat - cho phep import lai cung
    //* 1 file nhieu lan (vd sau khi lan truoc bi timeout giua chung) ma khong bi loi "da ton tai".
    private int skippedCount;

    private String message;

}
