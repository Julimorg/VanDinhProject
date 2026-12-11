export type IToolDetail = {
    
    productId: string,

    toolType: string;

    volume: string;
    
    extraSpecs: Record<string, string | number | boolean | null>;
}
