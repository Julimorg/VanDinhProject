package com.example.common.dto.product.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

/**
 * Tao 1 Product (product line) kem theo 1 ProductVariant dau tien.
 * productType KHONG con la field client tu chon - server derive tu category.getType()
 * (xem ProductHelpClassService.checkSupplierCategoryAndSetThemIntoProduct), tranh bug
 * productType lech voi detail-table that su cua product.
 * Can them variant khac cho cung product nay (vd them Base B, them quy cach 18L) thi dung
 * CreateProductVariantReq qua endpoint rieng.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateProductReq {

    @NotBlank(message = "Tên sản phẩm không được trống")
    private String productName;

    private String productDescription;

    @NotBlank(message = "Nhà cung cấp không được trống")
    private String supplierId;

    @NotBlank(message = "Thành phần không được trống")
    private String categoryId;

    private MultipartFile[] productImage;

    // ── Variant đầu tiên ──────
    @NotBlank(message = "Mã sản phẩm (SKU) không được trống")
    private String sku;

    @NotNull(message = "Giá không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Giá phải lớn hơn 0")
    private BigDecimal price;

    @Min(value = 0, message = "Số lượng không được âm")
    private int quantity;

    private double discount;

    private String variantLabel;

    private String packSpec;

    private String unit;

    // ── Paint fields ──────
    private String colorId;
    private String surfaceType;

    // ── Tool fields────────
    private String toolType;
    private String toolSize;

    // ── Chemical fields
    private String chemicalType;

    // ── Extra specs  ───────────
    private String extraSpecs;

}
