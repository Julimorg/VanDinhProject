import { useMutation } from "@tanstack/react-query";
import type { UseMutationOptions } from "@tanstack/react-query";
import { docApi } from "@/Api/docApi";
import { IApiResponse } from "@/Interface/IApiResponse";
import { IUpdateProductVariantRequest, IProductVariantRes } from "@/Interface/Product/IProductVariant";

type UseUpdateProductVariantOptions = Omit<
  UseMutationOptions<
    IApiResponse<IProductVariantRes>,
    Error,
    IUpdateProductVariantRequest
  >,
  "mutationFn"
>;

export const useUpdateProductVariant = (variantId: string, options?: UseUpdateProductVariantOptions) => {
  return useMutation({
    mutationFn: (body: IUpdateProductVariantRequest) => docApi.UpdateProductVariant(variantId, body),
    ...options,
  });
};
