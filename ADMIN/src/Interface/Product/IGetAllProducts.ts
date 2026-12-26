import { ProducType } from './ProducType';

// Danh sach san pham - tom tat gia/ton kho qua tat ca cac variant (xem chi tiet tung variant o IGetProductDetailResponse).
export type IGetAllProductResponse = {
    productId: string,

    productName: string,

    productType: ProducType,

    productImage: string[],

    supplierName: string,

    categoryName: string,

    variantCount: number,

    minPrice: number,

    maxPrice: number,

    totalQuantity: number,

    createAt: string,

    updateAt: string,
}
