import { IChemicalDetail } from './IProductType/IChemicalDetail';
import { IPaintDetail } from './IProductType/IPaintDetailt';
import { IToolDetail } from './IProductType/IToolDetail';

export type ProductStatusType = 'ONLINE' | 'ARCHIVED';

export type IProductVariantRes = {
    variantId: string;
    productId: string;
    sku: string;
    price: number;
    quantity: number;
    discount: number;
    isLowStock: boolean;
    variantLabel: string | null;
    packSpec: string | null;
    unit: string | null;
    status: ProductStatusType;

    paintDetail: IPaintDetail | null;
    toolDetail: IToolDetail | null;
    chemicalDetail: IChemicalDetail | null;

    createAt: string;
    updateAt: string;
};

// Them 1 variant moi vao 1 Product (product line) co san.
export type ICreateProductVariantRequest = {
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

    extraSpecs?: string;
};

export type IUpdateProductVariantRequest = {
    sku?: string;
    price?: number;
    quantity?: number;
    discount?: number;
    variantLabel?: string;
    packSpec?: string;
    unit?: string;
    status?: ProductStatusType;

    // Paint fields
    colorId?: string;
    surfaceType?: string;

    // Tool fields
    toolType?: string;
    toolSize?: string;

    // Chemical fields
    chemicalType?: string;

    extraSpecs?: string;
};
