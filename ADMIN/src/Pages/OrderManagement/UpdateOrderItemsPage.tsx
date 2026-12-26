import React, { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import {
  Table,
  InputNumber,
  Typography,
  Button,
  Space,
  message,
  Card,
  Spin,
  Popconfirm,
  Input,
  Row,
  Col,
  Select,
  Affix,
  Badge,
  Tag,
} from "antd";
import {
  ArrowLeftOutlined,
  DeleteOutlined,
  PlusOutlined,
  ShoppingCartOutlined,
  SearchOutlined,
  FilterOutlined,
} from "@ant-design/icons";
import { useUpdateOrderItem } from "./Hook/useUpdateOrderItem";
import { useGetOrderDetail } from "./Hook/useGetOrderDetail";
import { useGetAllProducts } from "@/Pages/ProductManagement/Hook/useGetAllProducts";
import { useGetProductDetail } from "@/Pages/ProductManagement/Hook/useGetProductDetail";
import { IGetAllProductResponse } from "@/Interface/Product/IGetAllProducts";
import { IProductVariantRes } from "@/Interface/Product/IProductVariant";
import { useDebounce } from "@/Hook/useDebounce";
import { formatCurrency } from "@/Utils/ulti";
import { toast } from "react-toastify";

const { Title, Text } = Typography;

interface SelectedItem {
  variantId?: string;
  quantity: number;
}

// Gia nam o variant, khong con o GetProductSelectionRes - can fetch chi tiet product de chon
// dung bien the cu the (gia/ton kho hien theo tung bien the) truoc khi them vao don.
interface VariantPickerCellProps {
  productId: string;
  selectedVariantId?: string;
  quantity: number;
  onPick: (productId: string, variantId: string | undefined, quantity: number) => void;
  onVariantsLoaded: (productId: string, variants: IProductVariantRes[]) => void;
}

const VariantPickerCell: React.FC<VariantPickerCellProps> = ({
  productId,
  selectedVariantId,
  quantity,
  onPick,
  onVariantsLoaded,
}) => {
  const { data, isLoading } = useGetProductDetail(productId);
  const variants = data?.data?.variants ?? [];

  useEffect(() => {
    if (variants.length > 0) {
      onVariantsLoaded(productId, variants);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [data]);

  return (
    <Space size="small" direction="vertical">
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
        notFoundContent={isLoading ? "Đang tải..." : "Không có biến thể"}
      />
      {selectedVariantId && (
        <InputNumber
          min={1}
          max={variants.find((v) => v.variantId === selectedVariantId)?.quantity}
          value={quantity}
          onChange={(v) => onPick(productId, selectedVariantId, Math.max(1, v ?? 1))}
          style={{ width: 90 }}
          size="small"
        />
      )}
    </Space>
  );
};

const UpdateOrderItemsPage: React.FC = () => {
  const { orderId } = useParams();
  const navigate = useNavigate();

  const [items, setItems] = useState<any[]>([]);
  const [selectedProducts, setSelectedProducts] = useState<Record<string, SelectedItem>>({});
  const [variantsCache, setVariantsCache] = useState<Record<string, IProductVariantRes[]>>({});
  const [searchKeyword, setSearchKeyword] = useState("");
  const debouncedKeyword = useDebounce(searchKeyword, 400);
  const [selectedSupplier, setSelectedSupplier] = useState<string | undefined>(
    undefined
  );

  const {
    data: orderDetail,
    isLoading,
    refetch,
  } = useGetOrderDetail(orderId!, { enabled: !!orderId });
  const { data: productSelection, isFetching } = useGetAllProducts({
    keyword: debouncedKeyword,
    supplierName: selectedSupplier,
    size: 50,
  });
  const products: IGetAllProductResponse[] = productSelection?.data?.content ?? [];

  const { mutate: updateOrderItem, isPending } = useUpdateOrderItem(orderId!, {
    onSuccess: () => {
      toast.success("Cập nhật sản phẩm trong đơn thành công!");
      refetch();
      navigate("/orders");
    },
    onError: (err) => {
      console.error(err);
      toast.error("Cập nhật thất bại!");
    },
  });

  useEffect(() => {
    if (orderDetail?.data?.items) {
      setItems(orderDetail.data.items);
    }
  }, [orderDetail]);

  const handleQuantityChange = (value: number, key: string) => {
    setItems((prev) =>
      prev.map((item) =>
        item.orderItemId === key ? { ...item, quantity: value } : item
      )
    );
  };
  const handleDelete = (key: string) => {
    setItems((prev) => prev.filter((item) => item.orderItemId !== key));
  };

  const handleCheck = (checked: boolean, productId: string) => {
    setSelectedProducts((prev) => {
      const newState = { ...prev };
      if (checked) newState[productId] = { quantity: 1 };
      else delete newState[productId];
      return newState;
    });
  };

  const handlePick = (productId: string, variantId: string | undefined, quantity: number) => {
    setSelectedProducts((prev) => ({
      ...prev,
      [productId]: { variantId, quantity },
    }));
  };

  const handleVariantsLoaded = (productId: string, variants: IProductVariantRes[]) => {
    setVariantsCache((prev) => (prev[productId] ? prev : { ...prev, [productId]: variants }));
  };

  const handleAddSelected = () => {
    const ids = Object.keys(selectedProducts);
    if (ids.length === 0) {
      message.warning("Vui lòng chọn ít nhất 1 sản phẩm!");
      return;
    }
    const missingVariant = ids.some((id) => !selectedProducts[id].variantId);
    if (missingVariant) {
      message.warning("Vui lòng chọn biến thể cụ thể cho mỗi sản phẩm đã chọn!");
      return;
    }

    const newProducts = ids
      .map((id) => {
        const picked = selectedProducts[id];
        const product = products.find((p) => p.productId === id);
        const variant = variantsCache[id]?.find((v) => v.variantId === picked.variantId);
        if (!variant) return null;
        return {
          orderItemId: undefined,
          productId: id,
          variantId: picked.variantId,
          productName: product?.productName ?? variant.variantLabel ?? variant.sku,
          productPrice: variant.price,
          quantity: picked.quantity,
        };
      })
      .filter((p): p is NonNullable<typeof p> => p !== null);

    setItems((prev) => [...prev, ...newProducts]);
    setSelectedProducts({});
    message.success(`Đã thêm ${newProducts.length} sản phẩm vào đơn`);
  };

  const handleSave = () => {
    const payload = {
      orderItems: items.map((i) => ({
        orderItemId: i.orderItemId,
        variantId: i.variantId,
        quantity: i.quantity,
      })),
    };
    updateOrderItem(payload);
  };

  // Tính tổng tiền
  const totalAmount = items.reduce(
    (sum, item) => sum + item.quantity * item.productPrice,
    0
  );

  const orderColumns = [
    {
      title: "Sản phẩm",
      dataIndex: "productName",
      key: "productName",
      width: "35%",
      render: (t: string) => (
        <Text strong style={{ fontSize: 14 }}>
          {t}
        </Text>
      ),
    },
    {
      title: "Số lượng",
      dataIndex: "quantity",
      width: "20%",
      align: "center" as const,
      render: (val: number, record: any) => (
        <InputNumber
          min={1}
          value={val}
          onChange={(v) => handleQuantityChange(v || 1, record.orderItemId)}
          style={{ width: 80 }}
        />
      ),
    },
    {
      title: "Đơn giá",
      dataIndex: "productPrice",
      width: "20%",
      align: "right" as const,
      render: (v: number) => (
        <Text style={{ fontSize: 14 }}>{v?.toLocaleString("vi-VN")}₫</Text>
      ),
    },
    {
      title: "Thành tiền",
      width: "15%",
      align: "right" as const,
      render: (_: any, record: any) => (
        <Text strong style={{ fontSize: 14, color: "#1890ff" }}>
          {(record.quantity * record.productPrice).toLocaleString("vi-VN")}₫
        </Text>
      ),
    },
    {
      title: "",
      key: "action",
      width: "10%",
      align: "center" as const,
      render: (_: any, record: any) => (
        <Popconfirm
          title="Xóa sản phẩm này?"
          description="Bạn có chắc chắn muốn xóa sản phẩm này khỏi đơn hàng?"
          onConfirm={() => handleDelete(record.orderItemId)}
          okText="Xóa"
          cancelText="Hủy"
        >
          <Button danger type="text" size="small" icon={<DeleteOutlined />} />
        </Popconfirm>
      ),
    },
  ];

  const productColumns = [
    {
      title: "Mã SP",
      dataIndex: "productId",
      width: 100,
      render: (id: string) => <Tag color="blue">{id}</Tag>,
    },
    {
      title: "Tên sản phẩm",
      dataIndex: "productName",
      width: "20%",
      render: (text: string) => (
        <Text strong style={{ fontSize: 14 }}>
          {text}
        </Text>
      ),
    },
    {
      title: "Nhà cung cấp",
      dataIndex: "supplierName",
      width: "10%",
      render: (text: string) => (
        <Tag color="green">{text || "Không có"}</Tag>
      ),
    },
    {
      title: "Tồn kho",
      dataIndex: "totalQuantity",
      width: 100,
      align: "center" as const,
      render: (qty: number) => (
        <Badge
          count={qty}
          showZero
          color={qty > 10 ? "#52c41a" : qty > 0 ? "#faad14" : "#ff4d4f"}
          style={{ fontSize: 12 }}
        />
      ),
    },
    {
      title: "Khoảng giá",
      width: 160,
      align: "right" as const,
      render: (_: any, record: IGetAllProductResponse) => (
        <Text style={{ fontSize: 14 }}>
          {record.minPrice === record.maxPrice
            ? formatCurrency(record.minPrice)
            : `${formatCurrency(record.minPrice)} - ${formatCurrency(record.maxPrice)}`}
        </Text>
      ),
    },
    {
      title: "Chọn biến thể",
      key: "action",
      width: 260,
      align: "center" as const,
      render: (_: any, record: IGetAllProductResponse) => {
        const isChecked = record.productId in selectedProducts;
        return (
          <Space size="small">
            <input
              type="checkbox"
              checked={isChecked}
              onChange={(e) => handleCheck(e.target.checked, record.productId)}
              style={{ cursor: "pointer", transform: "scale(1.2)" }}
            />
            {isChecked && (
              <VariantPickerCell
                productId={record.productId}
                selectedVariantId={selectedProducts[record.productId]?.variantId}
                quantity={selectedProducts[record.productId]?.quantity ?? 1}
                onPick={handlePick}
                onVariantsLoaded={handleVariantsLoaded}
              />
            )}
          </Space>
        );
      },
    },
  ];

  return (
    <div
      style={{
        maxWidth: 1400,
        margin: "0 auto",
        padding: "24px 24px 120px",
        background: "#f5f5f5",
        minHeight: "100vh",
      }}
    >
      <Space direction="vertical" size="large" style={{ width: "100%" }}>
        {/* Header */}
        <Card
          bordered={false}
          style={{
            boxShadow: "0 2px 8px rgba(0,0,0,0.08)",
            borderRadius: 12,
          }}
          bodyStyle={{ padding: "20px 24px" }}
        >
          <Row justify="space-between" align="middle">
            <Col>
              <Space align="center" size="middle">
                <Button
                  icon={<ArrowLeftOutlined />}
                  onClick={() => navigate("/orders")}
                  size="large"
                  type="text"
                />
                <div>
                  <Text type="secondary" style={{ fontSize: 12 }}>
                    Đơn hàng
                  </Text>
                  <Title level={3} style={{ margin: 0, marginTop: 4 }}>
                    Cập nhật đơn hàng #{orderId}
                  </Title>
                </div>
              </Space>
            </Col>
            <Col>
              <Tag color="processing" style={{ fontSize: 14, padding: "4px 12px" }}>
                <ShoppingCartOutlined /> {items.length} sản phẩm
              </Tag>
            </Col>
          </Row>
        </Card>

        {/* Sản phẩm hiện tại */}
        <Card
          title={
            <Space>
              <ShoppingCartOutlined style={{ fontSize: 18, color: "#1890ff" }} />
              <Text strong style={{ fontSize: 16 }}>
                Sản phẩm trong đơn hàng
              </Text>
            </Space>
          }
          bordered={false}
          style={{
            boxShadow: "0 2px 8px rgba(0,0,0,0.08)",
            borderRadius: 12,
          }}
          bodyStyle={{ padding: "24px" }}
        >
          <Spin spinning={isLoading}>
            <Table
              columns={orderColumns}
              dataSource={items}
              pagination={false}
              bordered={false}
              rowKey={(r) => r.orderItemId || r.variantId || r.productId}
              scroll={{ x: "max-content" }}
              locale={{ emptyText: "Chưa có sản phẩm nào trong đơn" }}
              summary={() => (
                <Table.Summary fixed>
                  <Table.Summary.Row style={{ background: "#fafafa" }}>
                    <Table.Summary.Cell index={0} colSpan={3} align="right">
                      <Text strong style={{ fontSize: 16 }}>
                        Tổng tiền:
                      </Text>
                    </Table.Summary.Cell>
                    <Table.Summary.Cell index={1} align="right">
                      <Text
                        strong
                        style={{ fontSize: 18, color: "#ff4d4f" }}
                      >
                        {totalAmount.toLocaleString("vi-VN")}₫
                      </Text>
                    </Table.Summary.Cell>
                    <Table.Summary.Cell index={2} />
                  </Table.Summary.Row>
                </Table.Summary>
              )}
            />
          </Spin>
        </Card>

        {/* Thêm sản phẩm mới */}
        <Card
          title={
            <Space>
              <PlusOutlined style={{ fontSize: 18, color: "#52c41a" }} />
              <Text strong style={{ fontSize: 16 }}>
                Thêm sản phẩm vào đơn hàng
              </Text>
            </Space>
          }
          bordered={false}
          style={{
            boxShadow: "0 2px 8px rgba(0,0,0,0.08)",
            borderRadius: 12,
          }}
          bodyStyle={{ padding: "24px" }}
        >
          <Space direction="vertical" style={{ width: "100%" }} size="large">
            {/* Bộ lọc */}
            <Card
              bordered={false}
              style={{ background: "#fafafa", borderRadius: 8 }}
              bodyStyle={{ padding: 16 }}
            >
              <Row gutter={[16, 16]}>
                <Col xs={24} md={16}>
                  <Input
                    prefix={<SearchOutlined style={{ color: "#bfbfbf" }} />}
                    placeholder="Tìm kiếm sản phẩm theo tên hoặc mã..."
                    allowClear
                    value={searchKeyword}
                    onChange={(e) => setSearchKeyword(e.target.value)}
                    size="large"
                  />
                </Col>
                <Col xs={24} md={8}>
                  <Select
                    prefix={<FilterOutlined />}
                    allowClear
                    placeholder="Lọc theo nhà cung cấp"
                    value={selectedSupplier}
                    onChange={(value) => setSelectedSupplier(value)}
                    style={{ width: "100%" }}
                    size="large"
                    options={[
                      ...Array.from(
                        new Set(products.map((p) => p.supplierName).filter(Boolean))
                      ).map((name) => ({
                        label: name,
                        value: name,
                      })),
                    ]}
                  />
                </Col>
              </Row>
            </Card>

            <Table
              columns={productColumns}
              dataSource={products.filter(
                (p) => !items.some((item) => item.productId === p.productId)
              )}
              rowKey="productId"
              pagination={{
                pageSize: 8,
                showSizeChanger: false,
                showTotal: (total) => `Tổng ${total} sản phẩm`,
              }}
              bordered={false}
              loading={isFetching}
              scroll={{ x: "max-content" }}
              locale={{ emptyText: "Không tìm thấy sản phẩm phù hợp" }}
            />

            <Button
              type="primary"
              icon={<PlusOutlined />}
              onClick={handleAddSelected}
              size="large"
              disabled={Object.keys(selectedProducts).length === 0}
              style={{ borderRadius: 8 }}
            >
              Thêm {Object.keys(selectedProducts).length > 0 && `(${Object.keys(selectedProducts).length})`} sản phẩm đã chọn
            </Button>
          </Space>
        </Card>
      </Space>

      {/* Action Bar */}
      <Affix offsetBottom={0}>
        <Card
          style={{
            boxShadow: "0 -4px 16px rgba(0,0,0,0.12)",
            border: "none",
            borderRadius: "12px 12px 0 0",
          }}
          bodyStyle={{ padding: "20px 32px" }}
        >
          <Row justify="space-between" align="middle">
            <Col>
              <Space size="large">
                <div>
                  <Text type="secondary" style={{ fontSize: 12 }}>
                    Tổng sản phẩm
                  </Text>
                  <div>
                    <Text strong style={{ fontSize: 20 }}>
                      {items.length}
                    </Text>
                  </div>
                </div>
                <div>
                  <Text type="secondary" style={{ fontSize: 12 }}>
                    Tổng tiền
                  </Text>
                  <div>
                    <Text strong style={{ fontSize: 20, color: "#ff4d4f" }}>
                      {totalAmount.toLocaleString("vi-VN")}₫
                    </Text>
                  </div>
                </div>
              </Space>
            </Col>
            <Col>
              <Space size="middle">
                <Button onClick={() => navigate("/orders")} size="large">
                  Hủy
                </Button>
                <Button
                  type="primary"
                  loading={isPending}
                  onClick={handleSave}
                  disabled={items.length === 0}
                  size="large"
                  style={{ minWidth: 140 }}
                >
                  Lưu thay đổi
                </Button>
              </Space>
            </Col>
          </Row>
        </Card>
      </Affix>
    </div>
  );
};

export default UpdateOrderItemsPage;
