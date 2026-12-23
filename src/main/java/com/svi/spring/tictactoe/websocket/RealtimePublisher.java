package com.svi.spring.tictactoe.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class RealtimePublisher {
    private static final Logger LOGGER = LoggerFactory.getLogger(RealtimePublisher.class);

    private final SimpMessagingTemplate messagingTemplate;

    public RealtimePublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void onBoardUpdated(BoardUpdatedEvent event) {
        send(WebSocketPaths.GAME_TOPIC_PREFIX + event.board().gameid(), event.board());
    }

    @EventListener
    public void onRoomUpdated(RoomUpdatedEvent event) {
        send(WebSocketPaths.LOBBY_TOPIC, event.room());
    }

    /** The record is already saved at this point, so a failed push must not fail the request. */
    private void send(String topic, Object payload) {
        try {
            messagingTemplate.convertAndSend(topic, payload);
        } catch (MessagingException e) {
            LOGGER.warn("Could not send an update to {}", topic, e);
        }
    }
}
