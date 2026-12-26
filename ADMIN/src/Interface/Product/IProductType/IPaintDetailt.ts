export type IPaintDetail = {

    variantId: string,

    colorId: string;

    colorName: string;

    colorCode: string;

    hexCode: string;

    surfaceType: string;

    extraSpecs: Record<string, string | number | boolean | null>;
}
