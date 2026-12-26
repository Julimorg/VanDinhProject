export type IGetProductNewArrival = {
    productId: string,
    productName: string,
    productDescription: string,
    productImage: string[],
    supplierName: string,
    categoryName: string,
    minPrice: number,
    createAt: string,
}[];
