package com.svi.spring.tictactoe.entity;

import com.svi.spring.tictactoe.enums.Symbol;

import java.time.LocalDateTime;

public record Move(String gameId, String playerId, String playerName, Symbol symbol, int location,
                   LocalDateTime dateSave) {
}
