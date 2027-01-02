package com.example.messaging.interceptor;

import com.example.common.interfaces.user.UserPresenceInternalService;
import com.example.security.contract.JwtServiceInterface;
import com.example.security.contract.TokenIntrospector;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.security.Principal;
import java.text.ParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtServiceInterface tokenValidator;

    // Interface o :shared:security, implement o :feature:auth - check token chua bi
    // logout/revoke (blacklist), khac voi tokenValidator.isValid() chi check het han (A11).
    private final TokenIntrospector tokenIntrospector;

    private final UserPresenceInternalService  userPresenceInternalService;

    // 2 @MessageMapping test/demo khong duoc FE nao goi toi (sendMessage, users/refresh) nhung
    // truoc day bat ky client da CONNECT nao cung SEND duoc, broadcast toi toan bo nguoi dang
    // ket noi - gio gioi han chi ADMIN/STAFF (A11: "chua phan quyen SEND/SUBSCRIBE").
    private static final Set<String> ADMIN_ONLY_DESTINATIONS = Set.of(
            "/app/sendMessage", "/app/users/refresh");

    /*
     * Map sessionId → userId để resolve userId khi DISCONNECT.
     * accessor.getUser() không đáng tin cậy ở DISCONNECT frame.
     * ConcurrentHashMap vì WebSocket xử lý multi-thread.
     */
    private final ConcurrentHashMap<String, String> sessionUserMap = new ConcurrentHashMap<>();


    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor == null) return message;
        StompCommand command = accessor.getCommand();
        if (command == null) return message;

        return switch (accessor.getCommand()) {
            case CONNECT -> {
                try {
                    yield handleConnect(message, accessor);
                } catch (ParseException | JOSEException e) {
                    throw new MessagingException("Failed to parse/verify token", e);
                }
            }
            case DISCONNECT -> handleDisconnect(message, accessor);
            case SEND -> handleSend(message, accessor);
            default -> message;
        };
    }

    private Message<?> handleSend(Message<?> message, StompHeaderAccessor accessor) {
        String destination = accessor.getDestination();
        if (destination == null || !ADMIN_ONLY_DESTINATIONS.contains(destination)) {
            return message;
        }

        Principal user = accessor.getUser();
        boolean isAdminOrStaff = user instanceof UsernamePasswordAuthenticationToken auth
                && auth.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .anyMatch(a -> a.equals("ROLE_ADMIN") || a.equals("ROLE_STAFF"));

        if (!isAdminOrStaff) {
            log.warn("WebSocket SEND rejected - destination [{}] requires ROLE_ADMIN/ROLE_STAFF", destination);
            throw new MessagingException("You do not have permission to send to this destination");
        }
        return message;
    }


    private Message<?> handleConnect(Message<?> message, StompHeaderAccessor accessor) throws ParseException, JOSEException {
        String authHeader = accessor.getFirstNativeHeader("Authorization");

        // 1. Check header tồn tại
        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
            log.warn("WebSocket CONNECT rejected – missing or malformed Authorization header");
            throw new MessagingException("Missing or malformed Authorization header");
        }


        String token = authHeader.substring(7);

        // 2. Validate token (expired / invalid signature)
        if (!tokenValidator.isValid(token)) {
            log.warn("WebSocket CONNECT rejected – token invalid or expired");
            throw new MessagingException("Token invalid or expired");
        }

        // 2b. A11: tokenValidator.isValid() chi check het han, KHONG check blacklist - 1 token
        // da logout (con han) truoc day van CONNECT duoc. Check them qua TokenIntrospector.
        if (!tokenIntrospector.isValid(token)) {
            log.warn("WebSocket CONNECT rejected – token has been revoked/blacklisted");
            throw new MessagingException("Token has been revoked");
        }

        // 3. Extract userId

        SignedJWT signedJWT = tokenValidator.verifyAndParse(token);

        String userId = tokenValidator.extractUserId(signedJWT);

        if (!StringUtils.hasText(userId)) {
            log.warn("WebSocket CONNECT rejected – cannot extract userId from token");
            throw new MessagingException("Cannot extract userId from token");
        }

        log.info("WebSocket CONNECT – principal name set = [{}]", userId);

        String sessionId = accessor.getSessionId();

        // 4. Lưu mapping để dùng khi DISCONNECT
        sessionUserMap.put(sessionId, userId);

        // 5. Set principal để Spring Security nhận diện trong các handler sau - kem theo
        // authorities tu claim "scope" cua JWT (cung claim JwtService dung khi build token) de
        // handleSend() phan quyen duoc theo role (A11).
        List<GrantedAuthority> authorities = extractAuthorities(signedJWT);
        accessor.setUser(new UsernamePasswordAuthenticationToken(userId, null, authorities));

        // 6. Delegate hoàn toàn việc track online status cho UserPresencePort
        userPresenceInternalService.markOnline(userId, sessionId);

        log.info("WebSocket CONNECT – user [{}] ONLINE | sessionId = {}", userId, sessionId);

        return message;
    }

    private Message<?> handleDisconnect(Message<?> message, StompHeaderAccessor accessor) {
        String sessionId = accessor.getSessionId();

        // Lấy userId từ map — không dùng accessor.getUser() vì không đáng tin cậy ở DISCONNECT
        String userId = sessionUserMap.remove(sessionId);

        if (!StringUtils.hasText(userId)) {
            log.warn("WebSocket DISCONNECT – cannot resolve userId for sessionId [{}]", sessionId);
            return message;
        }

        // Delegate việc clear online status
        userPresenceInternalService.markOffline(userId, sessionId);

        log.info("WebSocket DISCONNECT – user [{}] OFFLINE | sessionId = {}", userId, sessionId);

        return message;
    }

    // Claim "scope" la chuoi cach nhau boi dau cach, vd "ROLE_ADMIN ROLE_STAFF" (xem
    // JwtService.buildScope) - parse lai y het, khong doi quy uoc da co.
    private List<GrantedAuthority> extractAuthorities(SignedJWT signedJWT) {
        try {
            String scope = (String) signedJWT.getJWTClaimsSet().getClaim("scope");
            if (!StringUtils.hasText(scope)) {
                return List.of();
            }
            return Arrays.stream(scope.split(" "))
                    .filter(StringUtils::hasText)
                    .<GrantedAuthority>map(SimpleGrantedAuthority::new)
                    .toList();
        } catch (ParseException e) {
            return List.of();
        }
    }

}
