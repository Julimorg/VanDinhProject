import React from 'react';
import { Card, InputNumber, Space, Image, Tag, Popconfirm, Button, Skeleton } from 'antd';
import { DeleteOutlined, SaveOutlined } from '@ant-design/icons';

interface CartItem {
  cartItemId: string;
  product: {
    productName: string;
    productImage: string[];
    categoryName?: string;
    variantLabel?: string;
    sku: string;
    packSpec?: string;
    unit?: string;
    productPrice: number;
    productQuantity: number;
  };
}

interface CartItemsCardProps {
  localCart: CartItem[];
  isLoading: boolean;
  handleQuantityChange: (cartItemId: string, value: number) => void;
  handleRemoveItem: (cartItemId: string) => void;
  formatCurrency: (amount: number) => string;
  handleUpdateItem: (cartItemId: string) => void;
}

const CartItemsCard: React.FC<CartItemsCardProps> = ({
  localCart,
  isLoading,
  handleQuantityChange,
  handleRemoveItem,
  formatCurrency,
  handleUpdateItem,
}) => {
  if (isLoading) {
    return (
      <div className="space-y-4">
        {Array.from({ length: 3 }).map((_, idx) => (
          <Card key={idx}>
            <Skeleton avatar paragraph={{ rows: 3 }} active />
          </Card>
        ))}
      </div>
    );
  }

  return (
    <div className="lg:col-span-2 space-y-4">
      {localCart.map((item) => (
        <Card key={item.cartItemId} className="hover:shadow-lg transition-shadow">
          <div className="flex flex-col sm:flex-row gap-4">
            <div className="flex-shrink-0">
              <Image
                src={item.product.productImage[0]}
                alt={item.product.productName}
                width={120}
                height={120}
                className="rounded-lg object-cover"
                fallback="data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg=="
              />
            </div>
            <div className="flex-1 min-w-0">
              <div className="flex justify-between items-start mb-2">
                <div>
                  <h3 className="text-lg font-semibold text-gray-900 mb-1">{item.product.productName}</h3>
                  <Space size="small" wrap>
                    {item.product.categoryName && <Tag color="blue">{item.product.categoryName}</Tag>}
                    {item.product.variantLabel && <Tag color="purple">{item.product.variantLabel}</Tag>}
                    <Tag>{item.product.sku}</Tag>
                  </Space>
                </div>
                <Popconfirm
                  title="Xóa sản phẩm"
                  description="Bạn có chắc muốn xóa sản phẩm này?"
                  onConfirm={() => handleRemoveItem(item.cartItemId)}
                  okText="Xóa"
                  cancelText="Hủy"
                >
                  <Button type="text" danger icon={<DeleteOutlined />} />
                </Popconfirm>
              </div>

              <p className="text-sm text-gray-600 mb-3">
                {item.product.packSpec} {item.product.unit && `- ${item.product.unit}`}
              </p>

              <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
                <div className="flex flex-col sm:flex-row items-start sm:items-center gap-2"> 
                  <div className="flex items-center gap-2">
                    <span className="text-sm text-gray-600">Số lượng:</span>
                    <InputNumber
                      min={1}
                      max={100}
                      value={item.product.productQuantity}
                      onChange={(value) => handleQuantityChange(item.cartItemId, value!)}
                      className="w-20 sm:w-24"
                    />
                  </div>
                  <Button
                    type="primary"
                    icon={<SaveOutlined />}
                    onClick={() => handleUpdateItem(item.cartItemId)}
                    className="sm:mt-0 mt-2 w-full sm:w-auto"
                  >
                    Cập nhật
                  </Button>
                </div>

                <div className="text-right">
                  <p className="text-lg font-bold text-blue-600">
                    {formatCurrency(item.product.productPrice * item.product.productQuantity)}
                  </p>
                  <p className="text-sm text-gray-500">
                    {formatCurrency(item.product.productPrice)} / {item.product.unit}
                  </p>
                </div>
              </div>
            </div>
          </div>
        </Card>
      ))}
    </div>
  );
};

export default CartItemsCard;