package com.svi.spring.tictactoe.mapper;

import com.svi.spring.tictactoe.dto.response.BoardResponse;
import com.svi.spring.tictactoe.entity.Move;
import com.svi.spring.tictactoe.enums.GameStatus;
import com.svi.spring.tictactoe.enums.ResponseMessage;
import com.svi.spring.tictactoe.enums.Symbol;
import com.svi.spring.tictactoe.game.GameEngine;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class BoardMapper {
    private static final String EMPTY_CELL = "";

    public BoardResponse toBoardResponse(String gameId, List<Move> moves, GameStatus status, Symbol nextTurn) {
        List<String> board = new ArrayList<>(Collections.nCopies(GameEngine.CELL_COUNT, EMPTY_CELL));
        moves.forEach(move -> board.set(move.location(), move.symbol().name()));
        return new BoardResponse(
                gameId,
                board,
                status,
                status == GameStatus.IN_PROGRESS ? nextTurn : null,
                toWinner(status),
                ResponseMessage.RECORDS_FOUND.getMessage());
    }

    private Symbol toWinner(GameStatus status) {
        return switch (status) {
            case X_WON -> Symbol.X;
            case O_WON -> Symbol.O;
            case WAITING_FOR_PLAYER, IN_PROGRESS, DRAW -> null;
        };
    }
}
