// Cap nhat so luong ton kho cua 1 variant cu the (khong phai Product).
export type IUpdateProductQuantityRequest = {
    productQuantity: number,
}

export type IUpdateProductQuantityResponse = {
    variantId: string,
    productId: string,
    productName: string,
    sku: string,
    quantity: number,
    price: number,
    updateAt: string,
}
