import type { TypeDetailBase } from './IProductTypes';

export interface PaintDetailData extends TypeDetailBase {
  variantId?: string;
  colorId?: string;
  colorName?: string;
  colorCode?: string;
  hexCode?: string;
  surfaceType?: string;
}
