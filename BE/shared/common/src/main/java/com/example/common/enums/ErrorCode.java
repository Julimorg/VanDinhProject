package com.example.common.enums;

import com.itextpdf.html2pdf.exceptions.Html2PdfException;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {
    // ======================= AUTH =======================
    UNAUTHENTICATED(
        "Unauthenticated! Please Login To Continue!",
        HttpStatus.UNAUTHORIZED
    ),
    UNAUTHORIZED(
        "Wrong Password or UserName! Please Check Again!",
        HttpStatus.UNAUTHORIZED
    ),
    BANNED("You have been banned!", HttpStatus.FORBIDDEN),
    ACCOUNT_LOCKED("Too many failed login attempts! Account is temporarily locked, please try again later.", HttpStatus.FORBIDDEN),
    INVALID_TOKEN("Invalid Token!", HttpStatus.UNAUTHORIZED),
    PASSWORD_MISMATCH("Password MissMatch!", HttpStatus.UNAUTHORIZED),
    RESOURCE_ACCESS_DENIED("You do not have permission to access this resource!", HttpStatus.FORBIDDEN),

    // ======================= EMAIL =======================
    EMAIL_SEND_FAILED("Email Send Failed!", HttpStatus.BAD_REQUEST),
    INVALID_OTP("Invalid OTP!", HttpStatus.BAD_REQUEST),
    OTP_EXPIRED("OTP Expired!", HttpStatus.BAD_REQUEST),
    OTP_NOT_VERIFIED("OTP has not been verified! Please verify OTP before changing password.", HttpStatus.BAD_REQUEST),
    OTP_ATTEMPTS_EXCEEDED("Too many wrong OTP attempts! Please request a new OTP.", HttpStatus.TOO_MANY_REQUESTS),
    INVALID_RESET_TOKEN("Invalid or missing reset token! Please verify OTP again.", HttpStatus.UNAUTHORIZED),
    EMAIL_EXISTED("Email Existed!", HttpStatus.BAD_REQUEST),

    // ======================= USER =======================
    USER_EXISTED("User Existed", HttpStatus.BAD_REQUEST),
    USERNAME_INVALID(
        "Username must be at least 3 characters",
        HttpStatus.BAD_REQUEST
    ),
    USER_PASSWORD_INVALID(
        "UserPassword must be at least 3 characters",
        HttpStatus.BAD_REQUEST
    ),
    USER_FIRSTNAME_INVALID(
        "UserFirstName must be at least 3 characters",
        HttpStatus.BAD_REQUEST
    ),
    USER_LASTNAME_INVALID(
        "UserLastName must be at least 3 characters",
        HttpStatus.BAD_REQUEST
    ),
    EMAIL_INVALID("Invalid Email Format", HttpStatus.BAD_REQUEST),
    PHONE_INVALID("Invalid Phone Number", HttpStatus.BAD_REQUEST),
    USER_NOT_EXISTED("User Not Existed", HttpStatus.NOT_FOUND),
    USER_HAS_ORDER_HISTORY(
        "Cannot delete this user: they still have order history (cascade delete would wipe it)!",
        HttpStatus.BAD_REQUEST
    ),
    EMAIl_EXISTED("Email Existed", HttpStatus.BAD_REQUEST),
    EMAIL_NOT_FOUND("Email Not Found", HttpStatus.NOT_FOUND),
    USER_NOT_FOUND("User Not Found", HttpStatus.NOT_FOUND),

    // ======================= ROLE =======================
    ROLE_NOT_FOUND("Role Not Found", HttpStatus.NOT_FOUND),

    // ======================= PRODUCT =======================
    PRODUCT_EXISTED("Product Existed", HttpStatus.BAD_REQUEST),
    PRODUCT_EXCEED_LIMIT(
        "Product Quantity is too high",
        HttpStatus.BAD_REQUEST
    ),
    PRODUCT_NOT_FOUND("Product Not Found", HttpStatus.NOT_FOUND),
    PRODUCT_NOT_EXIST("Product Not Exist", HttpStatus.BAD_REQUEST),
    PRODUCT_OUT_OF_STOCK("Product out of Stock!", HttpStatus.BAD_REQUEST),
    PRODUCT_CODE_DUPLICATED("Product Code Duplicated!", HttpStatus.BAD_REQUEST),
    PRODUCT_QUANTITY_CAN_NOT_BE_NEGATIVE(
        "Product Quantity Can Not Be Negative!",
        HttpStatus.BAD_REQUEST
    ),
    VARIANT_NOT_FOUND("Product Variant Not Found", HttpStatus.NOT_FOUND),
    VARIANT_SKU_DUPLICATED("Variant SKU Duplicated!", HttpStatus.BAD_REQUEST),
    VARIANT_HAS_DEPENDENTS(
        "Cannot delete this variant: it is still in someone's cart or wishlist!",
        HttpStatus.BAD_REQUEST
    ),
    CATEGORY_TYPE_MISMATCH(
        "New category does not match this product's current type!",
        HttpStatus.BAD_REQUEST
    ),
    PRODUCT_TYPE_FIELDS_REQUIRED(
        "Missing required fields for this product's type (paint/tool/chemical)!",
        HttpStatus.BAD_REQUEST
    ),
    // @Valid request field errors (message phai la ten enum nay, xem GlobalExceptionHandler)
    PRODUCT_NAME_REQUIRED("Product name must not be empty!", HttpStatus.BAD_REQUEST),
    SKU_REQUIRED("SKU must not be empty!", HttpStatus.BAD_REQUEST),
    PRICE_REQUIRED("Price must not be empty!", HttpStatus.BAD_REQUEST),
    PRICE_MUST_BE_POSITIVE("Price must be greater than 0!", HttpStatus.BAD_REQUEST),
    DISCOUNT_INVALID("Discount must be between 0 and 100!", HttpStatus.BAD_REQUEST),
    SUPPLIER_ID_REQUIRED("Supplier must not be empty!", HttpStatus.BAD_REQUEST),
    CATEGORY_ID_REQUIRED("Category must not be empty!", HttpStatus.BAD_REQUEST),
    // ======================= SUPPLIER =======================
    SUPPLIER_NOT_EXISTED("Supplier Not Existed", HttpStatus.BAD_REQUEST),
    SUPPLIER_EXISTED("Supplier Existed", HttpStatus.BAD_REQUEST),
    SUPPLIER_NOT_FOUND("Supplier Not Found", HttpStatus.NOT_FOUND),
    SUPPLIER_HAS_DEPENDENTS(
        "Cannot delete this supplier: there are still Products or Colors linked to it!",
        HttpStatus.BAD_REQUEST
    ),

    // ======================= COLOR =======================
    COLOR_NOT_EXISTED("Color Not Existed", HttpStatus.BAD_REQUEST),
    COLOR_NOT_FOUND("Color Not Found", HttpStatus.NOT_FOUND),
    COLOR_DOES_NOT_FIT_WITH_SUPPLIER(
        "Color Does Not Fit With Supplier",
        HttpStatus.CONFLICT
    ),
    ALBUM_NOT_FOUND("Album not found!", HttpStatus.NOT_FOUND),
    ALBUM_SUPPLIER_MISMATCH("Album and Supplier Mismatch !" , HttpStatus.CONFLICT),
    COLOR_HAS_DEPENDENTS(
        "Cannot delete this color: there are still product variants using it!",
        HttpStatus.BAD_REQUEST
    ),
    ALBUM_HAS_DEPENDENTS(
        "Cannot delete this album: there are still Colors linked to it!",
        HttpStatus.BAD_REQUEST
    ),
    // ErrorCode
    COLOR_IMPORT_FILE_EMPTY("Import File Is Empty", HttpStatus.BAD_REQUEST),
    COLOR_IMPORT_INVALID_FORMAT("Import File Format Is Invalid", HttpStatus.BAD_REQUEST),
    COLOR_IMPORT_DUPLICATE_IN_FILE("Duplicate Color Code Or Hex Code In Import File", HttpStatus.BAD_REQUEST),

    // ======================= CATEGORY =======================
    CATEGORY_NOT_EXISTED("Category Not Existed", HttpStatus.BAD_REQUEST),
    CATEGORY_EXISTED("Category Existed", HttpStatus.BAD_REQUEST),
    CATEGORY_NOT_FOUND("Category Not Found", HttpStatus.NOT_FOUND),
    CATEGORY_HAS_PRODUCTS(
        "Cannot delete this category: there are still Products linked to it!",
        HttpStatus.BAD_REQUEST
    ),

    // ======================= CART =======================
    CART_ITEM_NOT_FOUND("Cart Item Not Found", HttpStatus.BAD_REQUEST),
    CART_NOT_EXISTED("Cart Item Not Existed", HttpStatus.BAD_REQUEST),
    CART_NOT_FOUND("Cart Not Found", HttpStatus.NOT_FOUND),
    CART_EMPTY("Cart Empty", HttpStatus.BAD_REQUEST),
    INVALID_CART_TOTAL("Invalid Cart Total", HttpStatus.BAD_REQUEST),

    // ======================= ORDER =======================
    ORDER_NOT_FOUND("Order Not Found", HttpStatus.NOT_FOUND),
    ORDER_NOT_BELONG_TO_USER(
        "Order Not Belong To User",
        HttpStatus.BAD_REQUEST
    ),
    UNSUPPORTED_ORDER_STATUS(
        "Unsupported Order Status",
        HttpStatus.BAD_REQUEST
    ),
    INSUFFICIENT_STOCK("Insufficient Stock", HttpStatus.BAD_REQUEST),
    ORDER_ITEM_NOT_FOUND(" Order Item Not Found", HttpStatus.NOT_FOUND),
    ORDER_ALREADY_PROCESSED(
        "This order has already been Approved or Canceled and can no longer be changed!",
        HttpStatus.BAD_REQUEST
    ),
    UNSUPPORTED_PAYMENT_METHOD(
        "This payment method is not supported yet, please choose CASH or BANK_TRANSFER!",
        HttpStatus.BAD_REQUEST
    ),

    // ======================= WISHLIST =======================
    PRODUCT_EXISTED_IN_WISHLIST(
        "Product is existed in WishList",
        HttpStatus.BAD_REQUEST
    ),
    PRODUCT_NONE_EXISTED_IN_WISHLIST(
        "Product None Existed in WishList",
        HttpStatus.BAD_REQUEST
    ),

    // ======================= NOTIFICATION =======================
    NOTIFICATION_NOT_FOUND("Notification Not Found", HttpStatus.NOT_FOUND),
    USER_ID_REQUIRED("User Id Required", HttpStatus.BAD_REQUEST),
    NOTIFICATION_CONTENT_REQUIRED(
        "Notification Content Required",
        HttpStatus.BAD_REQUEST
    ),

    // ======================= INVENTORY =======================
    PURCHASE_ORDER_NOT_FOUND("Purchase Order Not Found", HttpStatus.NOT_FOUND),
    PURCHASE_STATUS_CHANGE(
        "Purchase Status Could Not Change Back ",
        HttpStatus.BAD_REQUEST
    ),

    // ======================= DIARY =======================
    DIARY_NOT_BELONG_TO_USER("Diary Not Belong To User", HttpStatus.NOT_FOUND),
    DIARY_ITEMS_NOT_FOUND("Diary Items Not Found", HttpStatus.NOT_FOUND),
    EXPORT_EXCEL_FILE_FAILED("Export Excel File Failed", HttpStatus.BAD_REQUEST),
    // ======================= PAYMENT =======================
    PAYMENT_NOT_FOUND("Payment Not Found", HttpStatus.NOT_FOUND),
    INVALID_PAYMENT_STATUS_TRANSITION(
        "This payment status is already final (Paid/Canceled) and can no longer be changed!",
        HttpStatus.BAD_REQUEST
    ),

    // ======================= PAYMENT =======================
    DIARY_NOT_FOUND("Diary Not Found", HttpStatus.NOT_FOUND),

    // ======================= IMPORT EXCEL FILE =======================
    EXCEL_FILE_EMPTY("Excel File Is Empty Or Invalid", HttpStatus.BAD_REQUEST),
    EXCEL_READ_FAILED("Failed To Read Excel File", HttpStatus.BAD_REQUEST),
    EXCEL_MISSING_REQUIRED_COLUMN("Excel File Is Missing Required Column(s)", HttpStatus.BAD_REQUEST),

    // ======================= CLOUDINARY =======================
    IMG_OVER_SIZE("Your Image is over size!", HttpStatus.BAD_REQUEST),
    FILE_NAME_INVALID("File Name Cannot Be Null Or Empty", HttpStatus.BAD_REQUEST),
    FILE_EXTENSION_NOT_ALLOWED("Only jpg, png, gif, bmp, webp Files Are Allowed", HttpStatus.BAD_REQUEST),

    // ======================= UNKNOWN =======================
    UNKNOWN_ERROR("Unknown Error", HttpStatus.INTERNAL_SERVER_ERROR),
    WRONG_PATH("Wrong Path", HttpStatus.BAD_REQUEST),
    INVALID_EXTRA_SPECS("Invalid Extra Specs", HttpStatus.BAD_REQUEST);

    private final String message;
    private final HttpStatusCode statusCode;

    ErrorCode(String message, HttpStatusCode statusCode) {
        this.message = message;
        this.statusCode = statusCode;
    }
}
