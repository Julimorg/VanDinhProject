import { useMutation } from "@tanstack/react-query";
import type { UseMutationOptions } from "@tanstack/react-query";
import { docApi } from "@/Api/docApi";
import { IApiResponse } from "@/Interface/IApiResponse";
import { ICreateProductVariantRequest, IProductVariantRes } from "@/Interface/Product/IProductVariant";

type UseCreateProductVariantOptions = Omit<
  UseMutationOptions<
    IApiResponse<IProductVariantRes>,
    Error,
    ICreateProductVariantRequest
  >,
  "mutationFn"
>;

export const useCreateProductVariant = (productId: string, options?: UseCreateProductVariantOptions) => {
  return useMutation({
    mutationFn: (body: ICreateProductVariantRequest) => docApi.CreateProductVariant(productId, body),
    ...options,
  });
};
