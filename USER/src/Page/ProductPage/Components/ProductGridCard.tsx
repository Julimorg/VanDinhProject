import React, { useState } from 'react';
import { Card, Button } from 'antd';
import { EyeOutlined, ShoppingCartOutlined } from '@ant-design/icons';
import ImageSwiper from './ImageSwiper';
import type { IGetAllProductResponse } from '../../../Interface/Product/IGetAllProducts';
import { useProductCardUtils } from '../../../Hook/useProductCardUltis';


interface ProductGridCardProps {
  product: IGetAllProductResponse;
  onViewDetail: (id: string) => void;
}

const ProductGridCard: React.FC<ProductGridCardProps> = ({ product, onViewDetail }) => {
  const [isHovered, setIsHovered] = useState(false);

  const utils = useProductCardUtils(product);

  const stockToneClass =
    utils.isOutOfStock
      ? 'text-red-500'
      : utils.isVeryLowStock
      ? 'text-orange-500'
      : utils.isLowStock
      ? 'text-amber-500'
      : 'text-emerald-600';

  return (
    <Card
      hoverable
      onMouseEnter={() => setIsHovered(true)}
      onMouseLeave={() => setIsHovered(false)}
      className="group h-full flex flex-col overflow-hidden rounded-xl border border-gray-200 bg-white transition-all duration-300 hover:-translate-y-1 hover:shadow-[0_18px_40px_rgba(15,23,42,0.18)] hover:border-gray-300"
      bodyStyle={{ padding: 0, display: 'flex', flexDirection: 'column', height: '100%' }}
      style={{ boxShadow: isHovered ? '0 4px 12px rgba(0,0,0,0.08)' : '0 1px 3px rgba(0,0,0,0.04)' }}
    >
      {/* Image Section */}
      <div className="relative bg-gray-50">
        <ImageSwiper
          images={product.productImage}
          productName={product.productName}
          className="h-56"
        />

        {/* Stock Badge */}
        {utils.stockBadge && (
          <div className={`absolute top-2 left-2 ${utils.stockBadge.className}`}>
            {utils.stockBadge.text}
          </div>
        )}

        {/* Category Pill */}
        <div className="absolute top-2 right-2 flex flex-col items-end gap-1">
          <span className="px-2 py-0.5 rounded-full text-[10px] font-medium bg-white/90 text-gray-800 shadow-sm line-clamp-1 max-w-[9rem]">
            {product.categoryName}
          </span>
        </div>

        {/* Out of Stock Overlay */}
        {utils.isOutOfStock && (
          <div className="absolute inset-0 bg-white/90 flex items-center justify-center backdrop-blur-sm">
            <span className="text-gray-900 text-base font-semibold">Tạm hết hàng</span>
          </div>
        )}

        {/* Quick View Button (appears on hover) */}
        <div
          className={`absolute inset-x-0 bottom-0 bg-gradient-to-t from-black/60 to-transparent p-3 transition-opacity duration-300 ${
            isHovered && utils.canAddToCart ? 'opacity-100' : 'opacity-0'
          }`}
        >
          <Button
            icon={<EyeOutlined />}
            onClick={() => onViewDetail(product.productId)}
            block
            size="small"
            className="bg-white/95 hover:bg-white border-0 font-medium"
          >
            Xem nhanh
          </Button>
        </div>
      </div>

      {/* Content Section */}
      <div className="p-3 flex flex-col flex-1 bg-white">
        {/* Product Name */}
        <h3 className="font-semibold text-sm line-clamp-2 mb-1.5 text-gray-900 leading-snug min-h-[2.25rem]">
          {product.productName}
        </h3>

        {/* Supplier / Category */}
        <p className="text-[11px] text-gray-500 mb-1 line-clamp-1">
          {product.supplierName} · {product.categoryName}
        </p>

        {/* Meta info: so luong phan loai */}
        <p className="text-[11px] text-gray-400 mb-2 line-clamp-2">
          {product.variantCount} phân loại
        </p>

        {/* Price & Stock Info */}
        <div className="flex items-baseline justify-between mb-2.5">
          <div>
            <span className="text-base md:text-lg font-bold text-gray-900">
              {utils.formattedPrice}
            </span>
          </div>
          <div className={`text-[11px] font-semibold ${stockToneClass} text-right`}>
            {utils.stockDisplayText}
          </div>
        </div>

        {/* Availability helper text */}
        {!utils.isOutOfStock && (
          <div className="mb-2">
            <p className="text-[11px] text-gray-500 line-clamp-2">
              {utils.availabilityMessage}
            </p>
          </div>
        )}

        {/* Divider */}
        <div className="border-t border-gray-100 mb-3"></div>

        {/* Action Buttons */}
        <div className="mt-auto flex gap-2 pt-1">
          <Button
            type="default"
            icon={<EyeOutlined />}
            onClick={() => onViewDetail(product.productId)}
            className="flex-1 h-9 font-medium text-xs border-gray-300 hover:border-gray-400 hover:bg-gray-50"
          >
            Chi tiết
          </Button>
          <Button
            type="primary"
            icon={<ShoppingCartOutlined />}
            onClick={() => onViewDetail(product.productId)}
            disabled={!utils.canAddToCart}
            className="flex-1 h-9 font-semibold text-xs bg-gray-900 hover:bg-gray-800 border-0 disabled:bg-gray-300"
          >
            Chọn mua
          </Button>
        </div>
      </div>
    </Card>
  );
};

export default ProductGridCard;
