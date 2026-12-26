import React, { useState } from 'react';
import { Col, Form, Select, Spin } from 'antd';
import type { FormInstance } from 'antd/es/form';
import { IGetAllCategoryResponse } from '@/Interface/Category/IGetAllCategories';
import { ProducType } from '@/Interface/Product/ProducType';
import { useGetCategoriesWithType } from '../Hook/useGetCategoriesWithType';

interface CategorySelectorProps {
  form: FormInstance<any>;
  // San pham duoc tao nam trong category nao thi productType se duoc server suy ra tu category.type -
  // bao cho component cha biet type cua category dang chon de render dung field Paint/Tool/Chemical.
  onCategoryChange?: (type: ProducType | undefined) => void;
}

const { Option } = Select;

const CategorySelector: React.FC<CategorySelectorProps> = ({ onCategoryChange }) => {
  const [dropdownVisible, setDropdownVisible] = useState(false);

  const { data, isLoading } = useGetCategoriesWithType({ enabled: dropdownVisible });

  const categories: IGetAllCategoryResponse[] = data?.data?.content ?? [];

  const handleOpenChange = (open: boolean) => {
    if (open && !dropdownVisible) {
      setDropdownVisible(true);
    }
  };

  const handleChange = (categoryId: string | undefined) => {
    const category = categories.find((c) => c.categoryId === categoryId);
    onCategoryChange?.(category?.type);
  };

  return (
    <Col xs={24} lg={12}>
      <Form.Item
        name="categoryId"
        label="Danh mục *"
        rules={[{ required: true, message: 'Vui lòng chọn danh mục!' }]}
      >
        <Select
          placeholder="Chọn danh mục"
          allowClear
          loading={isLoading}
          onOpenChange={handleOpenChange}
          onChange={handleChange}
          notFoundContent={isLoading ? <Spin size="small" /> : 'Không có dữ liệu'}
          styles={{
            popup: {
              root: {
                maxHeight: '200px',
                overflow: 'auto',
              },
            },
          }}
        >
          {categories.map((category) => (
            <Option key={category.categoryId} value={category.categoryId}>
              {category.categoryName}
            </Option>
          ))}
        </Select>
      </Form.Item>
    </Col>
  );
};

export default CategorySelector;
