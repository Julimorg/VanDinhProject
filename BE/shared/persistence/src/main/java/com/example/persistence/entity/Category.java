package com.example.persistence.entity;


import com.example.persistence.enumTable.ProducType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Category")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String categoryId;
    private String categoryName;
    private String categoryDescription;
    private String categoryImage;

    // Discriminator: quyet dinh Product thuoc category nay se co detail-table nao
    // (PaintDetail/ToolDetail/ChemicalDetail) hoac khong co detail nao (OTHER).
    // Product.productType duoc server set tu day khi tao product, khong cho client tu chon.
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private ProducType type;

    @CreationTimestamp
    private LocalDateTime createAt;
    @UpdateTimestamp
    private LocalDateTime updateAt;

    // Khong cascade delete: xoa 1 Category khong duoc phep tu dong xoa cac Product dang thuoc category do.
    // CategoryService.deleteCategory() phai kiem tra va tu choi xoa neu con Product tham chieu.
    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private List<Product> products;
}
