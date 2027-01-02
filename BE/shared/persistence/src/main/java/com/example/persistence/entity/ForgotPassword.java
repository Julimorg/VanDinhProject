package com.example.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ForgotPassword")
public class ForgotPassword {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private int otp;

    @Column(nullable = false)
    private LocalDateTime expirationTime;

    // De nullable (khong set nullable=false): neu set NOT NULL, Hibernate ALTER TABLE them cot nay
    // vao bang da co du lieu san (ddl-auto=update tren DB that) se bi Postgres tu choi vi khong co
    // gia tri backfill cho cac dong cu ("contains null values"). Cac dong cu se co verified=null,
    // ForgotPassService coi null la "chua verify" (an toan, dung default).
    @Builder.Default
    private Boolean verified = false;

    // Sinh ngau nhien (SecureRandom) khi verify-otp thanh cong, tra ve cho client va bat buoc
    // phai gui lai dung gia tri nay khi goi change-password. Neu khong co buoc nay, chi can biet
    // email nan nhan la doi duoc mat khau trong luc OTP con "verified" con hieu luc (A5).
    private String resetToken;

    // Dem so lan nhap sai OTP; qua nguong thi huy ban ghi, bat gui OTP moi - chan brute-force
    // do OTP 6 so (~900000 gia tri) khong gioi han so lan thu (A6).
    @Builder.Default
    private int attemptCount = 0;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;
}
