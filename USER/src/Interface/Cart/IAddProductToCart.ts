export type IAddProductToCartRequest = {
    variantId: string;
    quantity: number;
};

export type IAddProductToCartResponse = {
    cartId: string;
    userId: string;
    totalPrice: number;
    totalQuantity: number;
    createdAt: string;
    updatedAt: string;
    items: CartItemDetail[];
    createAt: string;
    updateAt: string;
};

export interface CartItemDetail {
    cartItemId: string;
    cartId: string;
    product: ProductForCartItem;
    createAt: string;
    updateAt: string;
}

//? Mot dong trong gio hang luon gan voi 1 ProductVariant cu the (vd Base A, 5L), khong phai
//? "product" chung chung - productQuantity o day la so luong trong gio, khong phai ton kho.
export interface ProductForCartItem {
    productId: string;
    variantId: string;
    productName: string;
    productImage: string[];
    variantLabel?: string;
    packSpec?: string;
    unit?: string;
    sku: string;
    productQuantity: number;
    discount: number;
    productPrice: number;
    categoryName?: string;
}
