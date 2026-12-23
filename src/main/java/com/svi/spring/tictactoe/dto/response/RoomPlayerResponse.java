package com.svi.spring.tictactoe.dto.response;

import com.svi.spring.tictactoe.enums.Symbol;

public record RoomPlayerResponse(String playerName, Symbol symbol) {
}
