import type { ProducType } from './IGetAllProducts';
import type { ProductVariant } from './IProductVariant';

export type PublicProductDetail = {
  productId: string;
  productName: string;
  productDescription?: string;
  productType: ProducType;
  productImage: string[];
  supplierName: string;
  categoryName?: string;
  variants: ProductVariant[];
  createAt?: string;
  updateAt?: string;
}
