package com.svi.spring.tictactoe.dto.response;

import com.svi.spring.tictactoe.enums.GameStatus;
import com.svi.spring.tictactoe.enums.Symbol;

import java.util.List;

public record BoardResponse(String gameid, List<String> board, GameStatus status, Symbol nextTurn,
                            Symbol winner, String msg) {
}
