package com.svi.spring.tictactoe.entity;

import com.svi.spring.tictactoe.enums.Symbol;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

public record Room(String roomCode, String gameId, List<RoomPlayer> players) {

    private static final int CODE_LENGTH = 8;

    public static String codeOf(String gameId) {
        return gameId.substring(0, CODE_LENGTH).toUpperCase(Locale.ROOT);
    }

    public boolean isFull() {
        return players.size() == Symbol.values().length;
    }

    public boolean hasPlayer(String playerId) {
        return players.stream().anyMatch(player -> player.playerId().equals(playerId));
    }

    public boolean hasPlayer(String playerId, Symbol symbol) {
        return players.stream()
                .anyMatch(player -> player.playerId().equals(playerId) && player.symbol() == symbol);
    }

    public LocalDateTime dateCreated() {
        return players.getFirst().dateJoined();
    }
}
