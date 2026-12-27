import React, { useEffect, useMemo, useState } from 'react';
import {Modal, Form, Input, Button, Select, InputNumber, Row, Col, Space, Tag} from 'antd';
import { useCreateOrder } from '../Hook/useCreateOrder';
import { useGetUserSelections } from '../Hook/useGetUserSelection';
import { useGetProductSelections } from '../Hook/useGetProductSelection';
import { useGetProductDetail } from '@/Pages/ProductManagement/Hook/useGetProductDetail';
import { ICreateOrderRequest } from '@/Interface/Order/ICreateOrder';
import { formatCurrency } from '@/Utils/ulti';
import { toast } from 'react-toastify';

interface CreateOrderModalProps {
  open: boolean;
  onClose: () => void;
  onSuccess: () => void;
  adminUserId: string; // Admin hiện tại
}

interface OrderItemState {
  productId: string;
  variantId?: string;
  quantity: number;
}

// Gia/ton kho nam o variant, khong con o GetProductSelectionRes - can chon san pham truoc,
// roi fetch chi tiet de chon dung bien thê (variant) cu the trong san pham do.
interface OrderItemRowProps {
  productId: string;
  productName: string;
  quantity: number;
  variantId?: string;
  onChange: (productId: string, variantId: string | undefined, quantity: number) => void;
  onRemove: (productId: string) => void;
}

