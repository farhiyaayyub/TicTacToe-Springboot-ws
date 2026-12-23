package com.svi.spring.tictactoe.repository;

import java.util.List;

public interface PlayerRepository {

    /** The games of the player in the order they were saved; empty when there is no such player. */
    List<String> findGameIds(String playerId);

    boolean exists(String playerId);

    void addGameId(String playerId, String gameId);
}
