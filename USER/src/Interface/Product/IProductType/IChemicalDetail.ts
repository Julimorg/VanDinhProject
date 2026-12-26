import type { TypeDetailBase } from './IProductTypes';

export interface ChemicalDetailData extends TypeDetailBase {
  variantId?: string;
  chemicalType?: string;
}
