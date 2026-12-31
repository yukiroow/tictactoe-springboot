package com.svi.realtime;

import com.svi.util.ValidationUtil;
import org.jspecify.annotations.NonNull;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.security.Principal;

@Component
public class LobbyStompChannelInterceptor implements ChannelInterceptor {
    private final LobbySubscriptionAuthorizer subscriptionAuthorizer;

    public LobbyStompChannelInterceptor(LobbySubscriptionAuthorizer subscriptionAuthorizer) {
        this.subscriptionAuthorizer = subscriptionAuthorizer;
    }

    @Override
    public Message<?> preSend(@NonNull Message<?> message, @NonNull MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) {
            return message;
        }

        if (accessor.getCommand() == StompCommand.CONNECT) {
            String headerPlayerId = accessor.getFirstNativeHeader("playerid");
            if (headerPlayerId == null) {
                throw new MessageDeliveryException(message, "STOMP playerid header is required.");
            }
            String playerId = ValidationUtil.normalizeUsername(headerPlayerId);
            Principal principal = () -> playerId;
            accessor.setUser(principal);
        } else if (accessor.getCommand() == StompCommand.SEND) {
            throw new MessageDeliveryException(message, "Game actions must use REST.");
        } else if (accessor.getCommand() == StompCommand.SUBSCRIBE) {
            subscriptionAuthorizer.authorizeAndRegister(message, accessor);
        }

        return message;
    }
}
