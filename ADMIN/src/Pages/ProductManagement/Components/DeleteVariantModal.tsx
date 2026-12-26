import React from 'react';
import { Modal, Button, Typography } from 'antd';
import { ExclamationCircleOutlined } from '@ant-design/icons';
import { useDeleteProductVariant } from '../Hook/useDeleteProductVariant';
import { toast } from 'react-toastify';
const { Text } = Typography;

interface DeleteVariantModalProps {
  visible: boolean;
  onCancel: () => void;
  variantId: string;
  variantLabel: string;
  onSuccess?: () => void;
}

const DeleteVariantModal: React.FC<DeleteVariantModalProps> = ({
  visible,
  onCancel,
  variantId,
  variantLabel,
  onSuccess,
}) => {
  const deleteVariantMutation = useDeleteProductVariant({
    onSuccess: () => {
      toast.success('Xóa biến thể thành công!');
      onSuccess?.();
    },
    onError: (error: Error) => {
      toast.error(`Lỗi khi xóa biến thể: ${error.message}`);
    },
  });

  const handleConfirm = async () => {
    try {
      await deleteVariantMutation.mutateAsync(variantId);
    } catch (err) {
      toast.error(`Thao tác đang gặp trục trặc - ${err} !`);
    } finally {
      onCancel();
    }
  };

  const loading = deleteVariantMutation.isPending;

  return (
    <Modal
      title={
        <div className="flex items-center">
          <ExclamationCircleOutlined className="text-red-500 mr-2" />
          <Text strong>Xác nhận xóa biến thể</Text>
        </div>
      }
      open={visible}
      onCancel={onCancel}
      footer={[
        <Button key="cancel" onClick={onCancel} disabled={loading}>
          Hủy
        </Button>,
        <Button key="confirm" type="primary" danger onClick={handleConfirm} loading={loading} disabled={loading}>
          Xóa
        </Button>,
      ]}
      centered
      width={400}
      closable={!loading}
      maskClosable={!loading}
    >
      <Text>
        Bạn có chắc chắn muốn xóa biến thể "<Text strong>{variantLabel}</Text>" không?
        Hành động này không thể hoàn tác.
      </Text>
    </Modal>
  );
};

export default DeleteVariantModal;
