package com.example.service;

import com.example.common.dto.inventory.request.CreateItemInPurchaseOrderReq;
import com.example.common.dto.inventory.request.CreatePurchaseOrderReq;
import com.example.common.dto.inventory.request.UpdatePurchaseOrderReq;
import com.example.common.dto.inventory.request.UpdatePurchaseOrderStatusReq;
import com.example.common.dto.inventory.response.*;
import com.example.common.enums.ErrorCode;
import com.example.common.exception.AppException;
import com.example.common.interfaces.product.ProductInternalService;
import com.example.common.interfaces.user.UserInternalService;
import com.example.config.InventorySpecification;
import com.example.mapper.PurchaseOrderMapper;
import com.example.persistence.entity.ProductVariant;
import com.example.persistence.entity.PurchaseOrder;
import com.example.persistence.entity.PurchaseOrderItem;
import com.example.persistence.entity.User;
import com.example.persistence.enumTable.PurchaseOrderStatus;
import com.example.repository.PurchaseOrderItemRepository;
import com.example.repository.PurchaseOrderRepository;
import com.example.security.Util.UtilSecurityClass;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
public class InventoryService {

    private final PurchaseOrderMapper  purchaseOrderMapper;

    private final PurchaseOrderRepository purchaseOrderRepository;

    private final PurchaseOrderItemRepository  purchaseOrderItemRepository;

    private final ExportPurchaseOrderPdfFile exportPurchaseOrderPdfFile;

    private final UserInternalService userService;

    private final ProductInternalService productInternalService;

    private final UtilSecurityClass utilSecurityClass;

    // Tang ton kho cho tung item khi phieu nhap chuyen sang RECEIVED - khop theo productCode
    // (SKU) vi PurchaseOrderItem la snapshot tu do, khong co FK that su toi ProductVariant.
    // Item nao khong khop duoc SKU nao trong catalog thi bo qua (log warn), khong chan ca
    // phieu nhap vi co the la hang/SKU chua dang ky trong catalog.
    private void restockFromPurchaseOrder(PurchaseOrder purchaseOrder) {
        for (PurchaseOrderItem item : purchaseOrder.getItems()) {
            if (item.getProductCode() == null || item.getProductCode().isBlank()) {
                continue;
            }
            productInternalService.findVariantBySku(item.getProductCode())
                    .ifPresentOrElse(variant -> {
                        variant.setQuantity(variant.getQuantity() + item.getQuantityOrdered());
                        productInternalService.saveVariantData(variant);
                    }, () -> log.warn(
                            "restockFromPurchaseOrder: no ProductVariant matches SKU [{}] (purchaseOrderId={}) - skipped",
                            item.getProductCode(), purchaseOrder.getPurchaseOrderId()));
        }
    }

    private void reCalculatePurchaseOrder(PurchaseOrder purchaseOrder) {

        int totalQuantity = 0;

        BigDecimal totalPrice = BigDecimal.ZERO;

        for (PurchaseOrderItem item : purchaseOrder.getItems()) {
            totalQuantity += item.getQuantityOrdered();
            totalPrice = totalPrice.add(
                    item.getCostPrice().multiply(BigDecimal.valueOf(item.getQuantityOrdered()))
            );
        }

        purchaseOrder.setTotalQuantity(totalQuantity);

        purchaseOrder.setTotalPrice(totalPrice);
    }

    public Page<GetPurchaseOrderRes> getPurchaseOrder(String keyword,
                                                      String status,
                                                      String orderDateFrom,
                                                      String orderDateTo,
                                                      Pageable pageable){



        Specification<PurchaseOrder> spec = InventorySpecification.from(

                InventorySpecification.PurchaseOrderFilter.forSearchSortFilter(
                        keyword, status, orderDateFrom, orderDateTo)
        );

        return purchaseOrderRepository
                .findAll(spec, pageable)
                .map(inventory -> purchaseOrderMapper.toGetPurchaseOrder(inventory));

    }

    @Transactional
    public GetPurchaseOrderDetailRes getPurchaseOrderDetail(String purchaseOrderId) {

        PurchaseOrder purchaseOrder = purchaseOrderRepository
                .findWithItemsByPurchaseOrderId(purchaseOrderId)
                .orElseThrow(() -> new AppException(ErrorCode.PURCHASE_ORDER_NOT_FOUND));

        return purchaseOrderMapper.toGetPurchaseOrderDetail(purchaseOrder);
    }

    @Transactional
    public GetPurchaseOrderRes updatePurchaseOrderStatus(String purchaseOrderId, UpdatePurchaseOrderStatusReq req) {

        if (PurchaseOrderStatus.DRAFTED.equals(req.getStatus()))
            throw new AppException(ErrorCode.PURCHASE_STATUS_CHANGE);

        PurchaseOrder purchaseOrder = purchaseOrderRepository
                .findById(purchaseOrderId)
                .orElseThrow(() -> new AppException(ErrorCode.PURCHASE_ORDER_NOT_FOUND));

        // Chi tang ton kho + set receivedDate khi THUC SU chuyen sang RECEIVED lan dau - neu
        // da RECEIVED tu truoc roi (vd goi lai API nhieu lan) thi khong cong don ton kho nua.
        boolean justReceived = PurchaseOrderStatus.RECEIVED.equals(req.getStatus())
                && purchaseOrder.getStatus() != PurchaseOrderStatus.RECEIVED;

        purchaseOrder.setStatus(req.getStatus());

        if (justReceived) {
            purchaseOrder.setReceivedDate(LocalDateTime.now());
            restockFromPurchaseOrder(purchaseOrder);
        }

        return purchaseOrderMapper.toGetPurchaseOrder(purchaseOrderRepository.save(purchaseOrder));

    }

