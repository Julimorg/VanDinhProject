import { docApi } from '@/Api/docApi';
import { QueryKeys } from '@/Constant/query-key';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { toast } from 'react-toastify';

export const useDeletePurchaseOrderItem = (purchaseOrderId: string) => {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (itemId: string) => {
      return await docApi.DeletePurchaseOrderItem(itemId);
    },
    onSuccess: () => {
      toast.success('Xoá sản phẩm thành công!');
      // Invalidate theo purchaseOrderId (dung dung key cua useGetPurchaseOrderDetail) -
      // truoc day dung nham itemId (id cua item vua xoa) nen khong khop query key,
      // danh sach san pham trong phieu nhap kho se khong tu refetch sau khi xoa.
      queryClient.invalidateQueries({queryKey: [QueryKeys.GET_PURCHASE_DETAIL, purchaseOrderId], });
    },
    onError: (error: any) => {
      console.error('Lỗi khi xoá sản phẩm:', error);
      toast.error(error?.message || 'Có lỗi xảy ra khi xoá sản phẩm');
    },
  });
};