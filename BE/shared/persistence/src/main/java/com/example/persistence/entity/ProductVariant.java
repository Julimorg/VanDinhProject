package com.example.persistence.entity;

import com.example.persistence.enumTable.ProductStatusType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ProductVariant = 1 dong gia/ton kho/SKU that su duoc ban (vd 1 dong trong bang gia Excel cua cua hang).
 * Nhieu variant cung thuoc 1 Product (product line) co the khac nhau o variantLabel (Base A/Trang/Mau Exel - Do...)
 * va/hoac packSpec+unit (5L, 18Kg, Thung 16Kg...). Detail ky thuat (PaintDetail/ToolDetail/ChemicalDetail)
 * gan vao variant, khong gan vao Product nua, vi mau/dung tich la thuoc tinh rieng cua tung variant.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "product_variant", indexes = {
        @Index(name = "idx_variant_product", columnList = "product_id"),
        @Index(name = "idx_variant_sku",     columnList = "sku")
})
public class ProductVariant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String variantId;

    // Optimistic locking: chan race condition khi nhieu request cung tru/cong quantity dong thoi
    // (v.d. 2 order duyet cung luc cho cung 1 variant) -> tranh ban vuot ton kho.
    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // Nhan phan biet variant trong cung 1 product line - vd "Base A", "Trang", "Mau: Bac, Do, Do Nau".
    // Tu do, khong rang buoc enum, vi cach dat nhan khac nhau theo tung hang/dong san pham.
    @Column(name = "variant_label")
    private String variantLabel;

    // Quy cach dong goi - vd "5L", "18Kg", "Thung 16Kg".
    @Column(name = "pack_spec")
    private String packSpec;

    // Don vi tinh - vd "Lit", "Kg", "Thung", "Binh", "Hop", "Bao".
    @Column(name = "unit")
    private String unit;

    @Column(name = "sku", nullable = false)
    private String sku;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "discount")
    private double discount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ProductStatusType status;

    @OneToOne(mappedBy = "variant", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private PaintDetail paintDetail;

    @OneToOne(mappedBy = "variant", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private ToolDetail toolDetail;

    @OneToOne(mappedBy = "variant", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private ChemicalDetail chemicalDetail;

    @Column(name = "last_notified")
    private LocalDateTime lastNotified;

    @CreationTimestamp
    @Column(name = "create_at", nullable = false)
    private LocalDateTime createAt;

    @UpdateTimestamp
    @Column(name = "update_at", nullable = false)
    private LocalDateTime updateAt;
}
