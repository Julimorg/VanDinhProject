package com.example.service;
import com.example.common.dto.order.request.*;
import com.example.common.dto.order.response.*;
import com.example.common.enums.ErrorCode;
import com.example.common.enums.SuccessCode;
import com.example.common.exception.AppException;
import com.example.common.interfaces.cart.CartInternalService;
import com.example.common.interfaces.notification.NotificationInternalService;
import com.example.common.interfaces.payment.PaymentInternalService;
import com.example.common.interfaces.product.ProductInternalService;
import com.example.common.interfaces.user.UserInternalService;
import com.example.common.util.EmailProperties;
import com.example.common.util.GenerateRandomCode;
import com.example.config.OrderSpecification;
import com.example.mapper.OrderMapper;
import com.example.messaging.service.MailService;
import com.example.persistence.entity.*;
import com.example.persistence.enumTable.*;
import com.example.repository.OrderRepository;
import com.example.security.Util.UtilSecurityClass;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.mail.MailProperties;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper  orderMapper;

    private final OrderRepository orderRepository;

    private final UserInternalService userInternalService;

    private final CartInternalService cartInternalService;

    private final PaymentInternalService paymentInternalService;

    private final ProductInternalService productInternalService;

    private final MailService mailService;

    private final GenerateRandomCode generateRandomCode;

    private final EmailProperties mailProperties;

    private final NotificationInternalService notificationInterface;

    private final UtilSecurityClass utilSecurityClass;

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_STAFF', 'ROLE_USER')")
    public Page<GetUserOrderRes> getUserOrderHistory(String userId,
                                                   String status,
                                                   Pageable pageable) {
        utilSecurityClass.requireOwnerOrAdmin(userId);

        Specification<Order> spec = OrderSpecification
                .from(OrderSpecification
                        .OrderFilter
                        .forUser(userId, status));
        return orderRepository.findAll(spec, pageable)
                .map(orderMapper::toGetUserOrder);
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_STAFF')")
    public Page<GetAllOrdersRes> getAllOrders(String keyword,
                                              String status,
                                              Pageable pageable){
        Specification<Order> spec = OrderSpecification
                .from(OrderSpecification
                        .OrderFilter
                        .forAdmin(keyword, status));
        return orderRepository.findAll(spec, pageable)
                .map(order -> orderMapper.toGetAllOrdersRes(order));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_STAFF', 'ROLE_USER')")
    public GetUserOrdersDetailRes getUserOrderDetails(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        utilSecurityClass.requireOwnerOrAdmin(order.getUser().getId());

        return orderMapper.toGetUserOrdersDetailRes(order);
    }

    /*
    * SET DATA IN CART BACK TO DEFAULT
    * */
    private void clearCart(Cart cart) {
        if (cart == null) return;
        cart.getCartItems().clear();
        cart.setTotalQuantity(0);
        cart.setTotalPrice(BigDecimal.ZERO);
        cartInternalService.saveCartData(cart);
    }

    @Transactional
    @PreAuthorize("hasRole('ROLE_USER')")
    public CreateOrderFromCartRes createOrderFromCart(String userId, String cartId) {

        User user = userInternalService.getUserById(userId);

        Cart cart = cartInternalService.getCart(cartId);

        if (cart.getCartItems().isEmpty()) {
            throw new AppException(ErrorCode.CART_EMPTY);
        }

        if (cart.getTotalPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new AppException(ErrorCode.INVALID_CART_TOTAL);
        }

        for (CartItem cartItem : cart.getCartItems()) {
            if (cartItem.getQuantity() > cartItem.getVariant().getQuantity()) {
                throw new RuntimeException(ErrorCode.PRODUCT_OUT_OF_STOCK + cartItem.getVariant().getProduct().getProductName());
            }
        }

        Order order = Order.builder()
                .user(user)
                .orderCode(generateRandomCode.generateOrderCode())
                .shipAddress(user.getUserAddress())
                .orderStatus(OrderStatus.Pending)
                .createBy(user.getUserName())
                .orderAmount(cart.getTotalPrice())
                .total_quantity(cart.getTotalQuantity())
                .createAt(LocalDateTime.now())
                .build();

        List<OrderItem> orderItems = cart.getCartItems().stream()
                .map(cartItem -> {
                    ProductVariant v = cartItem.getVariant();
                    return OrderItem.builder()
                            .order(order)
                            .productId(v.getProduct().getProductId())
                            .variantId(v.getVariantId())
                            .productName(v.getProduct().getProductName())
                            .productCode(v.getSku())
                            .productImage(new ArrayList<>(v.getProduct().getProductImage()))
                            .productVolume(v.getPackSpec())
                            .productUnit(v.getUnit())
                            .productQuantity(v.getQuantity())
                            .productPrice(v.getPrice())
                            .discount(v.getDiscount())
                            .colorName(v.getVariantLabel())
                            .categoryName(v.getProduct().getCategory().getCategoryName())
                            .quantity(cartItem.getQuantity())
                            .price(v.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())))
                            .createAt(LocalDateTime.now())
                            .build();
                })
                .toList();

        Payment payment = Payment.builder()
                .paymentMethod(PaymentMethod.CASH)
                .amount(cart.getTotalPrice())
                .paymentStatus(PaymentMethodStatus.Pending)
                .order(order)
                .build();

        order.setOrderItems(orderItems);

        order.setPayment(payment);

        orderRepository.save(order);

        // Xoa gio sau khi da tao don - neu khong, bam "dat hang" nhieu lan tren cung 1 gio se
        // tao ra nhieu don trung nhau (gio van con nguyen cho lan goi tiep theo).
        clearCart(cart);

        return orderMapper.toCreateOrderFromCartRes(order);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_ADMIN', 'ROLE_STAFF')")
    public UpdateOrderByUserRes confirmOrderByUser(String userId,
                                                   String orderId,
                                                   UpdateOrderReq request,
                                                   HttpServletRequest httpRequest) throws UnsupportedEncodingException {

        utilSecurityClass.requireOwnerOrAdmin(userId);

        User user = userInternalService.getUserById(userId);

        Order userOrder = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        if (!userOrder.getUser().getId().equals(userId)) {
            throw new AppException(ErrorCode.ORDER_NOT_BELONG_TO_USER);
        }

        // Chan confirm lai 1 don da duoc admin duyet/huy hoac da duoc chinh user nay confirm
        // roi - neu khong, goi lai confirm-order nhieu lan van tra 200 va gui lai mail.
        if (userOrder.getOrderStatus() != OrderStatus.Pending) {
            throw new AppException(ErrorCode.ORDER_ALREADY_PROCESSED);
        }

        Payment payment = userOrder.getPayment();
        String paymentUrl = null;

        if (request.getPaymentMethod() == PaymentMethod.CASH) {

            userOrder.setShipAddress(request.getShipAddress());
            userOrder.setUpdateBy(user.getUserName());
            userOrder.setUpdateAt(LocalDateTime.now());
            orderRepository.save(userOrder);

            // COD: chi xac nhan don, CHUA nhan duoc tien - de Pending, staff/admin danh dau
            // Paid sau khi thuc su thu tien luc giao hang. Khong danh Paid ngay o day.
            paymentInternalService
                    .updatePaymentStatus(
                            orderId,
                            PaymentMethodStatus.Pending
                    );

            notificationInterface.notifyAdminsOrderConfirmed(userId);

        } else if (request.getPaymentMethod() == PaymentMethod.BANK_TRANSFER) {

            userOrder.setShipAddress(request.getShipAddress());
            userOrder.setUpdateBy(user.getUserName());
            userOrder.setUpdateAt(LocalDateTime.now());
            orderRepository.save(userOrder);

            // Chuyen khoan thu cong qua QR - chua co gi xac nhan da nhan duoc tien nen
            // de Pending, staff/admin se tu xac nhan Paid sau khi kiem tra tai khoan ngan hang.
            paymentInternalService
                    .updatePaymentMethod(
                            orderId,
                            PaymentMethod.BANK_TRANSFER,
                            PaymentMethodStatus.Pending
                    );

            notificationInterface.notifyAdminsOrderConfirmed(userId);
        } else {
            // VN_PAY/PAY_PAL chua duoc ho tro (xem comment o duoi) - tra loi khong thay vi
            // roi qua cac if o tren ma khong lam gi nhung van tra 200 va gui mail.
            throw new AppException(ErrorCode.UNSUPPORTED_PAYMENT_METHOD);
        }

        // Cong thanh toan online (VNPay) dang KHONG duoc su dung cho USER - chi comment lai,
        // khong xoa, de bat lai sau nay neu can. Hien tai chi ho tro CASH (ship code) va
        // BANK_TRANSFER (QR chuyen khoan) o tren.
        // if (request.getPaymentMethod() == PaymentMethod.VN_PAY) {
        //     payment.setPaymentMethod(PaymentMethod.VN_PAY);
        //     userOrder.setShipAddress(request.getShipAddress());
        //     userOrder.setUpdateBy(user.getUserName());
        //     userOrder.setUpdateAt(LocalDateTime.now());
        //
        //     // TODO
        //     //      --> Config VnPay
        //     //            paymentUrl = vnPayService.createOrder(httpRequest, orderId);
        //     log.info("VNPay payment URL created for order [{}]", orderId);
        //
        //     orderRepository.save(userOrder);
        //
        //     paymentInternalService
        //             .updatePaymentMethod(
        //                     orderId,
        //                     PaymentMethod.VN_PAY,
        //                     PaymentMethodStatus.Pending
        //             );
        // }

        UpdateOrderByUserRes response = orderMapper.toGetOrderResponse(userOrder);
        response.setPaymentUrl(paymentUrl);

        mailService.sendConfirmOrderByUser(
                mailProperties.getAdminEmail(),
                response,
                mailProperties.getStoreName(),
                mailProperties.getOrderManagementUrl(),
                mailProperties.getAdminName(),
                mailProperties.getProcessingDeadline()
        );

        return response;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_STAFF')")
    public String approveOrder(String adminId,
                               String orderId,
                               ApproveOrderReq request) throws MessagingException {

        User admin = userInternalService.getUserById(adminId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        // Chan double-approve / double-cancel: chi xu ly duoc khi don van con Pending.
        // Neu khong co check nay, goi approve-order 2 lan se tru kho 2 lan cho cung 1 don.
        if (order.getOrderStatus() != OrderStatus.Pending) {
            throw new AppException(ErrorCode.ORDER_ALREADY_PROCESSED);
        }

        User customer = order.getUser();

        // KHONG map DTO o day: phai map SAU khi doi orderStatus ben trong handleApproveOrder/
        // handleCancelOrder, neu khong mail se mang trang thai cu (Pending) do DTO la snapshot
        // tai thoi diem map, khong phai live-view cua entity.
        return switch (request.getOrderStatus()) {
            case Approved -> handleApproveOrder(order, admin, customer);
            case Canceled -> handleCancelOrder(order, admin, customer);
            default -> throw new AppException(ErrorCode.UNSUPPORTED_ORDER_STATUS);
        };
    }

    private String handleApproveOrder(Order order,
                                      User admin,
                                      User customer)
            throws MessagingException {
        order.setOrderStatus(OrderStatus.Approved);
        order.setApprovedBy(admin.getUserName());
        order.setCompleteAt(LocalDateTime.now());
        orderRepository.save(order);

        for (OrderItem item : order.getOrderItems()) {

            if (item.getVariantId() == null) {
                // Don hang cu truoc khi co ProductVariant - khong the tru kho chinh xac, bo qua.
                continue;
            }

            ProductVariant variant = productInternalService
                    .getVariantById(item.getVariantId());

            int newQty = variant.getQuantity() - item.getQuantity();

            if (newQty < 0) {
                throw new AppException(ErrorCode.INSUFFICIENT_STOCK);
            }
            variant.setQuantity(newQty);

            productInternalService.saveVariantData(variant);
        }

        // KHONG clear gio hang hien tai cua khach o day - gio da duoc clear luc tao don
        // (createOrderFromCart); gio hien tai co the dang chua item cho lan mua khac, khong
        // lien quan gi den don dang duoc duyet nay.

        notificationInterface.createAndSendNotification(
                "Order Approved!",
                "Your order has been approved!",
                "Order!",
                admin.getUserName(),
                customer.getId(),
                UserNotifactionStatus.DELIVERED
        );

        // Map DTO SAU khi orderStatus da doi thanh Approved, de mail gui dung trang thai moi.
        UpdateOrderByUserRes orderResponse = orderMapper.toGetOrderResponse(order);
        mailService.sendOrderApprovedEmail(orderResponse);

        return SuccessCode.APPROVE_ORDER.getMessage();
    }

    private String handleCancelOrder(Order order,
                                     User admin,
                                     User customer)
            throws MessagingException {
        order.setOrderStatus(OrderStatus.Canceled);
        order.setCanceledBy(admin.getUserName());
        order.setUpdateAt(LocalDateTime.now());
        order.setDeletedAt(LocalDateTime.now());
        order.setCompleteAt(LocalDateTime.now());
        orderRepository.save(order);

        // Dong bo Payment voi don da huy - khong de payment dung o Pending/Paid trong khi don
        // da Canceled (vd CASH da duoc confirm o trang Pending se "treo" mai neu khong sync).
        Payment payment = order.getPayment();
        if (payment != null && payment.getPaymentStatus() != PaymentMethodStatus.Paid) {
            payment.setPaymentStatus(PaymentMethodStatus.Canceled);
            paymentInternalService.savePaymentData(payment);
        }

        // KHONG clear gio hang hien tai cua khach o day - ly do giong handleApproveOrder.

        notificationInterface.createAndSendNotification(
                "Order Canceled!",
                "Your order has been canceled!",
                "Order!",
                admin.getUserName(),
                customer.getId(),
                UserNotifactionStatus.DELIVERED
        );

        // Map DTO SAU khi orderStatus da doi thanh Canceled, de mail gui dung trang thai moi.
        UpdateOrderByUserRes orderResponse = orderMapper.toGetOrderResponse(order);
        mailService.sendOrderCanceledEmail(orderResponse);

        return SuccessCode.CANCELED_ORDER.getMessage();
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_STAFF')")
    public UpdateOrderByAdminResponse updateOrderByAdmin(String orderId,
                                                          UpdateOrderByAdminRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        orderMapper.updateOrder(order, request);

        if (request.getPaymentMethod() != null) {

            order.getPayment().setPaymentMethod(request.getPaymentMethod());

            paymentInternalService.savePaymentData(order.getPayment());

        }

        if (request.getId() != null) {
            User user = userInternalService
                    .getUserById(request.getId());

            order.setUser(user);
        }

        orderRepository.save(order);
        return orderMapper.toUpdateOrderByAdminResponse(order);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_STAFF')")
    public CreateOrderResponse createOrderByAdmin(String adminUserId,
                                                  CreateOrderRequest request) throws MessagingException {

        User adminUser = userInternalService.getUserById(adminUserId);

        User customer = (request.getId() != null)
                ? userInternalService.getUserById(request.getId())
                : adminUser;

        Order order = orderMapper.toOrder(request);
        order.setCreateAt(LocalDateTime.now());
        order.setOrderStatus(OrderStatus.Pending);
        order.setOrderCode(generateRandomCode.generateOrderCode());
        order.setCreateBy(adminUser.getUserName());
        order.setUser(customer);

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalQuantity = 0;

        for (GetProductQuantityRequest itemReq : request.getOrderItems()) {

            ProductVariant variant = productInternalService.getVariantById(itemReq.getVariantId());

            if (itemReq.getQuantity() > variant.getQuantity()) {
                throw new RuntimeException(ErrorCode.INSUFFICIENT_STOCK.getMessage()
                        + variant.getProduct().getProductName());
            }

            BigDecimal itemPrice = variant.getPrice()
                    .multiply(BigDecimal.valueOf(itemReq.getQuantity()));

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .productId(variant.getProduct().getProductId())
                    .variantId(variant.getVariantId())
                    .productName(variant.getProduct().getProductName())
                    .productCode(variant.getSku())
                    .productImage(new ArrayList<>(variant.getProduct().getProductImage()))
                    .productVolume(variant.getPackSpec())
                    .productUnit(variant.getUnit())
                    .productPrice(variant.getPrice())
                    .discount(variant.getDiscount())
                    .colorName(variant.getVariantLabel())
                    .categoryName(variant.getProduct().getCategory().getCategoryName())
                    .quantity(itemReq.getQuantity())
                    .price(itemPrice)
                    .createAt(LocalDateTime.now())
                    .build();

            orderItems.add(orderItem);
            totalAmount = totalAmount.add(itemPrice);
            totalQuantity += itemReq.getQuantity();


        }

        order.setOrderItems(orderItems);
        order.setTotal_quantity(totalQuantity);
        order.setOrderAmount(totalAmount);

        Payment payment = new Payment();
        payment.setPaymentMethod(request.getPaymentMethod());
        // Truoc day bo trong 2 field nay - Payment.paymentStatus = null, amount = 0 du don co
        // tong tien that su (totalAmount da tinh o tren).
        payment.setPaymentStatus(PaymentMethodStatus.Pending);
        payment.setAmount(totalAmount);
        payment.setOrder(order);
        order.setPayment(payment);
        order.setShipAddress(request.getShipAddress());

        Order savedOrder = orderRepository.save(order);

        CreateOrderResponse response = orderMapper.toCreateOrderResponse(savedOrder);
        response.setFirstName(customer.getFirstName());

        return response;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_STAFF')")
    public void deleteOrder(String id) {
        if (!orderRepository.existsById(id)) {
            throw new AppException(ErrorCode.ORDER_NOT_FOUND);
        }
        orderRepository.deleteById(id);
    }

}
