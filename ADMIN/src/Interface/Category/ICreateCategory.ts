import { ProducType } from '@/Interface/Product/ProducType';

export type ICreateCategoryRequest = {
    categoryName: string,
    categoryDescription: string,
    categoryImage: File,
    type: ProducType,
}

export type ICreateCategoryResponse = {
    categoryId: string,
    categoryName: string,
    categoryDescription: string,
    categoryImage: string,
    type: ProducType,
    createAt: string,
}
