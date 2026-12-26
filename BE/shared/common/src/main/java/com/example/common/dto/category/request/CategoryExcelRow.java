package com.example.common.dto.category.request;

import com.example.persistence.enumTable.ProducType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 1 dong Excel = 1 Category moi. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryExcelRow {

    private String categoryName;
    private String categoryDescription;
    private ProducType type;
}
