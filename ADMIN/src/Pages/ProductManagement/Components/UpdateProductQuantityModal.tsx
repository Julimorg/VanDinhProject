import React, { useState, useEffect } from 'react';
import { Modal, Form, InputNumber, Button, Space } from 'antd';
import { EditOutlined } from '@ant-design/icons';
import type { IProductVariantRes } from '@/Interface/Product/IProductVariant';
import { useUpdateProductQuantity } from '../Hook/useUpdateProductQuantity';
import { toast } from 'react-toastify';

interface EditQuantityModalProps {
    visible: boolean;
    onCancel: () => void;
    // San pham khong con co 1 so luong duy nhat - sua so luong o tung variant cu the.
    variant: IProductVariantRes | null;
    productName?: string;
    onSuccess: () => void;
}

const UpdateProductQuantityModal: React.FC<EditQuantityModalProps> = ({
    visible,
    onCancel,
    variant,
    productName,
    onSuccess,
}) => {
    const [form] = Form.useForm();
    const [loading, setLoading] = useState(false);

    useEffect(() => {
        if (visible && variant) {
            form.setFieldsValue({
                quantity: variant.quantity,
            });
        }
    }, [visible, variant, form]);

    const { mutate: updateQuantity } = useUpdateProductQuantity(
        variant?.variantId ?? '',
        {
            onSuccess: () => {
                setLoading(false);
                toast.success('Cập nhật số lượng thành công!');
                onSuccess();
                handleClose();
            },
            onError: (error: any) => {
                setLoading(false);
                toast.error(error?.message || 'Cập nhật thất bại!');
            },
        }
    );

    const handleSubmit = (values: { quantity: number }) => {
        if (!variant) {
            return;
        }

        setLoading(true);
        updateQuantity({
            productQuantity: values.quantity,
        });
    };


    const handleClose = () => {
        form.resetFields();
        onCancel();
    };

    return (
        <Modal
            title={
                <Space>
                    <EditOutlined />
                    <span>Chỉnh sửa số lượng biến thể</span>
                </Space>
            }
            open={visible}
            onCancel={handleClose}
            footer={null}
            width={500}
            destroyOnClose
        >
            <div className="mb-4 p-3 bg-gray-50 rounded">
                <p className="text-sm text-gray-600 mb-1">Sản phẩm:</p>
                <p className="font-semibold text-base">{productName}</p>
                <p className="text-sm text-gray-500 mt-1">
                    Biến thể: <span className="font-medium">{variant?.variantLabel || variant?.sku}</span>
                </p>
                <p className="text-sm text-gray-500 mt-1">
                    Số lượng hiện tại: <span className="font-medium">{variant?.quantity}</span>
                </p>
            </div>

            <Form
                form={form}
                layout="vertical"
                onFinish={handleSubmit}
                autoComplete="off"
            >
                <Form.Item
                    name="quantity"
                    label="Số lượng mới"
                    rules={[
                        { required: true, message: 'Vui lòng nhập số lượng!' },
                        { type: 'number', min: 0, message: 'Số lượng phải lớn hơn hoặc bằng 0!' },
                    ]}
                >
                    <InputNumber<number>
                        className="w-full"
                        placeholder="Nhập số lượng mới"
                        size="large"
                        min={0}
                        formatter={(value) =>
                            value !== undefined
                                ? value.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')
                                : ''
                        }
                        parser={(value) => {
                            const parsed = value ? Number(value.replace(/,/g, '')) : 0;
                            return parsed < 0 ? 0 : parsed;
                        }}
                    />
                </Form.Item>

                <Form.Item className="mb-0 mt-6">
                    <Space className="w-full justify-end">
                        <Button onClick={handleClose} size="large">
                            Hủy
                        </Button>
                        <Button
                            type="primary"
                            htmlType="submit"
                            loading={loading}
                            size="large"
                            icon={<EditOutlined />}
                        >
                            Cập nhật
                        </Button>
                    </Space>
                </Form.Item>
            </Form>
        </Modal>
    );
};

export default UpdateProductQuantityModal;
