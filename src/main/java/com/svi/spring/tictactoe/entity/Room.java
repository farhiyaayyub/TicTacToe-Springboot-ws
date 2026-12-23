package com.svi.spring.tictactoe.entity;

import com.svi.spring.tictactoe.enums.Symbol;

import java.time.LocalDateTime;
import java.util.List;

/** The first player is always the one who created the room. */
public record Room(String roomCode, String gameId, List<RoomPlayer> players) {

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
