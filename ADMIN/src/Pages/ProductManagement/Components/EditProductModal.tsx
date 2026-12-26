import React, { useState, useEffect } from 'react';
import {
  Modal,
  Form,
  Input,
  Upload,
  Button,
  message,
  Row,
  Col,
  Typography,
  Descriptions,
} from 'antd';
import type { UploadChangeParam } from 'antd/es/upload';
import type { RcFile } from 'antd/es/upload/interface';
import {
  UploadOutlined,
  BarcodeOutlined,
  UserOutlined,
  FolderOutlined,
  CalendarOutlined,
} from '@ant-design/icons';
import SupplierSelector from './SupplierSelector';
import CategorySelector from './CategorySelector';
import { useUpdateProduct } from '../Hook/useUpdateProduct';
import { useGetCategoriesWithType } from '../Hook/useGetCategoriesWithType';
import { useGetSupplierSelections } from '../Hook/useGetSupplierSelection';
import { IUpdateProductRequest } from '@/Interface/Product/IUpdateProduct';
import { toast } from 'react-toastify';
import { IGetProductDetailResponse } from '@/Interface/Product/IGetProductsDetail';
import { IGetSupplierSelectionResponse } from '@/Interface/Supplier/IGetSupplierSelection';
import { formatToVietnamTime } from '@/Utils/ulti';

const { Title, Text } = Typography;
const { TextArea } = Input;

// ---------- Types ----------

type EditableProduct = IGetProductDetailResponse;

interface EditProductForm {
  productName: string;
  productDescription: string;
  supplierId: string;
  categoryId: string;
}

interface EditProductModalProps {
  visible: boolean;
  product?: EditableProduct;
  onCancel: () => void;
  onSave: (updatedProduct: EditableProduct) => void;
}

// ---------- Main component ----------
// Chi sua o muc "product line" (ten, mo ta, nha cung cap, danh muc, hinh anh).
// Gia/ton kho/SKU/trang thai/detail ky thuat gio nam o tung ProductVariant - sua o ProductDetailPage.

