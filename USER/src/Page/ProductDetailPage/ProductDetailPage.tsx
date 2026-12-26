import { useAuthStore } from "@/Middleware/useAuthStoreWithLocal";
import { useCartStore } from "@/Middleware/useCartStore";
import { message, Spin, Button, Row, Col, Radio } from "antd";
import React from "react";
import { useParams, useNavigate } from "react-router-dom";
import { toast } from "react-toastify";
import { useAddProductToCart } from "../ProductPage/Hook/useAddProductToCart";
import ProductActions from "./Components/ProductAction";
import ProductBreadcrumb from "./Components/ProductBreadCrumb";
import { useGetProductDetail } from "./Hook/useGetProductDetail";
import ProductDetailInfo from "./Components/ProductDetailInfo";
import ProductExtraSpecs from "./Components/ProductExtraSpecs";
import ProductSupplierInfo from "./Components/ProductSupplierInfo";
import type { PublicProductDetail } from "@/Interface/Product/IGetProductsDetail";
import ProductAboutCard from "./Components/ProductAboutCard";
import ProductGallery from "./Components/ProductGallery";
import ProductOverviewInfo from "./Components/ProductOverviewInfo";

const ProductDetailPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { id: userId } = useAuthStore();
  const { data, isLoading, isError } = useGetProductDetail(id);
  const addCartMutation = useAddProductToCart(userId ?? '');
  const setCartCount = useCartStore((state) => state.setCartCount);

  const [quantity, setQuantity] = React.useState(1);
  const [previewImage, setPreviewImage] = React.useState('');
  const [selectedVariantId, setSelectedVariantId] = React.useState<string>();

  const product = data?.data as unknown as PublicProductDetail | undefined;

  //? 1 product line co the co nhieu variant (vd Base A - 5L, Base A - 18L) - gia/ton kho that
  //? luon thuoc ve variant duoc chon, khong phai cua ca product line.
  const selectedVariant = React.useMemo(() => {
    if (!product?.variants?.length) return undefined;
    return product.variants.find((v) => v.variantId === selectedVariantId) ?? product.variants[0];
  }, [product, selectedVariantId]);

  React.useEffect(() => {
    setQuantity(1);
  }, [selectedVariant?.variantId]);

  const handleAddToCart = () => {
    if (!userId) return message.error('Vui lòng đăng nhập!');
    if (!product || !selectedVariant) return;

    addCartMutation.mutate(
      { variantId: selectedVariant.variantId, quantity },
      {
        onSuccess: () => {
          toast.success(`${product.productName} đã thêm vào giỏ!`);
          setCartCount(useCartStore.getState().cartCount + quantity);
        },
        onError: () => message.error('Thêm thất bại!'),
      }
    );
  };

  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <Spin size="large" tip="Đang tải..." />
      </div>
    );
  }

  if (isError || !product || !selectedVariant) {
    return (
      <div className="text-center py-20 px-4">
        <Button type="primary" size="large" onClick={() => navigate('/products')}>
          Quay lại danh sách sản phẩm
        </Button>
      </div>
    );
  }

  const isOutOfStock = selectedVariant.quantity === 0 || selectedVariant.status === 'ARCHIVED';
  const activeDetail = selectedVariant.paintDetail || selectedVariant.toolDetail || selectedVariant.chemicalDetail;

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-6xl mx-auto px-3 sm:px-4 lg:px-6 py-4 sm:py-6">
        <ProductBreadcrumb categoryName={product.categoryName} productName={product.productName} />

        {/* Card tổng quan: ảnh | thông tin + giá + list + nút mua */}
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-4 sm:p-6 lg:p-8">
          <Row gutter={[24, 24]}>
            <Col xs={24} md={10} lg={9}>
              <ProductGallery
                images={product.productImage}
                productName={product.productName}
                previewImage={previewImage}
                setPreviewImage={setPreviewImage}
              />
            </Col>

            <Col xs={24} md={14} lg={15}>
              <ProductOverviewInfo
                productName={product.productName}
                supplierName={product.supplierName}
                productPrice={selectedVariant.price}
                productQuantity={selectedVariant.quantity}
                productCode={selectedVariant.sku}
                categoryName={product.categoryName}
                productVolume={selectedVariant.packSpec}
                productUnit={selectedVariant.unit}
                discount={selectedVariant.discount}
                colorName={selectedVariant.paintDetail?.colorName}
                colorCode={selectedVariant.paintDetail?.hexCode}
              />

              {product.variants.length > 1 && (
                <div className="mt-4 sm:mt-5">
                  <span className="text-sm font-medium text-gray-700 block mb-2">Phân loại:</span>
                  <Radio.Group
                    value={selectedVariant.variantId}
                    onChange={(e) => setSelectedVariantId(e.target.value)}
                    optionType="button"
                    buttonStyle="solid"
                  >
                    {product.variants.map((variant) => (
                      <Radio.Button key={variant.variantId} value={variant.variantId} disabled={variant.status === 'ARCHIVED'}>
                        {variant.variantLabel || variant.packSpec || variant.sku}
                      </Radio.Button>
                    ))}
                  </Radio.Group>
                </div>
              )}

              <div className="mt-5 sm:mt-6">
                <ProductActions
                  quantity={quantity}
                  setQuantity={setQuantity}
                  productQuantity={selectedVariant.quantity}
                  isOutOfStock={isOutOfStock}
                  onAddToCart={handleAddToCart}
                  isPending={addCartMutation.isPending}
                />
              </div>
            </Col>
          </Row>
        </div>

        {/* Hàng 3 card: About | Chi tiết loại | Supplier — 3 cột desktop, 2 cột tablet, 1 cột mobile */}
        <Row gutter={[16, 16]} className="mt-4 sm:mt-6">
          <Col xs={24} md={12} lg={8}>
            <ProductAboutCard description={product.productDescription} />
          </Col>
          <Col xs={24} md={12} lg={8}>
            <ProductDetailInfo
              paintDetail={selectedVariant.paintDetail}
              toolDetail={selectedVariant.toolDetail}
              chemicalDetail={selectedVariant.chemicalDetail}
              packSpec={selectedVariant.packSpec}
            />
          </Col>
          <Col xs={24} md={24} lg={8}>
            <ProductSupplierInfo
              supplierName={product.supplierName}
              categoryName={product.categoryName}
              productQuantity={selectedVariant.quantity}
              createAt={product.createAt}
              updateAt={product.updateAt}
            />
          </Col>
        </Row>

        {/* Extra Specifications — full width, 3 cột */}
        <div className="mt-4 sm:mt-6">
          <ProductExtraSpecs data={activeDetail?.extraSpecs} />
        </div>
      </div>
    </div>
  );
};

export default ProductDetailPage;
