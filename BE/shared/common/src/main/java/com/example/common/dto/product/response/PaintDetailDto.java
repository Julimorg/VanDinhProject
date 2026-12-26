package com.example.common.dto.product.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaintDetailDto {

    private String variantId;

    private String colorId;

    private String colorName;

    private String colorCode;

    private String hexCode;

    private String surfaceType;

    private Map<String, Object> extraSpecs;

}
