package com.svi.spring.tictactoe.dto.response;

public record MoveResponse(String gameid, String playerid, String playerName, String symbol, int location,
                           String datesave) {
}
