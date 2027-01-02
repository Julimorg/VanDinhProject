package com.example.auth.service;
import com.example.auth.mapper.AuthMapper;
import com.example.auth.repository.AuthRepository;
import com.example.auth.repository.InvalidatedTokenRepository;
import com.example.common.dto.auth.request.IntrospectRequest;
import com.example.common.dto.auth.request.LogOutReq;
import com.example.common.dto.auth.request.LoginReq;
import com.example.common.dto.auth.request.SignUpReq;
import com.example.common.dto.auth.response.IntrospectResponse;
import com.example.common.dto.auth.response.LoginRes;
import com.example.common.dto.auth.response.RefreshRes;
import com.example.common.dto.auth.response.SignUpUserRes;
import com.example.common.enums.ErrorCode;
import com.example.common.exception.AppException;
import com.example.persistence.entity.InvalidatedToken;
import com.example.persistence.entity.Role;
import com.example.persistence.entity.User;
import com.example.persistence.enumTable.Status;
import com.example.persistence.enumTable.TokenType;
import com.example.user.repository.RoleRepository;
import com.example.user.repository.UserRepository;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final InvalidatedTokenRepository invalidatedTokenRepository;

    private final AuthRepository authRepository;

    private final AuthMapper authMapper;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    private static final int MAX_FAILED_LOGIN_ATTEMPTS = 5;
    private static final long LOCKOUT_MINUTES = 15;

    private boolean isBlacklisted(SignedJWT signedJWT) {
        return invalidatedTokenRepository.existsById(jwtService.extractJwtId(signedJWT));
    }


    private void blacklistToken(SignedJWT signedJWT) {
        InvalidatedToken invalidated = InvalidatedToken.builder()
                .id(jwtService.extractJwtId(signedJWT))
                .expiryDate(jwtService.extractExpiration(signedJWT))
                .build();
        invalidatedTokenRepository.save(invalidated);
    }

    /**
     *   - verifyAndParse thành công → token valid → trả về true
     *   - verifyAndParse throw exception → token invalid → trả về false
     */
    public IntrospectResponse introspect(IntrospectRequest request) {
        try {
            SignedJWT signedJWT = jwtService.verifyAndParse(request.getToken());
            boolean notBlacklisted = !isBlacklisted(signedJWT);
            return IntrospectResponse.builder().valid(notBlacklisted).build();
        } catch (Exception e) {
            return IntrospectResponse.builder().valid(false).build();
        }
    }

    public LoginRes login(LoginReq req) {

        User user = userRepository.findByUserName(req.getUsername())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        if ( user.getStatus() == Status.INACTIVE) {
            throw new AppException(ErrorCode.BANNED);
        }

        //? A6: khoa tam thoi sau qua nhieu lan dang nhap sai - chan brute-force mat khau vi
        //? dang nhap truoc day khong gioi han so lan thu.
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now())) {
            throw new AppException(ErrorCode.ACCOUNT_LOCKED);
        }

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            int attempts = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(attempts);
            if (attempts >= MAX_FAILED_LOGIN_ATTEMPTS) {
                user.setLockedUntil(LocalDateTime.now().plusMinutes(LOCKOUT_MINUTES));
                user.setFailedLoginAttempts(0);
            }
            userRepository.save(user);
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        if (user.getFailedLoginAttempts() != 0 || user.getLockedUntil() != null) {
            user.setFailedLoginAttempts(0);
            user.setLockedUntil(null);
            userRepository.save(user);
        }

        LoginRes loginRes=  authMapper.toLoginRes(user);

        loginRes.setAccessToken(jwtService.generateAccessToken(user));
        loginRes.setRefreshToken(jwtService.generateRefreshToken(user));
        loginRes.setAuthenticated(true);

        return loginRes;

    }

    public SignUpUserRes signUp(SignUpReq req) {
        if (userRepository.existsByUserName(req.getUserName())) {
            throw new AppException(ErrorCode.USER_EXISTED);
        }
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new AppException(ErrorCode.EMAIl_EXISTED);
        }

        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));

        User user = User.builder()
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .userName(req.getUserName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .phone(req.getPhone())
                .userDob(req.getUserDob())
                .userAddress(req.getUserAddress())
                .status(Status.ACTIVE)
                .roles(Set.of(userRole))
                .build();

        return authMapper.toSignUpUserRes(userRepository.save(user));
    }

    public void logOut(LogOutReq request) {
        try {
            SignedJWT signedJWT = jwtService.verifyAndParse(request.getToken());
            blacklistToken(signedJWT);
        } catch (Exception e) {
            log.info("Logout: token đã hết hạn hoặc không hợp lệ, bỏ qua.");
        }
    }

    public RefreshRes refreshToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        try {
            SignedJWT signedJWT = jwtService.verifyAndParse(authHeader.substring(7));

            if (isBlacklisted(signedJWT)) {
                throw new AppException(ErrorCode.UNAUTHENTICATED);
            }

            // Chi cho phep dung REFRESH_TOKEN de goi refresh-token, khong cho dung ACCESS_TOKEN
            // (neu khong ai co access token cung goi duoc refresh-token nhu the co refresh token).
            String tokenType = (String) signedJWT.getJWTClaimsSet().getClaim("token_type");
            if (!TokenType.REFRESH_TOKEN.name().equals(tokenType)) {
                throw new AppException(ErrorCode.INVALID_TOKEN);
            }

            String userId = signedJWT.getJWTClaimsSet().getAudience().getFirst();

            String userrId = jwtService.extractUserId(signedJWT);

            log.warn("USER ID GET CLAIMED IN JWT: {}", userrId);

            User user = userRepository.findById(userrId)
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

            var token = jwtService.generateAccessToken(user);

            return RefreshRes.builder()
                    .accessToken(token)
                    .authenticated(true)
                    .build();

        } catch (ParseException | JOSEException e) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
    }



}
