import { docApi } from '@/Api/docApi';
import { QueryKeys } from '@/Constant/query-key';
import { IImportRowError } from '@/Interface/Product/IImportExcelFile';
import { downloadBinaryFromBase64 } from '@/Utils/ulti';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { toast } from 'react-toastify';

export interface ImportExcelError extends Error {
  rowErrors?: IImportRowError[];
}

//? Import file Excel màu sắc — rollback toàn bộ nếu có dòng lỗi
export const useImportColorExcel = () => {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (file: File) => {
      try {
        return await docApi.ImportColorsExcel(file);
      } catch (err: any) {
        const rowErrors: IImportRowError[] | undefined = err?.response?.data?.data;
        const errMessage = err?.response?.data?.message || 'Import Excel thất bại';
        const customError: ImportExcelError = new Error(errMessage);
        customError.rowErrors = rowErrors;
        throw customError;
      }
    },
    onSuccess: (data) => {
      toast.success(data.message || `Import thành công ${data.data?.importedCount ?? 0} màu!`);
      queryClient.invalidateQueries({ queryKey: [QueryKeys.GET_COLOR_BY_SUPPLIER] });
    },
    onError: (error: ImportExcelError) => {
      console.error('Lỗi khi import Excel:', error);
      if (!error.rowErrors?.length) {
        toast.error(error.message || 'Có lỗi xảy ra khi import Excel');
      }
    },
  });
};

//? Tải template Excel để điền data trước khi import
export const useDownloadColorImportTemplate = () => {
  return useMutation({
    mutationFn: async () => {
      return await docApi.DownloadColorImportTemplate();
    },
    onSuccess: (res) => {
      const base64 = res.data;
      if (!base64) {
        toast.error('Không nhận được dữ liệu template');
        return;
      }
      downloadBinaryFromBase64(base64, 'color_import_template.xlsx');
      toast.success('Đã tải template thành công!');
    },
    onError: (error: any) => {
      console.error('Lỗi khi tải template:', error);
      toast.error('Có lỗi xảy ra khi tải template');
    },
  });
};

//? Xuất toàn bộ màu sắc hiện có ra file Excel
export const useExportColorExcel = () => {
  return useMutation({
    mutationFn: async () => {
      return await docApi.ExportColorsExcel();
    },
    onSuccess: (res) => {
      const base64 = res.data;
      if (!base64) {
        toast.error('Không nhận được dữ liệu xuất file');
        return;
      }
      downloadBinaryFromBase64(base64, 'color_export.xlsx');
      toast.success('Đã xuất file Excel thành công!');
    },
    onError: (error: any) => {
      console.error('Lỗi khi xuất Excel:', error);
      toast.error('Có lỗi xảy ra khi xuất file Excel');
    },
  });
};
