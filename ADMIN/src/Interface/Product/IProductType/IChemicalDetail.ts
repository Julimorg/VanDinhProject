export type IChemicalDetail = {

    variantId: string,

    chemicalType: string;

    extraSpecs: Record<string, string | number | boolean | null>;
}
