package com.example.persistence.entity;

import com.example.persistence.enumTable.ProducType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Product = 1 dong san pham ("Product line"), vd "NP WEATHERGUARD SIEU BONG".
 * Gia/ton kho/SKU/trang thai khong con nam o day nua - moi dong san pham co the co
 * nhieu ProductVariant (vd khac Base mau, khac quy cach dong goi), moi variant moi
 * la don vi ban/ton kho thuc su. Xem ProductVariant.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Product", indexes = {
        @Index(name = "idx_product_type" ,columnList = "product_type"),
        @Index(name = "idx_product_category",  columnList = "category_id"),
        @Index(name = "idx_product_supplier",  columnList = "supplier_id"),
        @Index(name = "idx_product_name",      columnList = "productName")
})
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String productId;

    @Version
    private Long version;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "product_description")
    private String productDescription;

    @ElementCollection
    private List<String> productImage = new ArrayList<>();

    // Luon duoc server derive tu category.getType() khi tao product (xem ProductHelpClassService) -
    // khong cho client tu set/doi truc tiep de tranh lech voi detail-table that su cua product.
    @Enumerated(EnumType.STRING)
    @Column(name = "product_type", nullable = false)
    private ProducType productType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Builder.Default
    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductVariant> variants = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "create_at", nullable = false)
    private LocalDateTime createAt;

    @UpdateTimestamp
    @Column(name = "update_at", nullable = false)
    private LocalDateTime updateAt;

}
