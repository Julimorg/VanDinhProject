package com.example.messaging.interceptor;

import com.example.persistence.enumTable.TokenType;
import com.example.common.interfaces.user.UserPresenceInternalService;
import com.example.security.contract.JwtServiceInterface;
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
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.text.ParseException;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtServiceInterface tokenValidator;

    private final UserPresenceInternalService  userPresenceInternalService;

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
            default -> message;
        };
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

        // 3. Extract userId

        SignedJWT signedJWT = tokenValidator.verifyAndParse(token);

        Object tokenType = signedJWT.getJWTClaimsSet().getClaim("token_type");
        if (!TokenType.ACCESS_TOKEN.name().equals(tokenType)) {
            log.warn("WebSocket CONNECT rejected – not an access token");
            throw new MessagingException("Access token required");
        }

        String userId = tokenValidator.extractUserId(signedJWT);

        if (!StringUtils.hasText(userId)) {
            log.warn("WebSocket CONNECT rejected – cannot extract userId from token");
            throw new MessagingException("Cannot extract userId from token");
        }

        log.info("WebSocket CONNECT – principal name set = [{}]", userId);

        String sessionId = accessor.getSessionId();

        // 4. Lưu mapping để dùng khi DISCONNECT
        sessionUserMap.put(sessionId, userId);

        // 5. Set principal để Spring Security nhận diện trong các handler sau
        accessor.setUser(new UsernamePasswordAuthenticationToken(userId, null));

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



}
