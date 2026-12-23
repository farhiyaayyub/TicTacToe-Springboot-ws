package com.svi.spring.tictactoe.game;

import com.svi.spring.tictactoe.entity.Move;
import com.svi.spring.tictactoe.enums.GameStatus;
import com.svi.spring.tictactoe.enums.ResponseMessage;
import com.svi.spring.tictactoe.enums.Symbol;
import com.svi.spring.tictactoe.exception.InvalidRecordException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** The rules of Tic Tac Toe. Moves are always given in the order they were played. */
@Component
public class GameEngine {
    public static final int CELL_COUNT = 9;
    private static final List<Set<Integer>> WIN_LINES = List.of(
            Set.of(0, 1, 2), Set.of(3, 4, 5), Set.of(6, 7, 8),
            Set.of(0, 3, 6), Set.of(1, 4, 7), Set.of(2, 5, 8),
            Set.of(0, 4, 8), Set.of(2, 4, 6));

    public void validateMove(List<Move> moves, Move move) {
        if (statusOf(moves) != GameStatus.IN_PROGRESS) {
            throw new InvalidRecordException(ResponseMessage.GAME_FINISHED);
        }
        if (moves.stream().anyMatch(played -> played.location() == move.location())) {
            throw new InvalidRecordException(ResponseMessage.CELL_TAKEN);
        }
        if (move.symbol() != nextTurn(moves)) {
            throw new InvalidRecordException(ResponseMessage.NOT_YOUR_TURN);
        }
        if (moves.stream().anyMatch(played -> isSymbolMismatch(played, move))) {
            throw new InvalidRecordException(ResponseMessage.SYMBOL_MISMATCH);
        }
    }

    public GameStatus statusOf(List<Move> moves) {
        if (hasWon(moves, Symbol.X)) {
            return GameStatus.X_WON;
        }
        if (hasWon(moves, Symbol.O)) {
            return GameStatus.O_WON;
        }
        return moves.size() >= CELL_COUNT ? GameStatus.DRAW : GameStatus.IN_PROGRESS;
    }

    /** X always goes first, then the symbols alternate. */
    public Symbol nextTurn(List<Move> moves) {
        return moves.size() % 2 == 0 ? Symbol.X : Symbol.O;
    }

    private boolean hasWon(List<Move> moves, Symbol symbol) {
        Set<Integer> cells = moves.stream()
                .filter(move -> move.symbol() == symbol)
                .map(Move::location)
                .collect(Collectors.toSet());
        return WIN_LINES.stream().anyMatch(cells::containsAll);
    }

    /** One symbol belongs to one player for the whole game. */
    private boolean isSymbolMismatch(Move played, Move move) {
        boolean sameSymbol = played.symbol() == move.symbol();
        boolean samePlayer = played.playerId().equals(move.playerId());
        return sameSymbol != samePlayer;
    }
}
