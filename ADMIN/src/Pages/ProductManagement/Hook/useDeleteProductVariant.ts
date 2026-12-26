import { useMutation } from "@tanstack/react-query";
import type { UseMutationOptions } from "@tanstack/react-query";
import { docApi } from "@/Api/docApi";
import { IApiResponse } from "@/Interface/IApiResponse";

type UseDeleteProductVariantOptions = Omit<
  UseMutationOptions<
    IApiResponse<string>,
    Error,
    string
  >,
  "mutationFn"
>;

export const useDeleteProductVariant = (options?: UseDeleteProductVariantOptions) => {
  return useMutation({
    mutationFn: (variantId: string) => docApi.DeleteProductVariant(variantId),
    ...options,
  });
};
