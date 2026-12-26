// Discriminator dùng ở cả Category (chọn loại) lẫn Product (suy ra từ category, không cho client tự chọn).
export type ProducType = 'PAINT' | 'TOOL' | 'CHEMICAL' | 'OTHER';

export const PRODUC_TYPE_OPTIONS: { label: string; value: ProducType }[] = [
  { label: 'Sơn (PAINT)', value: 'PAINT' },
  { label: 'Dụng cụ (TOOL)', value: 'TOOL' },
  { label: 'Hóa chất (CHEMICAL)', value: 'CHEMICAL' },
  { label: 'Khác (OTHER)', value: 'OTHER' },
];
