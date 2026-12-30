import React, { useState, useEffect } from 'react';
import {
  Table,
  Pagination,
  Input,
  Button,
  Space,
  Typography,
  Image,
  Tag,
  Select,
  Spin,
  Alert,
  List,
  Modal,
  Upload,
  Divider,
  Tooltip,
  Descriptions,
  Avatar,
} from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { useNavigate, useLocation, Outlet } from 'react-router-dom';
import {
  SearchOutlined,
  CalendarOutlined,
  SortAscendingOutlined,
  PlusOutlined,
  FilterOutlined,
  EyeOutlined,
  DeleteOutlined,
  DownloadOutlined,
  UploadOutlined,
  ExportOutlined,
  BgColorsOutlined,
  ToolOutlined,
  ExperimentOutlined,
  WarningOutlined,
  PictureOutlined,
} from '@ant-design/icons';
import type { IGetAllProductResponse } from '@/Interface/Product/IGetAllProducts';
import { useDebounce } from '@/Hook/useDebounce';
import { useGetAllProducts } from './Hook/useGetAllProducts';
import { formatCurrency } from '@/Utils/ulti';
import ConfirmDeleteModal from './Components/DeleteProductModal';
import { IImportRowError } from '@/Interface/Product/IImportExcelFile';
import {
  useImportProductExcel,
  useDownloadProductImportTemplate,
  useExportProductExcel,
  ImportExcelError,
} from './Hook/useImportProductExcel';
const { Title, Text } = Typography;

// Enum cố định — khớp với ProducType bên BE (suy ra từ category, không còn client tự chọn ở Product)
const PRODUCT_TYPE_FILTER_OPTIONS = [
  { value: 'Tất cả', label: 'Tất cả loại' },
  { value: 'PAINT', label: 'Sơn' },
  { value: 'TOOL', label: 'Dụng cụ' },
  { value: 'CHEMICAL', label: 'Hóa chất' },
  { value: 'OTHER', label: 'Khác' },
];

const PRODUCT_TYPE_TAG_MAP: Record<string, { label: string; color: string; icon: React.ReactNode }> = {
  PAINT: { label: 'Sơn', color: 'purple', icon: <BgColorsOutlined /> },
  TOOL: { label: 'Dụng cụ', color: 'blue', icon: <ToolOutlined /> },
  CHEMICAL: { label: 'Hóa chất', color: 'green', icon: <ExperimentOutlined /> },
  OTHER: { label: 'Khác', color: 'default', icon: null },
};

