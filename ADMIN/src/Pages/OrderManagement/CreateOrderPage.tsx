import React, { useState } from 'react';
import {
    Card, Form, Input, Button, Select, message, InputNumber, Row, Col,
    Tag, Typography, Divider, Table
} from 'antd';
import { useNavigate } from 'react-router-dom';
import {
    ArrowLeftOutlined, ShoppingCartOutlined, UserOutlined,
    EnvironmentOutlined, CreditCardOutlined
} from '@ant-design/icons';
import { useCreateOrder } from './Hook/useCreateOrder';
import { useGetUserSelections } from './Hook/useGetUserSelection';
import { useGetAllProducts } from '@/Pages/ProductManagement/Hook/useGetAllProducts';
import { useGetProductDetail } from '@/Pages/ProductManagement/Hook/useGetProductDetail';
import { ICreateOrderRequest } from '@/Interface/Order/ICreateOrder';
import { IGetAllProductResponse } from '@/Interface/Product/IGetAllProducts';
import { useAuthStore } from '@/Store/IAuth';
import { useDebounce } from "@/Hook/useDebounce";
import { toast } from "react-toastify";
import { useGetSupplierSelections } from './Hook/useGetSupplierSelection';
import { formatCurrency } from '@/Utils/ulti';


const { Title, Text } = Typography;

// Gia/ton kho nam o tung variant - khi chon 1 product can fetch chi tiet de chon dung bien the,
// roi nhap so luong cho bien the do (khac voi truoc day: chon product la xong vi gia/qty nam ngay tren product).
interface VariantPickerCellProps {
    productId: string;
    selectedVariantId?: string;
    quantity: number;
    onPick: (productId: string, variantId: string | undefined, quantity: number) => void;
}

const VariantPickerCell: React.FC<VariantPickerCellProps> = ({ productId, selectedVariantId, quantity, onPick }) => {
    const { data, isLoading } = useGetProductDetail(productId);
    const variants = data?.data?.variants ?? [];

    return (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
            <Select
                placeholder="Chọn biến thể"
                loading={isLoading}
                size="small"
                style={{ minWidth: 200 }}
                value={selectedVariantId}
                onChange={(variantId) => onPick(productId, variantId, quantity)}
                options={variants.map((v) => ({
                    value: v.variantId,
                    label: `${v.variantLabel || v.sku} — ${formatCurrency(v.price)} (còn ${v.quantity})`,
                }))}
                notFoundContent={isLoading ? 'Đang tải...' : 'Không có biến thể'}
            />
            {selectedVariantId && (
                <InputNumber
                    min={1}
                    max={variants.find((v) => v.variantId === selectedVariantId)?.quantity}
                    value={quantity}
                    onChange={(v) => onPick(productId, selectedVariantId, Math.max(1, v ?? 1))}
                    size="small"
                    style={{ width: 100 }}
                />
            )}
        </div>
    );
};

interface SelectedItem {
    variantId?: string;
    quantity: number;
}

