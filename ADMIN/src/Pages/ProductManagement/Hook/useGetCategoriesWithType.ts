import { useQuery } from '@tanstack/react-query';
import { docApi } from '@/Api/docApi';

// select-categories (GetCategoriesSelectionRes) khong co field "type" - can "type" de biet
// category thuoc loai nao (quyet dinh cac field Paint/Tool/Chemical nao duoc hien o form tao san pham),
// nen dung get-categories (co type) voi page size lon thay vi endpoint selection nhe.
export const useGetCategoriesWithType = (options?: { enabled?: boolean }) => {
  return useQuery({
    queryKey: ['categories-with-type'],
    queryFn: () => docApi.GetAllCategory({ size: 200, sort: 'categoryName,asc' }),
    enabled: options?.enabled ?? true,
    staleTime: 60_000,
  });
};
