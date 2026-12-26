import { ProducType } from '@/Interface/Product/ProducType';

export type IGetAllCategoryResponse = {
    categoryId: string,
    categoryName: string,
    categoryDescription: string,
    categoryImage: File,
    type: ProducType,
    createAt: string,
    updateAt: string,
}
