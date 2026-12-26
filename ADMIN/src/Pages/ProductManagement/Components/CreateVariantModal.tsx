import React, { useMemo } from 'react';
import { Modal, Form, Input, InputNumber, Button, Row, Col, Select, Spin } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import { toast } from 'react-toastify';
import { useCreateProductVariant } from '../Hook/useCreateProductVariant';
import { useGetSupplierSelections } from '../Hook/useGetSupplierSelection';
import { useGetColorSelection } from '../Hook/useGetColorSelection';
import { IGetSupplierSelectionResponse } from '@/Interface/Supplier/IGetSupplierSelection';
import { ICreateProductVariantRequest, IProductVariantRes } from '@/Interface/Product/IProductVariant';
import { ProducType } from '@/Interface/Product/ProducType';
import { parseCurrency } from '@/Utils/ulti';

const { Option } = Select;

interface CreateVariantModalProps {
  visible: boolean;
  productId: string;
  // Loai suy ra tu category cua product (server khong cho client tu chon) - quyet dinh field nao hien ra.
  productType?: ProducType;
  supplierName?: string;
  onCancel: () => void;
  onSuccess: (variant: IProductVariantRes) => void;
}

const CreateVariantModal: React.FC<CreateVariantModalProps> = ({
  visible,
  productId,
  productType,
  supplierName,
  onCancel,
  onSuccess,
}) => {
  const [form] = Form.useForm<ICreateProductVariantRequest>();

  const { data: supplierData } = useGetSupplierSelections({ enabled: visible && productType === 'PAINT' });
  const supplierId = useMemo(() => {
    const suppliers: IGetSupplierSelectionResponse[] = Array.isArray(supplierData?.data)
      ? supplierData.data
      : supplierData?.data ? [supplierData.data] : [];
    return suppliers.find((s) => s.supplierName === supplierName)?.supplierId;
  }, [supplierData, supplierName]);

  const { data: colorData, isLoading: colorLoading } = useGetColorSelection(supplierId, {
    enabled: visible && productType === 'PAINT' && !!supplierId,
  });
  const colors = colorData?.data ?? [];

  const { mutate: createVariant, isPending } = useCreateProductVariant(productId, {
    onSuccess: (res) => {
      toast.success('Tạo biến thể thành công!');
      form.resetFields();
      onSuccess(res.data);
    },
    onError: (error) => {
      toast.error(`Tạo biến thể thất bại! ${error.message}`);
    },
  });

  const handleCancel = () => {
    form.resetFields();
    onCancel();
  };

  const handleFinish = (values: ICreateProductVariantRequest) => {
    createVariant(values);
  };

  return (
    <Modal
      title="Thêm biến thể mới"
      open={visible}
      onCancel={handleCancel}
      footer={null}
      width={700}
      destroyOnClose
    >
      <Form form={form} layout="vertical" onFinish={handleFinish} disabled={isPending}>
        <Row gutter={16}>
          <Col xs={24} sm={12}>
            <Form.Item
              name="sku"
              label="Mã SKU *"
              rules={[{ required: true, message: 'Vui lòng nhập SKU!' }]}
            >
              <Input placeholder="Mã duy nhất của biến thể" />
            </Form.Item>
          </Col>
          <Col xs={24} sm={12}>
            <Form.Item name="variantLabel" label="Phân loại variant">
              <Input placeholder="Vd: Base A, Trắng" />
            </Form.Item>
          </Col>
        </Row>
        <Row gutter={16}>
          <Col xs={24} sm={8}>
            <Form.Item name="packSpec" label="Quy cách đóng gói">
              <Input placeholder="Vd: 5L, 18Kg" />
            </Form.Item>
          </Col>
          <Col xs={24} sm={8}>
            <Form.Item name="unit" label="Đơn vị tính">
              <Input placeholder="Vd: Lít, Kg" />
            </Form.Item>
          </Col>
          <Col xs={24} sm={8}>
            <Form.Item
              name="quantity"
              label="Số lượng *"
              rules={[{ required: true, message: 'Vui lòng nhập số lượng!' }]}
            >
              <InputNumber min={0} style={{ width: '100%' }} />
            </Form.Item>
          </Col>
        </Row>
        <Row gutter={16}>
          <Col xs={24} sm={12}>
            <Form.Item
              name="price"
              label="Giá bán *"
              rules={[{ required: true, message: 'Vui lòng nhập giá!' }]}
            >
              <InputNumber
                min={0}
                precision={0}
                style={{ width: '100%' }}
                formatter={(value) => `${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')}
                parser={parseCurrency}
              />
            </Form.Item>
          </Col>
          <Col xs={24} sm={12}>
            <Form.Item name="discount" label="Giảm giá (%)">
              <InputNumber min={0} max={100} style={{ width: '100%' }} />
            </Form.Item>
          </Col>
        </Row>

        {productType === 'PAINT' && (
          <Row gutter={16}>
            <Col xs={24} sm={12}>
              <Form.Item name="colorId" label="Màu sắc">
                <Select
                  placeholder="Chọn màu sắc"
                  allowClear
                  loading={colorLoading}
                  disabled={!supplierId}
                  notFoundContent={colorLoading ? <Spin size="small" /> : 'Không có dữ liệu'}
                >
                  {colors.map((color) => (
                    <Option key={color.colorId} value={color.colorId}>
                      {color.colorName} ({color.colorCode})
                    </Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>
            <Col xs={24} sm={12}>
              <Form.Item name="surfaceType" label="Loại bề mặt">
                <Input placeholder="Ví dụ: Nội thất, ngoại thất" />
              </Form.Item>
            </Col>
          </Row>
        )}

        {productType === 'TOOL' && (
          <Row gutter={16}>
            <Col xs={24} sm={12}>
              <Form.Item name="toolType" label="Loại dụng cụ">
                <Input placeholder="Ví dụ: Cọ, rulo, súng phun" />
              </Form.Item>
            </Col>
            <Col xs={24} sm={12}>
              <Form.Item name="toolSize" label="Kích thước">
                <Input placeholder="Ví dụ: 2 inch, 4 inch" />
              </Form.Item>
            </Col>
          </Row>
        )}

        {productType === 'CHEMICAL' && (
          <Row gutter={16}>
            <Col xs={24} sm={12}>
              <Form.Item name="chemicalType" label="Loại hóa chất">
                <Input placeholder="Ví dụ: Dung môi, chất tẩy rửa" />
              </Form.Item>
            </Col>
          </Row>
        )}

        <Form.Item className="mb-0 mt-4 text-right">
          <Button onClick={handleCancel} className="mr-2" disabled={isPending}>
            Hủy
          </Button>
          <Button type="primary" htmlType="submit" icon={<PlusOutlined />} loading={isPending}>
            Tạo biến thể
          </Button>
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default CreateVariantModal;
