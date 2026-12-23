package com.svi.spring.tictactoe.websocket;

import com.svi.spring.tictactoe.dto.response.BoardResponse;

public record BoardUpdatedEvent(BoardResponse board) {
}
