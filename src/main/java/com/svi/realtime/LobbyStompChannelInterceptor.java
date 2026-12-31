package com.svi.realtime;

import com.svi.model.live.LiveLobby;
import com.svi.service.LobbyService;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class LobbyStompChannelInterceptor implements ChannelInterceptor {
    private static final Pattern LOBBY_TOPIC = Pattern.compile("^/topic/lobbies/([A-Z0-9]{6})$");

    private final LobbyService lobbyService;
    private final LobbyStompSessionRegistry sessionRegistry;

    public LobbyStompChannelInterceptor(LobbyService lobbyService, LobbyStompSessionRegistry sessionRegistry) {
        this.lobbyService = lobbyService;
        this.sessionRegistry = sessionRegistry;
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
            registerLobbySubscription(message, accessor);
        }

        return message;
    }

    private void registerLobbySubscription(Message<?> message, StompHeaderAccessor accessor) {
        Principal principal = accessor.getUser();
        String destination = accessor.getDestination();
        Matcher matcher = destination == null ? null : LOBBY_TOPIC.matcher(destination);
        if (principal == null || matcher == null || !matcher.matches()) {
            throw new MessageDeliveryException(message, "A valid lobby subscription is required.");
        }

        String lobbyCode = ValidationUtil.normalizeLobbyCode(matcher.group(1));
        String playerId = principal.getName();
        LiveLobby lobby = lobbyService.findLiveLobby(lobbyCode)
                .orElseThrow(() -> new MessageDeliveryException(message, "Lobby not found."));
        boolean isMember = lobby.getCreator().getPlayerId().equals(playerId)
                || (lobby.getSecondPlayer() != null
                && lobby.getSecondPlayer().getPlayerId().equals(playerId))
                || lobby.getSpectators().containsKey(playerId);
        if (!isMember) {
            throw new MessageDeliveryException(message, "Player is not a member of this lobby.");
        }

        sessionRegistry.register(accessor.getSessionId(), playerId, lobbyCode);
    }
}