const CreateOrderPage: React.FC = () => {
    const navigate = useNavigate();
    const [form] = Form.useForm();
    const adminUserId = useAuthStore((state) => state.id) ?? '';

    const [selectedProducts, setSelectedProducts] = useState<Record<string, SelectedItem>>({});
    const { data: supplierSelection } = useGetSupplierSelections();

    const { mutate: createOrder, isPending } = useCreateOrder({
        onSuccess: () => {
            toast.success('Tạo đơn hàng thành công!');
            form.resetFields();
            setSelectedProducts({});
            navigate('/orders', { state: { refresh: true } });
        },
        onError: (err: any) => {
            toast.error(`Tạo đơn hàng thất bại: ${err?.message ?? err}`);
        },
    });

    const [searchKeyword, setSearchKeyword] = useState('');
    const debouncedKeyword = useDebounce(searchKeyword, 400);
    const [selectedSupplier, setSelectedSupplier] = useState<string | undefined>(undefined);
    const { data: userSelection } = useGetUserSelections();
    const { data: productSelection, isFetching } = useGetAllProducts({
        keyword: debouncedKeyword,
        supplierName: selectedSupplier,
        size: 5,
    });

    const handlePick = (productId: string, variantId: string | undefined, quantity: number) => {
        setSelectedProducts((prev) => ({
            ...prev,
            [productId]: { variantId, quantity },
        }));
    };

    const handleCheck = (checked: boolean, productId: string) => {
        setSelectedProducts((prev) => {
            const newState = { ...prev };
            if (checked) newState[productId] = { quantity: 1 };
            else delete newState[productId];
            return newState;
        });
    };

    const columns = [
        {
            title: 'ID Sản phẩm',
            dataIndex: 'productId',
            key: 'productId',
            width: 150,
            ellipsis: true,
        },
        {
            title: 'Tên sản phẩm',
            dataIndex: 'productName',
            key: 'productName',
            render: (text: string) => <Text strong>{text}</Text>,
        },
        {
            title: 'Nhà cung cấp',
            dataIndex: 'supplierName',
            key: 'supplierName',
            render: (text: string) => text || <Tag color="default">Không có</Tag>,
        },
        {
            title: 'Số biến thể',
            dataIndex: 'variantCount',
            key: 'variantCount',
            render: (num: number) => <Tag color="geekblue">{num}</Tag>,
            width: 110,
            align: 'center' as const,
        },
        {
            title: 'Khoảng giá',
            key: 'priceRange',
            width: 160,
            align: 'right' as const,
            render: (_: any, record: IGetAllProductResponse) => (
                <Text>
                    {record.minPrice === record.maxPrice
                        ? formatCurrency(record.minPrice)
                        : `${formatCurrency(record.minPrice)} - ${formatCurrency(record.maxPrice)}`}
                </Text>
            ),
        },
        {
            title: 'Action',
            key: 'action',
            align: 'center' as const,
            width: 260,
            render: (_: any, record: IGetAllProductResponse) => {
                const isChecked = record.productId in selectedProducts;
                return (
                    <div style={{ display: 'flex', alignItems: 'flex-start', gap: 8 }}>
                        <input
                            type="checkbox"
                            checked={isChecked}
                            onChange={(e) => handleCheck(e.target.checked, record.productId)}
                        />
                        {isChecked && (
                            <VariantPickerCell
                                productId={record.productId}
                                selectedVariantId={selectedProducts[record.productId]?.variantId}
                                quantity={selectedProducts[record.productId]?.quantity ?? 1}
                                onPick={handlePick}
                            />
                        )}
                    </div>
                );
            },
        },
    ];

    const handleSubmit = (values: any) => {
        const selectedIds = Object.keys(selectedProducts);
        if (selectedIds.length === 0) {
            message.warning('Vui lòng chọn ít nhất 1 sản phẩm!');
            return;
        }
        if (!values.userId) {
            message.error('Vui lòng chọn khách hàng!');
            return;
        }
        const missingVariant = selectedIds.some((id) => !selectedProducts[id].variantId);
        if (missingVariant) {
            message.error('Vui lòng chọn biến thể cụ thể cho mỗi sản phẩm đã chọn!');
            return;
        }

        const requestBody: ICreateOrderRequest = {
            id: values.userId,
            shipAddress: values.shipAddress,
            paymentMethod: values.paymentMethod,
            orderItems: selectedIds.map((id) => ({
                variantId: selectedProducts[id].variantId as string,
                quantity: selectedProducts[id].quantity,
            })),
        };

        createOrder({
            userId: adminUserId,
            body: requestBody,
        });
    };

    return (
        <div style={{
            minHeight: '100vh',
            background: '#f5f5f5',
            padding: '16px 16px 24px'
        }}>
            <div style={{ maxWidth: '1000px', margin: '0 auto' }}>
                {/* Header */}
                <div style={{ marginBottom: '20px' }}>
                    <Button
                        icon={<ArrowLeftOutlined />}
                        onClick={() => navigate('/orders')}
                        size="large"
                        style={{ marginBottom: '12px' }}
                    >
                        Quay lại
                    </Button>

                    <Card
                        style={{
                            background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                            border: 'none',
                            borderRadius: '12px'
                        }}
                    >
                        <div style={{ textAlign: 'center' }}>
                            <ShoppingCartOutlined style={{ fontSize: '48px', color: '#fff', marginBottom: '8px' }} />
                            <Title level={2} style={{ color: '#fff', margin: 0 }}>
                                Tạo đơn hàng mới
                            </Title>
                            <Text style={{ color: 'rgba(255,255,255,0.9)', fontSize: '14px' }}>
                                Chọn khách hàng và sản phẩm để tạo đơn hàng
                            </Text>
                        </div>
                    </Card>
                </div>

                <Card style={{ borderRadius: '12px', boxShadow: '0 2px 8px rgba(0,0,0,0.1)' }}>
                    <Form
                        form={form}
                        layout="vertical"
                        onFinish={handleSubmit}
                        requiredMark="optional"
                    >
                        {/* Khách hàng */}
                        <div style={{ marginBottom: '24px' }}>
                            <Title level={5} style={{ marginBottom: '16px', color: '#1890ff' }}>
                                <UserOutlined /> Thông tin khách hàng
                            </Title>
                            <Form.Item
                                name="userId"
                                label="Chọn khách hàng"
                                rules={[{ required: true, message: 'Vui lòng chọn người dùng!' }]}
                            >
                                <Select
                                    size="large"
                                    placeholder="Tìm và chọn khách hàng"
                                    showSearch
                                    filterOption={(input, option) =>
                                        (option?.label ?? '').toLowerCase().includes(input.toLowerCase())
                                    }
                                    options={
                                        userSelection?.data?.map((u: any) => ({
                                            label: `${u.firstName} ${u.lastName} (${u.userName})`,
                                            value: u.id,
                                        })) ?? []
                                    }
                                />
                            </Form.Item>
                        </div>

                        <Divider />

                        {/* Bảng sản phẩm */}
                        <div style={{ marginBottom: '24px' }}>
                            <Title level={5} style={{ marginBottom: '16px', color: '#52c41a' }}>
                                <ShoppingCartOutlined /> Danh sách sản phẩm
                            </Title>
                            {/* Bộ lọc sản phẩm */}
                            <Row gutter={[12, 12]} style={{ marginBottom: 16 }}>
                                <Col xs={24} sm={16}>
                                    <Input
                                        placeholder="Tìm sản phẩm theo tên hoặc mã..."
                                        allowClear
                                        size="large"
                                        value={searchKeyword}
                                        onChange={(e) => setSearchKeyword(e.target.value)}
                                    />
                                </Col>

                                <Col xs={24} sm={8}>
                                    <Select
                                        allowClear
                                        size="large"
                                        placeholder="Lọc theo nhà cung cấp"
                                        value={selectedSupplier}
                                        onChange={(value) => setSelectedSupplier(value)}
                                        style={{ width: '100%' }}
                                        options={
                                            Array.isArray(supplierSelection?.data)
                                                ? supplierSelection.data.map((s) => ({
                                                    label: s.supplierName,
                                                    value: s.supplierName,
                                                }))
                                                : []
                                        }
                                    />
                                </Col>
                            </Row>

                            <Table
                                columns={columns}
                                dataSource={productSelection?.data?.content ?? []}
                                rowKey="productId"
                                pagination={{ pageSize: 5 }}
                                bordered
                                loading={isFetching}
                            />
                        </div>

                        <Divider />

                        {/* Địa chỉ giao hàng */}
                        <div style={{ marginBottom: '24px' }}>
                            <Title level={5} style={{ marginBottom: '16px', color: '#fa8c16' }}>
                                <EnvironmentOutlined /> Thông tin giao hàng
                            </Title>

                            <Form.Item
                                name="shipAddress"
                                label="Địa chỉ giao hàng"
                                rules={[{ required: true, message: 'Vui lòng nhập địa chỉ!' }]}
                            >
                                <Input.TextArea
                                    size="large"
                                    placeholder="VD: 123 Nguyễn Trãi, Quận 1, TP.HCM"
                                    rows={3}
                                    showCount
                                    maxLength={200}
                                />
                            </Form.Item>
                        </div>

                        <Divider />

                        {/* Thanh toán */}
                        <div style={{ marginBottom: '32px' }}>
                            <Title level={5} style={{ marginBottom: '16px', color: '#eb2f96' }}>
                                <CreditCardOutlined /> Phương thức thanh toán
                            </Title>

                            <Form.Item
                                name="paymentMethod"
                                label="Chọn phương thức"
                                rules={[{ required: true, message: 'Vui lòng chọn phương thức thanh toán!' }]}
                            >
                                <Select
                                    size="large"
                                    placeholder="Chọn phương thức thanh toán"
                                    options={[
                                        { label: '💵 Tiền mặt (COD)', value: 'CASH' },
                                        { label: '🏦 VNPAY', value: 'VN_PAY' },
                                        { label: '💳 PAYPAL', value: 'PAY_PAL' },
                                    ]}
                                />
                            </Form.Item>
                        </div>

                        {/* Nút hành động */}
                        <Row gutter={[12, 12]}>
                            <Col xs={24} sm={12} md={12}>
                                <Button
                                    size="large"
                                    block
                                    onClick={() => navigate('/orders')}
                                    disabled={isPending}
                                    style={{ height: '48px' }}
                                >
                                    Hủy bỏ
                                </Button>
                            </Col>
                            <Col xs={24} sm={12} md={12}>
                                <Button
                                    type="primary"
                                    size="large"
                                    block
                                    htmlType="submit"
                                    loading={isPending}
                                    style={{ height: '48px' }}
                                    icon={<ShoppingCartOutlined />}
                                >
                                    Tạo đơn hàng
                                </Button>
                            </Col>
                        </Row>
                    </Form>
                </Card>
            </div>
        </div>
    );
};

export default CreateOrderPage;
