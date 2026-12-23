package com.svi.spring.tictactoe.websocket;

import com.svi.spring.tictactoe.dto.response.RoomResponse;

public record RoomUpdatedEvent(RoomResponse room) {
}
