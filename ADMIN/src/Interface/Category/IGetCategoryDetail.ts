import { ProducType } from '@/Interface/Product/ProducType';

export type IGetCategoryDetailResponse = {
    categoryId: string,
    categoryName: string,
    categoryDescription: string,
    categoryImage: string,
    type: ProducType,
    createAt: string,
    updateAt: string,
}
