import type { PaintDetailData } from './IProductType/IPaintDetailt';
import type { ToolDetailData } from './IProductType/IToolDetail';
import type { ChemicalDetailData } from './IProductType/IChemicalDetail';

export type ProductStatusType = 'ONLINE' | 'ARCHIVED';

//? 1 ProductVariant = 1 don vi ban/ton kho thuc su (vd Base A - 5L) thuoc 1 product line.
export type ProductVariant = {
  variantId: string;
  productId: string;
  sku: string;
  price: number;
  quantity: number;
  discount: number;
  isLowStock: boolean;
  variantLabel?: string;
  packSpec?: string;
  unit?: string;
  status: ProductStatusType;
  paintDetail?: PaintDetailData;
  toolDetail?: ToolDetailData;
  chemicalDetail?: ChemicalDetailData;
  createAt?: string;
  updateAt?: string;
};
