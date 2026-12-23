package com.svi.spring.tictactoe.dto.response;

import com.svi.spring.tictactoe.enums.GameStatus;

import java.util.List;

public record RoomResponse(String roomcode, String gameid, GameStatus status, List<RoomPlayerResponse> players,
                           String datecreated) {
}
