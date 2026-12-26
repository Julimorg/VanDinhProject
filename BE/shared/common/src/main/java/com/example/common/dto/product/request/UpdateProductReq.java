package com.example.common.dto.product.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

/**
 * Cap nhat Product o muc "product line" (ten, mo ta, nha cung cap, danh muc, hinh anh).
 * Gia/ton kho/SKU/trang thai gio nam o variant - dung UpdateProductVariantReq qua endpoint rieng.
 * categoryId neu doi se bi tu choi (CATEGORY_TYPE_MISMATCH) khi category moi co type khac
 * productType hien tai cua product - xem ProductHelpClassService.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateProductReq {
    @NotBlank(message = "Tên sản phẩm không được trống")
    private String productName;

    private String productDescription;

    @NotBlank(message = "Nhà cung cấp không được trống")
    private String supplierId;

    private String categoryId;

    private MultipartFile[] productImage;
}
