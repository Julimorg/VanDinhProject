export type IChemicalDetail = {

    productId: string,
    
    chemicalType: string;

    volume: string;

    extraSpecs: Record<string, string | number | boolean | null>;
}