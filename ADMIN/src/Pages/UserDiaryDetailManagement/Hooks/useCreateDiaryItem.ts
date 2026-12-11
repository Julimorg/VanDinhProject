import { useMutation } from "@tanstack/react-query";
import type { UseMutationOptions } from "@tanstack/react-query";
import { docApi } from "@/Api/docApi";
import { IApiResponse } from "@/Interface/IApiResponse";
import { ICreateDiaryItemReq, ICreateDiaryItemRes } from "@/Interface/Diary/DiaryItem";

type UseCreateDiaryItemOptions = Omit<
  UseMutationOptions<
    IApiResponse<ICreateDiaryItemRes>,
    Error,
    ICreateDiaryItemReq[]  
  >,
  "mutationFn"
>;

export const useCreateDiaryItem = (diaryId?: string, options?: UseCreateDiaryItemOptions) => {
  return useMutation<
    IApiResponse<ICreateDiaryItemRes>,
    Error,
    ICreateDiaryItemReq[]  
  >({
    mutationFn: (body: ICreateDiaryItemReq[]) => {
      if (!diaryId) {
        throw new Error('Diary ID is required');
      }
      return docApi.CreateDiaryItem(diaryId, body);
    },
    ...options,
  });
  
};
