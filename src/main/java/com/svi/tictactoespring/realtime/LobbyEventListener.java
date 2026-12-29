package com.svi.tictactoespring.realtime;

import com.svi.tictactoespring.dto.websocket.event.LobbyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class LobbyEventListener {
    private final SimpMessagingTemplate messagingTemplate;

    public LobbyEventListener(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void broadcast(LobbyEvent event) {
        String destination = "/topic/lobbies/" + event.getLobbyCode();
        messagingTemplate.convertAndSend(destination, event);
    }
}
