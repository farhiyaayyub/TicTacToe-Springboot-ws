package com.svi.spring.tictactoe.repository;

import com.svi.spring.tictactoe.entity.Room;
import com.svi.spring.tictactoe.entity.RoomPlayer;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {
    Optional<Room> findByRoomCode(String roomCode);

    Optional<Room> findByGameId(String gameId);

    List<Room> findAll();

    /** Adds the player to the room. The first player of a room creates it. */
    void addPlayer(String roomCode, String gameId, RoomPlayer player);
}
