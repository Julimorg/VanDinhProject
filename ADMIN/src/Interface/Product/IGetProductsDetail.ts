import { ProducType } from './ProducType';
import { IProductVariantRes } from './IProductVariant';

export type IGetProductDetailResponse = {
   productId: string,

   productName: string,

   productDescription: string,

   productType: ProducType,

   productImage: string[],

   supplierName: string,

   categoryName: string,

   variants: IProductVariantRes[],

   createAt: string,

   updateAt: string,
}
