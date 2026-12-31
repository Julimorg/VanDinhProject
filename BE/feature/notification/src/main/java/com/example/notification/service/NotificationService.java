package com.example.notification.service;
import com.example.common.dto.notification.request.SendNotiToAdminReq;
import com.example.common.dto.notification.request.SendNotiToOneUserOrManyUserReq;
import com.example.common.dto.notification.response.*;
import com.example.common.enums.ErrorCode;
import com.example.common.exception.AppException;
import com.example.common.interfaces.notification.NotificationInternalService;
import com.example.common.interfaces.user.UserInternalService;
import com.example.common.interfaces.user.UserPresenceInternalService;
import com.example.notification.mapper.NotificationMapper;
import com.example.notification.mapper.UserNotificationMapper;
import com.example.notification.repository.NotificationsRepository;
import com.example.notification.repository.UserDeviceRepository;
import com.example.notification.repository.UserNotificationsRepository;
import com.example.notification.util.NotificationHelper;
import com.example.security.Util.UtilSecurityClass;
import com.example.persistence.entity.Notifications;
import com.example.persistence.entity.User;
import com.example.persistence.entity.UserNotifications;
import com.example.persistence.enumTable.Status;
import com.example.persistence.enumTable.UserNotifactionSendChannel;
import com.example.persistence.enumTable.UserNotifactionStatus;
import com.example.persistence.enumTable.UserRole;
import com.example.security.Util.UtilSecurityClass;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService implements NotificationInternalService {

    private final NotificationsRepository notiRepo;

    private final UserDeviceRepository deviceRepo;

    private final UserNotificationsRepository userNotiRepo;

    private final NotificationMapper notificationMapper;

    private final UserNotificationMapper userNotificationMapper;

    private final UserInternalService userInternalService;

    private final UserPresenceInternalService  userPresenceInternalService;

    private final SimpMessagingTemplate messagingTemplate;

    private final NotificationHelper notificationHelper;

    private final UtilSecurityClass utilSecurityClass;




    private UserNotifications buildAndSend(Notifications noti, String targetUserId,
                                           UserNotifactionStatus defaultStatus) {
        UserNotifications un = UserNotifications.builder()
                .notifications(noti)
                .userId(targetUserId)
                .isRead(false)
                .status(defaultStatus)
                .sendChannel(UserNotifactionSendChannel.WEB)
                .build();

        if (userPresenceInternalService.isOnline(targetUserId)) {
            un.setStatus(UserNotifactionStatus.DELIVERED);
            un.setDeliveredAt(LocalDateTime.now());
            notificationHelper.sendToNotificationUser(targetUserId, notificationHelper.buildPayload(noti));
            log.info("Realtime noti -> user [{}]", targetUserId);
        } else {
            log.info("User [{}] OFFLINE – saved to DB", targetUserId);
        }
        return un;
    }

    private UserNotifications buildUserNotification(Notifications noti, String targetUserId,
                                                    UserNotifactionStatus defaultStatus) {
        return UserNotifications.builder()
                .notifications(noti)
                .userId(targetUserId)
                .isRead(false)
                .status(defaultStatus)
                .sendChannel(UserNotifactionSendChannel.WEB)
                .build();
    }

    @Override
    public void notifyAdminsOrderConfirmed(String userId) {

        User customer = userInternalService.getUserById(userId);

        Notifications notifications= notificationHelper.saveNotification(
                "Order Confirmation!",
                customer.getUserName() + " has successfully confirmed their order!",
                "Order!",
                userId);

        List<String> adminIds = userInternalService
                .findAllByRoles_NameIn(List.of(UserRole.ADMIN.toString(), UserRole.STAFF.toString()))
                .stream().map(User::getId).toList();

        List<UserNotifications> saved = adminIds.stream()
                .map(id -> buildUserNotification(notifications, id, UserNotifactionStatus.DELIVERED))
                .toList();

        userNotiRepo.saveAll(saved);

        adminIds.forEach(adminId -> {
            int count = userNotiRepo.countByUserIdAndIsReadFalse(adminId);
            notificationHelper.sendUnreadCount(adminId, count);
        });

    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public Page<GetUserIsOnline> getUserOnline(Pageable pageable) {
        return userInternalService.getAllUsers(pageable)
                .map(user -> userNotificationMapper.toGetUserIsOnline(
                        user,
                        userPresenceInternalService.isOnline(user.getId())
                ));
    }

    @PreAuthorize("hasAnyRole('ROLE_USER','ROLE_ADMIN','ROLE_STAFF')")
    public List<GetSystemTopFiveNotifications> getSystemTopFiveNotifications(String userId) {
        utilSecurityClass.requireOwnerOrAdmin(userId);
        userInternalService.validateUserExists(userId);

        return userNotiRepo.findTop5ByUserIdAndIsReadFalseOrderByCreateAtDesc(userId)
                .stream()
                .map(notificationMapper::toGetSystemTopFiveNotifications)
                .toList();
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF','ROLE_USER')")
    public int getUnreadCount(String userId) {
        utilSecurityClass.requireOwnerOrAdmin(userId);
        userInternalService.validateUserExists(userId);
        return userNotiRepo.countByUserIdAndIsReadFalse(userId);
    }

    public Page<GetSystemAllNotificationsRes> getAllNotifications(String userId,
                                                                  String isRead,
                                                                  Pageable pageable) {
        utilSecurityClass.requireOwnerOrAdmin(userId);
        userInternalService.validateUserExists(userId);

        if (!StringUtils.hasText(isRead)) {
            return userNotiRepo.findAllByUserId(userId, pageable)
                    .map(notificationMapper::toGetSystemAllNotificationsRes);
        }

        return userNotiRepo.findAllByUserIdAndIsRead(userId, Boolean.valueOf(isRead), pageable)
                .map(notificationMapper::toGetSystemAllNotificationsRes);
    }

    @PreAuthorize("hasAnyRole('ROLE_USER','ROLE_ADMIN','ROLE_STAFF')")
    public MarkNotificationAsReadRes markAsRead(String userNotificationId) {
        UserNotifications un = notificationHelper.findUserNotiOrThrow(userNotificationId);

        utilSecurityClass.requireOwnerOrAdmin(un.getUserId());

        // Idempotent — chỉ update nếu chưa read
        if (!un.getIsRead()) {
            un.setIsRead(true);
            un.setReadAt(LocalDateTime.now());
            userNotiRepo.save(un);
        }

        return userNotificationMapper.toMarkNotificationAsReadRes(un);
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public SendNotiToOneUserOrManyUserRes sendToUsers(SendNotiToOneUserOrManyUserReq req) {

        if (req.getUserId() == null || req.getUserId().isEmpty()) {
            throw new AppException(ErrorCode.USER_ID_REQUIRED);
        }

        Notifications noti = notificationHelper.saveNotification(
                req.getTitle(),
                req.getMessage(),
                req.getType(), UserRole.ADMIN.toString());

        List<UserNotifications> saved = req.getUserId().stream()
                .map(userId -> buildAndSend(noti, userId, UserNotifactionStatus.PENDING))
                .toList();

        userNotiRepo.saveAll(saved);

        return notificationMapper.toSendNotiResponse(noti, saved);
    }

    @PreAuthorize("hasRole('ROLE_USER')")
    public SendNotiToAdminRes sendToAdmins(SendNotiToAdminReq req) {
        if (!StringUtils.hasText(req.getTitle()) || !StringUtils.hasText(req.getMessage())) {
            throw new AppException(ErrorCode.NOTIFICATION_CONTENT_REQUIRED);
        }

        List<String> adminIds = userInternalService
                .findAllByRoles_NameIn(List.of(
                        UserRole.ADMIN.toString(),
                        UserRole.STAFF.toString()
                ))
                .stream()
                .map(User::getId)
                .toList();

        // Người gửi là USER: chỉ được gửi tới ADMIN/STAFF
        List<String> targetIds = (req.getUserId() == null || req.getUserId().isEmpty())
                ? adminIds
                : req.getUserId().stream().distinct().toList();

        if (!adminIds.containsAll(targetIds)) {
            throw new AppException(ErrorCode.RESOURCE_ACCESS_DENIED);
        }

        // createBy lấy từ token, không tin giá trị client gửi lên
        Notifications noti = notificationHelper.saveNotification(
                req.getTitle(),
                req.getMessage(),
                req.getType(),
                utilSecurityClass.getCurrentUserId()
        );

        List<UserNotifications> saved = targetIds.stream()
                .map(adminId -> buildAndSend(noti, adminId, UserNotifactionStatus.PENDING))
                .toList();

        userNotiRepo.saveAll(saved);

        return notificationMapper.toSendNotiToAdminRes(noti, saved);
    }

    @Override
    public UserNotifications createAndSendNotification(String title, String message, String type, String createdBy, String targetUserId, UserNotifactionStatus defaultStatus) {
        Notifications noti = notificationHelper.saveNotification(title, message, type, createdBy);

        UserNotifications un = UserNotifications.builder()
                .notifications(noti)
                .userId(targetUserId)
                .isRead(false)
                .status(defaultStatus)
                .sendChannel(UserNotifactionSendChannel.WEB)
                .build();

        userNotiRepo.save(un);

        notificationHelper.sendToNotificationUser(targetUserId, notificationHelper.buildPayload(noti));

        int unreadCount = userNotiRepo.countByUserIdAndIsReadFalse(targetUserId);

        notificationHelper.sendUnreadCount(targetUserId, unreadCount);

        log.info("Notification + unread count sent -> user [{}]", targetUserId);

        return un;
    }

}
