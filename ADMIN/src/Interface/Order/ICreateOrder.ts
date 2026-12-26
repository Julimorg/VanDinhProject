export type ICreateOrderRequest = {
    id: string;
    shipAddress: string;
    paymentMethod: 'CASH' | 'VN_PAY' | 'PAY_PAL';
    orderItems: { variantId: string; quantity: number }[];
}

export type ICreateOrderResponse = {
    orderId: string;
    orderCode: string;
    orderStatus: string;
    orderAmount: number;
    shipAddress: string;
    firstName: string;
    createAt: string,
    updateAt: string,

}
