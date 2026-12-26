import type { TypeDetailBase } from './IProductTypes';

export interface ToolDetailData extends TypeDetailBase {
  variantId?: string;
  toolType?: string;
  size?: string;
}
