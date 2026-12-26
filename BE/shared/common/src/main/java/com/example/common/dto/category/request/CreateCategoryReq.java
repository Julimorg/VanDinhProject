package com.example.common.dto.category.request;

import com.example.persistence.enumTable.ProducType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCategoryReq {
    private String categoryName;
    private String categoryDescription;
    private MultipartFile categoryImage;

    @NotNull(message = "Loại danh mục không được trống")
    private ProducType type;
}
