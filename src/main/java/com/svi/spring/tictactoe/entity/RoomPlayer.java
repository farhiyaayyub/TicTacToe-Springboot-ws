package com.svi.spring.tictactoe.entity;

import com.svi.spring.tictactoe.enums.Symbol;

import java.time.LocalDateTime;

public record RoomPlayer(String playerId, String playerName, Symbol symbol, LocalDateTime dateJoined) {
}
