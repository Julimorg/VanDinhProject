import type { IGetAllProductResponse } from "../Interface/Product/IGetAllProducts";
import { canAddToCart, formatPrice, getAvailabilityMessage, getMaxOrderQuantity, getStockBadgeProps, getStockDisplayText, getStockStatus, isLowStock, isOutOfStock, isVeryLowStock, validateQuantity } from "../Utils/utils";

//? Danh sach san pham chi tra ve tong hop gia/ton kho qua cac variant (khong phai gia/ton kho
//? cua 1 don vi ban cu the) - moi tinh toan hien thi o day deu dua tren totalQuantity/minPrice/maxPrice.
export const useProductCardUtils = (product: IGetAllProductResponse) => {
  const quantity = product.totalQuantity;

  const formattedPrice =
    product.minPrice === product.maxPrice
      ? formatPrice(product.minPrice)
      : `${formatPrice(product.minPrice)} - ${formatPrice(product.maxPrice)}`;

  return {
    //? Status checks
    isOutOfStock: isOutOfStock(quantity),
    isLowStock: isLowStock(quantity),
    isVeryLowStock: isVeryLowStock(quantity),
    canAddToCart: canAddToCart(quantity),

    //? Display data
    stockStatus: getStockStatus(quantity),
    stockBadge: getStockBadgeProps(quantity),
    stockDisplayText: getStockDisplayText(quantity),
    availabilityMessage: getAvailabilityMessage(quantity),
    formattedPrice,

    //? Quantity limits
    maxOrderQuantity: getMaxOrderQuantity(quantity),

    //? Utility functions
    validateQuantity: (inputValue: number) => validateQuantity(inputValue, quantity),
  };
};