const EditProductModal: React.FC<EditProductModalProps> = ({ visible, product, onCancel, onSave }) => {
  const [form] = Form.useForm<EditProductForm>();
  const [fileList, setFileList] = useState<any[]>([]);

  const updateProductMutation = useUpdateProduct(product?.productId || '', {
    onSuccess: (response) => {
      toast.success('Cập nhật sản phẩm thành công!');
      const updatedProduct = response.data as unknown as EditableProduct;
      onSave(updatedProduct);
    },
    onError: (error: Error) => {
      toast.error(`Lỗi cập nhật sản phẩm: ${error.message}`);
    },
  });

  const loading = updateProductMutation.isPending;

  // ProductRes chi tra ve supplierName/categoryName (khong co ID) - can doi chieu nguoc lai ID
  // tu danh sach day du de pre-select dung gia tri trong Select cua Supplier/CategorySelector.
  const { data: supplierData } = useGetSupplierSelections({ enabled: visible });
  const { data: categoryData } = useGetCategoriesWithType({ enabled: visible });

  useEffect(() => {
    if (visible && product) {
      const suppliers: IGetSupplierSelectionResponse[] = Array.isArray(supplierData?.data)
        ? supplierData.data
        : supplierData?.data ? [supplierData.data] : [];
      const matchedSupplier = suppliers.find((s) => s.supplierName === product.supplierName);
      const matchedCategory = categoryData?.data?.content?.find(
        (c) => c.categoryName === product.categoryName,
      );

      form.setFieldsValue({
        productName: product.productName,
        productDescription: product.productDescription,
        supplierId: matchedSupplier?.supplierId,
        categoryId: matchedCategory?.categoryId,
      });

      const currentImages = (product.productImage || []).map((url: string, index: number) => ({
        uid: `-${index}`,
        name: `image-${index + 1}.png`,
        status: 'done' as const,
        url,
      }));
      setFileList(currentImages);
    } else if (!visible) {
      form.resetFields();
      setFileList([]);
    }
  }, [visible, product, form, supplierData, categoryData]);

  const handleUploadChange = ({ fileList: newFileList }: UploadChangeParam) => {
    const filteredList = newFileList
      .map((file) => {
        if (file.originFileObj && (file.originFileObj as RcFile).size! > 2 * 1024 * 1024) {
          message.error('File phải nhỏ hơn hoặc bằng 2MB!');
          return null;
        }
        return file;
      })
      .filter(Boolean) as any[];

    setFileList(filteredList);
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();

      const newFiles: File[] = fileList
        .filter((file) => file.originFileObj)
        .map((file) => file.originFileObj as File);

      const body: IUpdateProductRequest = {
        productName: values.productName,
        productDescription: values.productDescription,
        productImage: newFiles,
        supplierId: values.supplierId,
        categoryId: values.categoryId,
      };

      await updateProductMutation.mutateAsync(body);
    } catch (error) {
      toast.error(`Lỗi cập nhật - ${error}`);
    }
  };

  const handleCancel = () => {
    form.resetFields();
    setFileList([]);
    onCancel();
  };

  return (
    <Modal
      title={
        <Title level={4} className="m-0 text-gray-900">
          Chỉnh Sửa Sản Phẩm
        </Title>
      }
      open={visible}
      onCancel={handleCancel}
      footer={[
        <Button key="cancel" onClick={handleCancel} disabled={loading}>
          Hủy
        </Button>,
        <Button key="save" type="primary" onClick={handleSubmit} loading={loading} disabled={loading}>
          Lưu Thay Đổi
        </Button>,
      ]}
      width={700}
      centered
      destroyOnClose
      bodyStyle={{ maxHeight: '75vh', overflow: 'auto', padding: '24px' }}
    >
      {/* ---------- Thông tin hiện tại (read-only) ---------- */}
      {product && (
        <Descriptions
          size="small"
          column={{ xs: 1, sm: 2 }}
          bordered
          className="!mb-5"
          labelStyle={{ width: 140 }}
        >
          <Descriptions.Item label={<Text type="secondary"><BarcodeOutlined /> Mã ID</Text>} span={2}>
            <Text copyable className="text-xs">
              {product.productId}
            </Text>
          </Descriptions.Item>
          <Descriptions.Item label={<Text type="secondary"><UserOutlined /> Nhà cung cấp</Text>}>
            {product.supplierName || 'N/A'}
          </Descriptions.Item>
          <Descriptions.Item label={<Text type="secondary"><FolderOutlined /> Danh mục</Text>}>
            {product.categoryName || 'N/A'}
          </Descriptions.Item>
          <Descriptions.Item label={<Text type="secondary"><CalendarOutlined /> Tạo lúc</Text>}>
            {formatToVietnamTime(product.createAt)}
          </Descriptions.Item>
          <Descriptions.Item label={<Text type="secondary"><CalendarOutlined /> Cập nhật lúc</Text>}>
            {formatToVietnamTime(product.updateAt)}
          </Descriptions.Item>
        </Descriptions>
      )}

      <Text type="secondary" className="text-xs block mb-3">
        Giá, tồn kho, SKU và thông số kỹ thuật (sơn/dụng cụ/hóa chất) nằm ở từng biến thể (variant) —
        chỉnh sửa tại trang chi tiết sản phẩm.
      </Text>

      <Form form={form} layout="vertical" initialValues={{}} className="space-y-4">
        <Row gutter={16}>
          <Col span={24}>
            <Form.Item
              name="productName"
              label="Tên Sản Phẩm"
              rules={[{ required: true, message: 'Vui lòng nhập tên sản phẩm!' }]}
            >
              <Input placeholder="Nhập tên sản phẩm" />
            </Form.Item>
          </Col>
        </Row>

        <Row gutter={16}>
          <Col span={24}>
            <Form.Item
              name="productDescription"
              label="Mô Tả Sản Phẩm"
            >
              <TextArea rows={4} placeholder="Nhập mô tả chi tiết sản phẩm" />
            </Form.Item>
          </Col>
        </Row>

        <Row gutter={16}>
          <Col span={24}>
            <Form.Item label="Hình Ảnh Sản Phẩm (≤ 2MB/file)">
              <Upload
                listType="picture-card"
                fileList={fileList}
                onChange={handleUploadChange}
                beforeUpload={() => false}
                maxCount={10}
                accept="image/*"
              >
                <div>
                  <UploadOutlined />
                  <div style={{ marginTop: 8 }}>Chọn ảnh</div>
                </div>
              </Upload>
            </Form.Item>
          </Col>
        </Row>

        <Row gutter={16}>
          <SupplierSelector form={form} />
          <CategorySelector form={form} />
        </Row>
      </Form>
    </Modal>
  );
};

export default EditProductModal;