    @Transactional
    public CreatePurchaseOrderRes createPurchaseOrder(CreatePurchaseOrderReq req){

        String userId = utilSecurityClass.getCurrentUserId();

        User user = userService.getUserNameById(userId);

        log.debug("Creating purchase order: createdBy userId={}, userName={}", user.getId(), user.getUserName());

        PurchaseOrder purchaseOrder = PurchaseOrder.builder()
                .poCode(req.getPoCode())
                .supplierName(req.getSupplierName())
                .note(req.getNote())
                .createdBy(user.getUserName())
                .status(PurchaseOrderStatus.DRAFTED)
                .orderDate(LocalDateTime.now())
                .build();

        purchaseOrderRepository.save(purchaseOrder);

        return purchaseOrderMapper.toCreatePurchaseOrder(purchaseOrder);
    }

    public CreateItemInPurchaseOrderRes createItemInPurchaseOrder(String purchaseOrderId,
                                                                  List<CreateItemInPurchaseOrderReq> items) {

        PurchaseOrder purchaseOrder = purchaseOrderRepository
                .findById(purchaseOrderId)
                .orElseThrow(() -> new AppException(ErrorCode.PURCHASE_ORDER_NOT_FOUND));

        List<PurchaseOrderItem> purchaseItemsOrder = items.stream()
                .map( req -> PurchaseOrderItem.builder()
                        .purchaseOrder(purchaseOrder)
                        .productName(req.getProductName())
                        .productCode(req.getProductCode())
                        .productVolume(req.getProductVolume())
                        .colorName(req.getColorName())
                        .supplierName(req.getSupplierName())
                        .quantityOrdered(req.getQuantityOrdered())
                        .costPrice(req.getCostPrice())
                        .note(req.getNote())
                        .build())
                .toList();

        purchaseOrderItemRepository.saveAll(purchaseItemsOrder);

        purchaseOrder.getItems().addAll(purchaseItemsOrder);

        reCalculatePurchaseOrder(purchaseOrder);

        PurchaseOrder updatePurchaseOrder = purchaseOrderRepository.save(purchaseOrder);

        return purchaseOrderMapper.toCreateItemRes(updatePurchaseOrder);
    }

    @Transactional
    public byte[] exportPurchaseOrderPdfFile(String purchaseOrderId){

        GetPurchaseOrderDetailRes order = getPurchaseOrderDetail(purchaseOrderId);

        return exportPurchaseOrderPdfFile.export(order);
    }

    @Transactional
    public void deletePurchaseItemOrderById(String itemId){

        PurchaseOrderItem purchaseOrderItem = purchaseOrderItemRepository.findById(itemId)
                .orElseThrow(() -> new AppException(ErrorCode.PURCHASE_ORDER_NOT_FOUND));

        PurchaseOrder purchaseOrder = purchaseOrderItem.getPurchaseOrder();

        // PurchaseOrder.items la @OneToMany(orphanRemoval = true) - xoa khoi list nay se tu
        // sinh DELETE luc flush, khong can goi purchaseOrderItemRepository.deleteById() rieng
        // (goi ca 2 se thanh xoa 2 lan tren cung 1 dong).
        purchaseOrder.getItems().remove(purchaseOrderItem);

        // Xoa item xong phai tinh lai tong so luong/gia cua phieu nhap - neu khong, tong cu
        // (con tinh ca item vua xoa) se bi "treo" sai cho den lan sua item tiep theo.
        reCalculatePurchaseOrder(purchaseOrder);
        purchaseOrderRepository.save(purchaseOrder);
    }

    @Transactional
    public UpdatePurchaseOrderRes updatePurchaseOrder(String purchaseOrderId,
                                                      UpdatePurchaseOrderReq req ){

        PurchaseOrder purchaseOrder = purchaseOrderRepository
                .findById(purchaseOrderId).orElseThrow(() -> new AppException(ErrorCode.PURCHASE_ORDER_NOT_FOUND));

        PurchaseOrderStatus previousStatus = purchaseOrder.getStatus();

        purchaseOrderMapper.updatePurchaseOrderFromReq(req, purchaseOrder);

        // Chi tang ton kho + set receivedDate khi THUC SU chuyen sang RECEIVED lan dau - giong
        // guard trong updatePurchaseOrderStatus(), tranh cong don ton kho nhieu lan.
        if ("RECEIVED".equals(req.getStatus()) && previousStatus != PurchaseOrderStatus.RECEIVED) {
            purchaseOrder.setReceivedDate(LocalDateTime.now());
            restockFromPurchaseOrder(purchaseOrder);
        }

        purchaseOrder.setUpdateAt(LocalDateTime.now());

        PurchaseOrder saved = purchaseOrderRepository.save(purchaseOrder);

        return purchaseOrderMapper.toUpdateRes(saved);

    }

    public void deletePurchaseById(String purchaseOrderId){

        PurchaseOrder purchaseOrder = purchaseOrderRepository.findById(purchaseOrderId)
                .orElseThrow(() -> new AppException(ErrorCode.PURCHASE_ORDER_NOT_FOUND));

        purchaseOrderRepository.deleteById(purchaseOrderId);
    }

}
