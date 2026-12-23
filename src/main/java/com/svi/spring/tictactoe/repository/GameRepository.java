package com.svi.spring.tictactoe.repository;

import com.svi.spring.tictactoe.entity.Move;

import java.util.List;

public interface GameRepository {

    /** The moves in the order they were saved; empty when there is no such game. */
    List<Move> findByGameId(String gameId);

    boolean exists(String gameId);

    void save(Move move);
}
