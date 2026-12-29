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

    //* So dong bi bo qua vi da ton tai san (vd SKU trung voi du lieu da co trong DB) - cho phep
    //* import lai cung 1 file nhieu lan (vd sau khi lan truoc bi timeout giua chung) ma khong bi
    //* loi "da ton tai", chi insert tiep phan con thieu.
    private int skippedCount;

    private String message;

}
