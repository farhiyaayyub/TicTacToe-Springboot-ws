package com.svi.spring.tictactoe.websocket;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class RealtimePublisher {

    private static final String LOBBY_TOPIC = "/topic/rooms";
    private static final String GAME_TOPIC = "/topic/games/";

    private final SimpMessagingTemplate messagingTemplate;

    public RealtimePublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void onBoardUpdated(BoardUpdatedEvent event) {
        messagingTemplate.convertAndSend(GAME_TOPIC + event.board().gameid(), event.board());
    }

    @EventListener
    public void onRoomUpdated(RoomUpdatedEvent event) {
        messagingTemplate.convertAndSend(LOBBY_TOPIC, event.room());
    }
}