const OrderItemRow: React.FC<OrderItemRowProps> = ({
  productId,
  productName,
  quantity,
  variantId,
  onChange,
  onRemove,
}) => {
  const { data, isLoading } = useGetProductDetail(productId);
  const variants = data?.data?.variants ?? [];

  useEffect(() => {
    if (!variantId && variants.length === 1) {
      onChange(productId, variants[0].variantId, quantity);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [variants.length]);

  return (
    <Col span={24}>
      <Space align="center" className="w-full" style={{ justifyContent: 'space-between', flexWrap: 'wrap' }}>
        <div style={{ display: 'flex', gap: 8, alignItems: 'center', flexWrap: 'wrap' }}>
          <Tag>{productName}</Tag>
          <Select
            placeholder="Chọn biến thể"
            loading={isLoading}
            style={{ minWidth: 240 }}
            value={variantId}
            onChange={(v) => onChange(productId, v, quantity)}
            options={variants.map((v) => ({
              value: v.variantId,
              label: `${v.variantLabel || v.sku} — ${formatCurrency(v.price)} (còn ${v.quantity})`,
            }))}
            notFoundContent={isLoading ? 'Đang tải...' : 'Không có biến thể'}
          />
          <Button type="link" onClick={() => onRemove(productId)} style={{ padding: 0 }}>
            Xóa
          </Button>
        </div>
        <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
          <span>Số lượng:</span>
          <InputNumber
            min={1}
            value={quantity}
            onChange={(v) => onChange(productId, variantId, Math.max(1, v ?? 1))}
            style={{ width: 120 }}
          />
        </div>
      </Space>
    </Col>
  );
};

const CreateOrderModal: React.FC<CreateOrderModalProps> = ({ open, onClose, onSuccess, adminUserId }) => {
  const [form] = Form.useForm();

  const [orderItems, setOrderItems] = useState<OrderItemState[]>([]);
  const [selectedProductIds, setSelectedProductIds] = useState<string[]>([]);

  const { mutate: createOrder, isPending } = useCreateOrder({
    onSuccess: () => {
      toast.success('Tạo đơn hàng thành công!');
      form.resetFields();
      setOrderItems([]);
      setSelectedProductIds([]);
      onSuccess();
    },
    onError: (err: any) => {
      toast.error(`Tạo đơn hàng thất bại: ${err?.message ?? err}`);
    },
  });

  const { data: userSelection } = useGetUserSelections();
  const { data: productSelection } = useGetProductSelections();

  const productMap = useMemo(() => {
    const map = new Map<string, string>();
    (productSelection?.data ?? []).forEach((p: any) => map.set(p.productId, p.productName));
    return map;
  }, [productSelection]);

  const handleProductsChange = (values: string[]) => {
    setSelectedProductIds(values);

    const updated = values.map((id) => {
      const existing = orderItems.find((it) => it.productId === id);
      return existing ? existing : { productId: id, quantity: 1 };
    });

    setOrderItems(updated);
  };

  const handleItemChange = (productId: string, variantId: string | undefined, quantity: number) => {
    setOrderItems((prev) =>
      prev.map((it) => (it.productId === productId ? { ...it, variantId, quantity } : it))
    );
  };

  const handleRemoveProduct = (productId: string) => {
    setSelectedProductIds((prev) => prev.filter((id) => id !== productId));
    setOrderItems((prev) => prev.filter((it) => it.productId !== productId));
  };

  const handleSubmit = (values: any) => {
    if (orderItems.length === 0) {
      toast.warning('Vui lòng chọn ít nhất 1 sản phẩm!');
      return;
    }

    if (!values.userId) {
      toast.error('Vui lòng chọn khách hàng!');
      return;
    }

    const missingVariant = orderItems.some((it) => !it.variantId);
    if (missingVariant) {
      toast.error('Vui lòng chọn biến thể cụ thể cho mỗi sản phẩm!');
      return;
    }

    const requestBody: ICreateOrderRequest = {
      id: values.userId,
      shipAddress: values.shipAddress,
      paymentMethod: values.paymentMethod,
      orderItems: orderItems.map((it) => ({
        variantId: it.variantId as string,
        quantity: it.quantity,
      })),
    };

    // FE gửi adminUserId lên URL
    createOrder({
      userId: adminUserId,
      body: requestBody,
    });
  };

  return (
    <Modal
      title="Tạo đơn hàng mới"
      open={open}
      onCancel={() => {
        onClose();
        form.resetFields();
        setOrderItems([]);
        setSelectedProductIds([]);
      }}
      footer={null}
      destroyOnClose
      width={700}
    >
      <Form form={form} layout="vertical" onFinish={handleSubmit}>
        <Form.Item
          name="userId"
          label="Người dùng"
          rules={[{ required: true, message: 'Vui lòng chọn người dùng!' }]}
        >
          <Select
            placeholder="Chọn người dùng"
            options={
              userSelection?.data?.map((u: any) => ({
                label: `${u.firstName} ${u.lastName} (${u.userName})`,
                value: u.id,
              })) ?? []
            }
          />
        </Form.Item>

        <Form.Item
          name="orderItemsSelect"
          label="Sản phẩm"
          rules={[{ required: true, message: 'Vui lòng chọn ít nhất 1 sản phẩm!' }]}
        >
          <Select
            mode="multiple"
            placeholder="Chọn sản phẩm"
            options={
              productSelection?.data?.map((p: any) => ({
                label: p.productName,
                value: p.productId,
              })) ?? []
            }
            value={selectedProductIds}
            onChange={handleProductsChange}
          />
        </Form.Item>

        {orderItems.length > 0 && (
          <div style={{ marginBottom: 12 }}>
            <Row gutter={[8, 8]}>
              {orderItems.map((it) => (
                <OrderItemRow
                  key={it.productId}
                  productId={it.productId}
                  productName={productMap.get(it.productId) ?? it.productId}
                  quantity={it.quantity}
                  variantId={it.variantId}
                  onChange={handleItemChange}
                  onRemove={handleRemoveProduct}
                />
              ))}
            </Row>
          </div>
        )}

        <Form.Item
          name="shipAddress"
          label="Địa chỉ giao hàng"
          rules={[{ required: true, message: 'Vui lòng nhập địa chỉ!' }]}
        >
          <Input placeholder="VD: 123 Nguyễn Trãi, Hà Nội" />
        </Form.Item>

        <Form.Item
          name="paymentMethod"
          label="Phương thức thanh toán"
          rules={[{ required: true, message: 'Vui lòng nhập phương thức!' }]}
        >
          <Select
            placeholder="Chọn phương thức thanh toán"
            options={[
              { label: 'Tiền mặt (COD)', value: 'CASH' },
              { label: 'VNPAY', value: 'VN_PAY' },
              { label: 'PAYPAL', value: 'PAY_PAL' },
            ]}
          />
        </Form.Item>

        <Form.Item className="flex justify-end mb-0">
          <Button onClick={onClose} disabled={isPending}>
            Hủy
          </Button>
          <Button type="primary" htmlType="submit" loading={isPending} className="ml-2">
            Tạo đơn
          </Button>
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default CreateOrderModal;
