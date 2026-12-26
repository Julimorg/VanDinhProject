package com.example.common.dto.product.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 1 dong Excel = 1 Product moi + 1 ProductVariant dau tien cua no (xem CreateProductReq).
 * Muon import nhieu variant cho cung 1 product line (vd nhieu Base/quy cach) can tao product
 * truoc roi dung endpoint "them variant" rieng - import excel hien chi ho tro tao moi, chua
 * gom nhieu dong thanh 1 product.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductExcelRow {

    private String productName;
    private String sku;
    private BigDecimal price;
    private int quantity;
    private String supplierId;
    private String categoryId;
    private String productDescription;
    private double discount;
    private String variantLabel;
    private String packSpec;
    private String unit;

    // ── Paint fields ──────
    private String colorId;
    private String surfaceType;

    // ── Tool fields ───────
    private String toolType;
    private String toolSize;

    // ── Chemical fields ───
    private String chemicalType;

    private String extraSpecs;

}