const ProductList: React.FC = () => {
  const navigate = useNavigate();
  const location = useLocation();

  const isChildRoute = location.pathname !== '/products';

  const [importErrorModalOpen, setImportErrorModalOpen] = useState(false);
  const [importRowErrors, setImportRowErrors] = useState<IImportRowError[]>([]);

  const importExcelMutation = useImportProductExcel();
  const downloadTemplateMutation = useDownloadProductImportTemplate();
  const exportExcelMutation = useExportProductExcel();

  const handleImportExcel = (file: File) => {
    importExcelMutation.mutate(file, {
      onSuccess: () => {
        refetch();
      },
      onError: (error: ImportExcelError) => {
        if (error.rowErrors?.length) {
          setImportRowErrors(error.rowErrors);
          setImportErrorModalOpen(true);
        }
      },
    });
    return false;
  };
  //? State filters (params cho hook)
  const [filters, setFilters] = useState({
    keyword: '',
    categoryName: undefined as string | undefined,
    supplierName: undefined as string | undefined,
    productType: undefined as string | undefined,
    page: 0,
    size: 5,
    sort: 'createAt,desc',
  });

  //? State cho modal xóa
  const [deleteModalVisible, setDeleteModalVisible] = useState(false);
  const [productToDelete, setProductToDelete] = useState<IGetAllProductResponse | null>(null);

  //? Debounce cho search
  const debouncedKeyword = useDebounce(filters.keyword, 300);

  //? Unique lists
  const [uniqueCategories, setUniqueCategories] = useState<string[]>(['Tất cả']);
  const [uniqueSuppliers, setUniqueSuppliers] = useState<string[]>(['Tất cả']);

  const { data, isLoading, error, refetch } = useGetAllProducts(
    {
      ...filters,
      keyword: debouncedKeyword,
    },
    {
      enabled: !isChildRoute,
    }
  );

  const products = React.useMemo(
    () => (data?.data?.content || []) as IGetAllProductResponse[],
    [data?.data?.content]
  );

  const pagination = data?.data?.page || {
    size: filters.size,
    number: filters.page,
    totalElements: 0,
    totalPages: 0,
  };

  //?  Update unique lists
  useEffect(() => {
    if (products.length > 0) {
      const categories = [
        'Tất cả',
        ...new Set(
          products
            .map((p) => p.categoryName)
            .filter((c): c is string => c !== null && c !== undefined)
        ),
      ];
      const suppliers = ['Tất cả', ...new Set(products.map((p) => p.supplierName))];
      setUniqueCategories(categories);
      setUniqueSuppliers(suppliers);
    }
  }, [products]);

  // Thiet ke lai table de hien du thong tin (gia/ton/trang thai variant/giam gia) ma khong tran:
  // - Got thumbnail + ten san pham vao 1 cot, fix 2 dau (trai: san pham, phai: hanh dong) de
  //   cuon ngang khong mat dau dong.
  // - Cot "Tồn kho" gop them canh bao sap het hang (lowStockCount) thay vi tach rieng cot.
  // - Cot "Giá" gop luon muc giam gia cao nhat (maxDiscount) neu co.
  // - ID, mo ta, ngay tao, anh day du... chuyen vao dong mo rong (expandable row) - van xem duoc
  //   day du khi can, nhung khong chiem cho tren dong chinh.
  const columns: ColumnsType<IGetAllProductResponse> = [
    {
      title: 'Sản phẩm',
      dataIndex: 'productName',
      key: 'productName',
      width: 260,
      fixed: 'left',
      render: (text: string, record) => (
        <Space>
          {record.productImage?.length > 0 ? (
            <Image
              src={record.productImage[0]}
              alt={text}
              width={44}
              height={44}
              style={{ objectFit: 'cover', borderRadius: 8 }}
              preview={false}
            />
          ) : (
            <Avatar shape="square" size={44} icon={<PictureOutlined />} />
          )}
          <Tooltip title={text}>
            <Text strong style={{ fontSize: 14, maxWidth: 180 }} ellipsis>
              {text}
            </Text>
          </Tooltip>
        </Space>
      ),
    },
    {
      title: 'Loại',
      dataIndex: 'productType',
      key: 'productType',
      width: 100,
      render: (type: string) => {
        const info = PRODUCT_TYPE_TAG_MAP[type];
        return info ? (
          <Tag icon={info.icon} color={info.color}>
            {info.label}
          </Tag>
        ) : (
          <Text type="secondary">{type || 'N/A'}</Text>
        );
      },
    },
    {
      title: 'Nhà cung cấp',
      dataIndex: 'supplierName',
      key: 'supplierName',
      width: 140,
      ellipsis: { showTitle: false },
      render: (name: string) => <Tooltip title={name}>{name}</Tooltip>,
    },
    {
      title: 'Danh mục',
      dataIndex: 'categoryName',
      key: 'categoryName',
      width: 150,
      render: (cat: string) =>
        cat ? (
          <Tag color="purple" style={{ whiteSpace: 'normal' }}>
            {cat}
          </Tag>
        ) : (
          <Text type="secondary">N/A</Text>
        ),
    },
    {
      title: 'Giá',
      key: 'priceRange',
      width: 190,
      render: (_, record) => (
        <Space direction="vertical" size={0}>
          <Text strong style={{ fontSize: 14 }}>
            {record.minPrice === record.maxPrice
              ? formatCurrency(record.minPrice)
              : `${formatCurrency(record.minPrice)} - ${formatCurrency(record.maxPrice)}`}
          </Text>
          {record.maxDiscount > 0 && <Tag color="red">Giảm tới {record.maxDiscount}%</Tag>}
        </Space>
      ),
    },
    {
      title: 'Tồn kho',
      key: 'stock',
      width: 150,
      render: (_, record) => (
        <Space direction="vertical" size={4}>
          <Tag color={record.totalQuantity > 0 ? 'blue' : 'red'} style={{ fontSize: 14, padding: '2px 10px' }}>
            {record.totalQuantity}
          </Tag>
          {record.lowStockCount > 0 && (
            <Tag icon={<WarningOutlined />} color="warning">
              Sắp hết: {record.lowStockCount}
            </Tag>
          )}
        </Space>
      ),
    },
    {
      title: 'Biến thể',
      key: 'variants',
      width: 130,
      render: (_, record) => (
        <Tooltip title={`${record.onlineVariantCount} đang bán / ${record.variantCount} tổng biến thể`}>
          <Tag color={record.onlineVariantCount === record.variantCount ? 'green' : 'orange'}>
            {record.onlineVariantCount}/{record.variantCount} đang bán
          </Tag>
        </Tooltip>
      ),
    },
    {
      title: 'Cập nhật',
      dataIndex: 'updateAt',
      key: 'updateAt',
      width: 110,
      render: (date: string) => new Date(date).toLocaleDateString('vi-VN'),
    },
    {
      title: 'Hành động',
      key: 'actions',
      width: 200,
      fixed: 'right',
      render: (_: any, record: IGetAllProductResponse) => (
        <Space size="small">
          <Button
            type="link"
            size="small"
            icon={<EyeOutlined />}
            onClick={() => navigate(`/products/product-detail/${record.productId}`)}
          >
            Xem
          </Button>

          <Button
            type="link"
            danger
            size="small"
            icon={<DeleteOutlined />}
            onClick={() => {
              setProductToDelete(record);
              setDeleteModalVisible(true);
            }}
          >
            Xóa
          </Button>
        </Space>
      ),
    },
  ];

  const renderExpandedRow = (record: IGetAllProductResponse) => (
    <div style={{ padding: '8px 16px' }}>
      <Descriptions column={2} size="small" bordered>
        <Descriptions.Item label="Mã sản phẩm (ID)">{record.productId}</Descriptions.Item>
        <Descriptions.Item label="Ngày tạo">
          {new Date(record.createAt).toLocaleString('vi-VN')}
        </Descriptions.Item>
        <Descriptions.Item label="Mô tả" span={2}>
          {record.productDescription || <Text type="secondary">Không có mô tả</Text>}
        </Descriptions.Item>
      </Descriptions>
      {record.productImage?.length > 0 && (
        <div style={{ marginTop: 12 }}>
          <Image.PreviewGroup>
            <Space wrap>
              {record.productImage.map((img, idx) => (
                <Image
                  key={idx}
                  src={img}
                  width={72}
                  height={72}
                  style={{ objectFit: 'cover', borderRadius: 8 }}
                />
              ))}
            </Space>
          </Image.PreviewGroup>
        </div>
      )}
    </div>
  );

  const handleSearch = (value: string) => {
    setFilters((prev) => ({ ...prev, keyword: value, page: 0 }));
  };

  const handleSort = (type: string) => {
    let newSort = 'createAt,desc';
    if (type === 'newest') newSort = 'createAt,desc';
    else if (type === 'oldest') newSort = 'createAt,asc';
    setFilters((prev) => ({ ...prev, sort: newSort, page: 0 }));
  };

  const handleCategoryFilter = (value: string) => {
    const category = value === 'Tất cả' ? undefined : value;
    setFilters((prev) => ({ ...prev, categoryName: category, page: 0 }));
  };

  const handleSupplierFilter = (value: string) => {
    const supplier = value === 'Tất cả' ? undefined : value;
    setFilters((prev) => ({ ...prev, supplierName: supplier, page: 0 }));
  };

  const handleProductTypeFilter = (value: string) => {
    const productType = value === 'Tất cả' ? undefined : value;
    setFilters((prev) => ({ ...prev, productType, page: 0 }));
  };

  const handleAddProduct = () => {
    navigate('/products/create');
  };

  const handlePageChange = (currentPage: number, pageSize: number) => {
    setFilters((prev) => ({ ...prev, page: currentPage - 1, size: pageSize }));
  };

  const handleDeleteCancel = () => {
    setDeleteModalVisible(false);
    setProductToDelete(null);
  };

  if (!isChildRoute && error) {
    return (
      <div className="min-h-screen flex justify-center items-center">
        <Alert
          message="Lỗi tải dữ liệu"
          description={
            (error as Error).message || 'Không thể kết nối đến server. Vui lòng thử lại.'
          }
          type="error"
          action={<Button onClick={() => refetch()}>Thử lại</Button>}
          showIcon
        />
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-white py-4 px-2 sm:py-6 sm:px-4 lg:px-8">
      {!isChildRoute ? (
        <>
          <Title level={2} className="text-center mb-4 sm:mb-6">
            Quản lý Sản phẩm
          </Title>

          {/* Actions + Filters */}
          <div className="bg-white rounded-lg shadow-sm p-4 sm:p-6 mb-4 sm:mb-6">
            {/* Hàng 1 — Tìm kiếm + Hành động chính */}
            <div className="w-full flex flex-col lg:flex-row justify-between items-start lg:items-center gap-4">
              <Input
                placeholder="Tìm kiếm theo tên sản phẩm, mô tả hoặc mã..."
                prefix={<SearchOutlined />}
                value={filters.keyword}
                onChange={(e) => handleSearch(e.target.value)}
                className="w-full lg:max-w-[380px]"
                size="large"
                allowClear
                onClear={() => handleSearch('')}
                style={{ borderRadius: '8px' }}
              />

              <Space size="small" wrap className="w-full lg:w-auto justify-end">
                <Button
                  type="primary"
                  icon={<PlusOutlined />}
                  size="large"
                  onClick={handleAddProduct}
                  className="min-w-[140px]"
                >
                  Thêm sản phẩm
                </Button>

                <Space.Compact>
                  <Upload accept=".xlsx,.xls" showUploadList={false} beforeUpload={handleImportExcel}>
                    <Button icon={<UploadOutlined />} size="large" loading={importExcelMutation.isPending}>
                      Import Excel
                    </Button>
                  </Upload>
                  <Button
                    icon={<DownloadOutlined />}
                    size="large"
                    onClick={() => downloadTemplateMutation.mutate()}
                    loading={downloadTemplateMutation.isPending}
                  >
                    Tải Template
                  </Button>
                  <Button
                    icon={<ExportOutlined />}
                    size="large"
                    onClick={() => exportExcelMutation.mutate()}
                    loading={exportExcelMutation.isPending}
                  >
                    Xuất Excel
                  </Button>
                </Space.Compact>
              </Space>
            </div>

            <Divider style={{ margin: '16px 0' }} />

            {/* Hàng 2 — Bộ lọc */}
            <div className="w-full flex flex-col sm:flex-row sm:items-center gap-3 flex-wrap">
              <Text type="secondary" className="hidden sm:inline whitespace-nowrap">
                Bộ lọc:
              </Text>

              <Select
                placeholder="Lọc theo loại sản phẩm"
                value={filters.productType || 'Tất cả'}
                onChange={handleProductTypeFilter}
                options={PRODUCT_TYPE_FILTER_OPTIONS}
                className="w-full sm:w-[170px]"
                size="large"
                suffixIcon={<FilterOutlined />}
                allowClear={false}
              />

              <Select
                placeholder="Lọc theo danh mục"
                value={filters.categoryName || 'Tất cả'}
                onChange={handleCategoryFilter}
                options={uniqueCategories.map((cat) => ({ value: cat, label: cat }))}
                className="w-full sm:w-[160px]"
                size="large"
                suffixIcon={<FilterOutlined />}
                allowClear={false}
                showSearch
              />

              <Select
                placeholder="Lọc theo nhà cung cấp"
                value={filters.supplierName || 'Tất cả'}
                onChange={handleSupplierFilter}
                options={uniqueSuppliers.map((sup) => ({ value: sup, label: sup }))}
                className="w-full sm:w-[170px]"
                size="large"
                suffixIcon={<FilterOutlined />}
                allowClear={false}
                showSearch
              />

              <Space.Compact className="ml-0 sm:ml-2">
                <Button
                  icon={<SortAscendingOutlined />}
                  onClick={() => handleSort('all')}
                  type={filters.sort === 'createAt,desc' ? 'primary' : 'default'}
                  size="large"
                >
                  Tất cả
                </Button>
                <Button
                  icon={<CalendarOutlined />}
                  onClick={() => handleSort('newest')}
                  type={filters.sort === 'createAt,desc' ? 'primary' : 'default'}
                  size="large"
                >
                  Mới nhất
                </Button>
                <Button
                  icon={<CalendarOutlined />}
                  onClick={() => handleSort('oldest')}
                  type={filters.sort === 'createAt,asc' ? 'primary' : 'default'}
                  size="large"
                >
                  Cũ nhất
                </Button>
              </Space.Compact>
            </div>
          </div>

          {/* Table */}
          <div className="bg-white rounded-lg shadow-sm overflow-hidden">
            <Spin spinning={isLoading}>
              <Table<IGetAllProductResponse>
                columns={columns}
                dataSource={products}
                pagination={false}
                scroll={{ x: 1430 }}
                rowKey="productId"
                className="border-none"
                locale={{ emptyText: 'Không có dữ liệu phù hợp' }}
                size="large"
                expandable={{ expandedRowRender: renderExpandedRow }}
              />
            </Spin>
          </div>

          {/* Pagination */}
          {pagination.totalPages > 1 && (
            <div className="bg-white rounded-lg shadow-sm p-3 sm:p-4 mt-4 sm:mt-6 flex justify-center">
              <Pagination
                current={pagination.number + 1}
                total={pagination.totalElements}
                pageSize={pagination.size}
                showSizeChanger
                showQuickJumper
                showTotal={(total, range) => `${range[0]}-${range[1]} của ${total} sản phẩm`}
                onChange={handlePageChange}
                onShowSizeChange={handlePageChange}
                size="small"
                className="lg:min-w-[400px]"
                disabled={pagination.totalPages <= 1}
              />
            </div>
          )}
        </>
      ) : (
        <Outlet />
      )}

      {/* Modal xác nhận xóa */}
      <ConfirmDeleteModal
        visible={deleteModalVisible}
        onCancel={handleDeleteCancel}
        productId={productToDelete?.productId || ''}
        productName={productToDelete?.productName || ''}
        onSuccess={refetch}
      />

      {/* Modal hiển thị chi tiết lỗi import Excel */}
      <Modal
        title={`Import thất bại — ${importRowErrors.length} dòng bị lỗi`}
        open={importErrorModalOpen}
        onCancel={() => setImportErrorModalOpen(false)}
        footer={
          <Button key="close" onClick={() => setImportErrorModalOpen(false)}>
            Đóng
          </Button>
        }
        width={600}
      >
        <List
          dataSource={importRowErrors}
          renderItem={(item) => (
            <List.Item>
              <List.Item.Meta
                title={`Dòng ${item.rowNumber}`}
                description={
                  <ul style={{ marginBottom: 0, paddingLeft: 20 }}>
                    {item.messages.map((msg, idx) => (
                      <li key={idx}>{msg}</li>
                    ))}
                  </ul>
                }
              />
            </List.Item>
          )}
        />
      </Modal>
    </div>
  );
};

export default ProductList;