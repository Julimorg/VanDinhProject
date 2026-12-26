// Cap nhat Product o muc "product line" (ten, mo ta, nha cung cap, danh muc, hinh anh).
// Gia/ton kho/SKU/trang thai gio nam o variant - dung IUpdateProductVariantRequest.
export type IUpdateProductRequest = {
  productName: string;
  productDescription?: string;
  productImage?: File[];
  supplierId: string;
  categoryId?: string;
};

export type IUpdateProductResponse = {
  productId: string;
  productName: string;
  productDescription: string;
  productImage: string[];
  supplierName: string;
  categoryName: string;
  createAt: string;
  updateAt: string;
};
