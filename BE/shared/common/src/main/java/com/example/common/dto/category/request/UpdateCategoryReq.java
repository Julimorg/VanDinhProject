package com.example.common.dto.category.request;

import com.example.persistence.enumTable.ProducType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateCategoryReq {
    private String categoryName;
    private String categoryDescription;
    private MultipartFile categoryImage;
    private ProducType type;
}
