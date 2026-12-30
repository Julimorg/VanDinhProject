package com.example.common.dto.product.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 1 dong Excel = 1 ProductVariant. Neu productName trung voi 1 dong truoc do trong cung file
 * (hoac trung 1 Product da co san trong DB) thi dong nay duoc gan them lam variant moi cua
 * product do, thay vi tao Product moi - xem ProductImportService.saveAll().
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

    // Nullable (khac voi quantity la primitive) de phan biet duoc "o blank" (null - giu nguyen
    // discount hien co khi update 1 item da ton tai) voi "nguoi dung ghi ro 0%" (0.0 - xoa giam
    // gia hien co). Xem ProductImportService.toUpdateProductVariantReq().
    private Double discount;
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
