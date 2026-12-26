export type IUpdateOrderItemRequest = {
  orderItems: {
    orderItemId?: string;
    variantId: string;
    quantity: number;
  }[];
};

export type IUpdateOrderItemResponse = {
  orderItemId: string;
  quantity: number;
  price?: number;
  productName?: string;
  updateAt: string;
}[];
