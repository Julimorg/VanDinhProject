package com.example.common.dto.category.response;

import com.example.persistence.enumTable.ProducType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCategoryRes {
    private String categoryId;
    private String categoryName;
    private String categoryDescription;
    private String categoryImage;
    private ProducType type;
    private LocalDateTime createAt;
}
