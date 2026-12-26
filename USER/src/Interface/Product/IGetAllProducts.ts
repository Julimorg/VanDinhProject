export type ProducType = 'PAINT' | 'TOOL' | 'CHEMICAL' | 'OTHER';

//? Mot "product line" co the co nhieu variant (khac Base mau/quy cach dong goi) - danh sach chi
//? tra ve tong hop gia/ton kho qua cac variant, khong phai gia/ton kho cua 1 don vi ban cu the.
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
