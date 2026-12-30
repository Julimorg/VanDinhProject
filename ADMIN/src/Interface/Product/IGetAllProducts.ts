import { ProducType } from './ProducType';

// Danh sach san pham - tom tat gia/ton kho qua tat ca cac variant (xem chi tiet tung variant o IGetProductDetailResponse).
export type IGetAllProductResponse = {
    productId: string,

    productName: string,

    productType: ProducType,

    productImage: string[],

    supplierName: string,

    categoryName: string,

    productDescription: string | null,

    variantCount: number,

    minPrice: number,

    maxPrice: number,

    totalQuantity: number,

    // So bien the dang ban (status = ONLINE) tren tong so variantCount.
    onlineVariantCount: number,

    // So bien the con hang nhung sap het (xem BE LOW_STOCK_THRESHOLD).
    lowStockCount: number,

    // Muc giam gia cao nhat trong cac bien the (0 neu khong co bien the nao giam gia).
    maxDiscount: number,

    createAt: string,

    updateAt: string,
}
