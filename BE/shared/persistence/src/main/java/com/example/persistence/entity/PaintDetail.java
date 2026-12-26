package com.example.persistence.entity;

import com.example.persistence.config.MapToJsonConverter;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "paint_detail", indexes = {
        @Index(name = "idx_surface_type", columnList = "surface_type"),
        @Index(name = "idx_paint_color_id", columnList = "color_id")
})
public class PaintDetail {

    @Id
    private String variantId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "variant_id")
    private ProductVariant variant;

    @Column(name = "surface_type")
    private String surfaceType;

    // Mau co dinh/da dat ten (vd Bach Tuyet, Mau Exel) - khong dung cho mau tint-base
    // (Base A/B/C/D) vi do la ma pha mau, duoc luu o ProductVariant.variantLabel.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "color_id")
    private Color color;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "extra_specs", columnDefinition = "JSON")
    @Convert(converter = MapToJsonConverter.class)
    private Map<String, Object> extraSpecs = new HashMap<>();
}
