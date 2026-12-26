package com.example.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "OrderItem", indexes = {
        @Index(name = "idx_orderitem_order", columnList = "order_id")
})
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String orderItemId;

    @Column
    private String productId;

    // Snapshot id cua ProductVariant duoc chon tai thoi diem dat hang (vd Base A, quy cach 5L).
    // Khong phai FK - OrderItem la snapshot, khong tham chieu song dong toi ProductVariant.
    @Column
    private String variantId;

    @Column
    private String productName;

    @Column
    private int productQuantity;

    @Column
    private String productCode;

    @ElementCollection
    private List<String> productImage;

    private String productVolume;

    private String productUnit;

    @Column
    private BigDecimal productPrice;

    private Double discount;

    private String colorName;

    private String categoryName;

    private int quantity;

    @Column
    private BigDecimal price;

    @CreationTimestamp
    private LocalDateTime createAt;

    @UpdateTimestamp
    private LocalDateTime updateAt;

    private LocalDateTime deletedAt;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

}
