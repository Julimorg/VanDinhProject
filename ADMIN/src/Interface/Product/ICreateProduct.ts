import { ProducType } from './ProducType';
import { IProductVariantRes } from './IProductVariant';

// Tao 1 Product (product line) kem theo 1 ProductVariant dau tien.
// productType KHONG con la field client tu chon - server tu suy ra tu category.getType().
export type ICreateProductRequest = {
  productName: string;
  productDescription?: string;
  productImage?: File[];
  supplierId: string;
  categoryId: string;

  // Variant dau tien
  sku: string;
  price: number;
  quantity: number;
  discount?: number;
  variantLabel?: string;
  packSpec?: string;
  unit?: string;

  // Paint fields
  colorId?: string;
  surfaceType?: string;

  // Tool fields
  toolType?: string;
  toolSize?: string;

  // Chemical fields
  chemicalType?: string;

  // Extra
  extraSpecs?: string;
};

export type ICreateProductResponse = {
  productId: string;
  productName: string;
  productType: ProducType;
  productImage: string[];
  supplierName: string;
  categoryName: string;
  variant: IProductVariantRes;
};
