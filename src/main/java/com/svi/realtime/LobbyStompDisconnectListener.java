package com.svi.realtime;

import com.svi.exceptions.InvalidRequestException;
import com.svi.exceptions.RecordNotFoundException;
import com.svi.service.LobbyService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.Set;

@Component
public class LobbyStompDisconnectListener {
    private final LobbyService lobbyService;
    private final LobbyStompSessionRegistry sessionRegistry;

    public LobbyStompDisconnectListener(
            LobbyService lobbyService,
            LobbyStompSessionRegistry sessionRegistry
    ) {
        this.lobbyService = lobbyService;
        this.sessionRegistry = sessionRegistry;
    }

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        Set<String> disconnectedMembers = sessionRegistry.removeSession(event.getSessionId());
        for (String memberKey : disconnectedMembers) {
            int separator = memberKey.lastIndexOf('-');
            if (separator < 1 || separator == memberKey.length() - 1) {
                continue;
            }

            String playerId = memberKey.substring(0, separator);
            String lobbyCode = memberKey.substring(separator + 1);
            try {
                lobbyService.leaveLobby(lobbyCode, playerId);
            } catch (InvalidRequestException | RecordNotFoundException ignored) {
                // A REST leave or lobby closure may have completed before the socket disconnect arrived.
            }
        }
    }
}
