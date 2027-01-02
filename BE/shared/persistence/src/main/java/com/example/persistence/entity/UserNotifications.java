package com.example.persistence.entity;
import com.example.persistence.enumTable.UserNotifactionSendChannel;
import com.example.persistence.enumTable.UserNotifactionStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "UserNotifications", indexes = {
        @Index(name = "idx_usernotif_user",   columnList = "userId"),
        @Index(name = "idx_usernotif_isread", columnList = "userId, isRead")
})
public class UserNotifications {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String userNotificationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "notificationId")
    private Notifications notifications;

    private String userId;

    private Boolean isRead;

    private LocalDateTime readAt;

    private LocalDateTime deliveredAt;

    // Truoc day khong co gia tri nao gan createAt luc tao (NotificationService khong set), nen
    // luon null - "5 thong bao moi nhat" sort theo field nay bi sai thu tu. @CreationTimestamp
    // de Hibernate tu set luc insert, khong phu thuoc code goi builder co nho set hay khong.
    @CreationTimestamp
    private LocalDateTime createAt;

    private LocalDateTime clickedAt;

    @Enumerated(EnumType.STRING)
    private UserNotifactionStatus status;

    @Enumerated(EnumType.STRING)
    private UserNotifactionSendChannel sendChannel ;

}
