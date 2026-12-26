import { ProducType } from '@/Interface/Product/ProducType';

export type IUpdateCategoryRequest = {
    categoryName: string,
    categoryDescription: string,
    categoryImage?: File | string,
    type?: ProducType,
}


export type IUpdateCategoryResponse = {
    categoryId: string,
    categoryName: string,
    categoryDescription: string,
    categoryImage: string,
    type: ProducType,
    updateAt: string,
}
