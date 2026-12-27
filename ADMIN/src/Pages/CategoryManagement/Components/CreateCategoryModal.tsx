import React from 'react';
import {Modal, Form, Input, Upload, Select} from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import { useCreateCategory } from '../Hook/useCreateCategory';
import { ICreateCategoryRequest } from '@/Interface/Category/ICreateCategory';
import { PRODUC_TYPE_OPTIONS } from '@/Interface/Product/ProducType';
import { toast } from 'react-toastify';

interface CreateCategoryModalProps {
  open: boolean;
  onCancel: () => void;
}

const CreateCategoryModal: React.FC<CreateCategoryModalProps> = ({ open, onCancel }) => {
  const [form] = Form.useForm();

  const { mutate: createCategory, isPending } = useCreateCategory({
    onSuccess: () => {
      toast.success('Tạo danh mục thành công!');
      form.resetFields();
      onCancel();
    },
    onError: (err) => {
      toast.error(`Lỗi tạo danh mục: ${err.message || 'Có lỗi xảy ra'}`);
    },
  });

  const handleOk = () => {
    form.submit();
  };

  const onFinish = (values: any) => {
    const body: ICreateCategoryRequest = {
      categoryName: values.categoryName,
      categoryDescription: values.categoryDescription,
      categoryImage: (values.categoryImage?.[0] as any)?.originFileObj as File,
      type: values.type,
    };

    console.log('Tạo danh mục với dữ liệu:', body);
    createCategory(body);
  };

  return (
    <Modal
      title="Thêm danh mục mới"
      open={open}
      onOk={handleOk}
      onCancel={onCancel}
      okText="Tạo mới"
      cancelText="Hủy"
      centered
      destroyOnClose
      confirmLoading={isPending}
    >
      <Form form={form} onFinish={onFinish} layout="vertical">
        <Form.Item
          name="categoryImage"
          label="Hình ảnh danh mục"
          valuePropName="fileList"
          getValueFromEvent={(e) => (Array.isArray(e) ? e : e?.fileList)}
        >
          <Upload.Dragger
            name="categoryImage"
            listType="picture"
            maxCount={1}
            beforeUpload={() => false}
            accept="image/*"
            showUploadList={{
              showPreviewIcon: true,
              showRemoveIcon: true,
              showDownloadIcon: false,
            }}
          >
            <p className="ant-upload-drag-icon">
              <PlusOutlined />
            </p>
            <p className="ant-upload-text">Kéo thả ảnh vào đây hoặc bấm để chọn</p>
            <p className="ant-upload-hint">Chỉ chọn 1 ảnh (.jpg, .png, .jpeg)</p>
          </Upload.Dragger>
        </Form.Item>

        <Form.Item
          name="categoryName"
          label="Tên danh mục"
          rules={[{ required: true, message: 'Vui lòng nhập tên danh mục!' }]}
        >
          <Input placeholder="Nhập tên danh mục (vd: Thức ăn, Đồ uống...)" />
        </Form.Item>

        <Form.Item
          name="type"
          label="Loại danh mục"
          rules={[{ required: true, message: 'Vui lòng chọn loại danh mục!' }]}
          tooltip="Quyết định sản phẩm trong danh mục này cần loại thông tin kỹ thuật nào (sơn/dụng cụ/hóa chất) hoặc không cần (Khác). Không thể đổi khi danh mục đã có sản phẩm."
        >
          <Select placeholder="Chọn loại danh mục" options={PRODUC_TYPE_OPTIONS} />
        </Form.Item>

        <Form.Item
          name="categoryDescription"
          label="Mô tả"
          rules={[{ required: true, message: 'Vui lòng nhập mô tả!' }]}
        >
          <Input.TextArea
            placeholder="Nhập mô tả ngắn gọn về danh mục (vd: Các món ăn nhanh, món chính...)"
            rows={3}
            maxLength={300}
          />
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default CreateCategoryModal;
