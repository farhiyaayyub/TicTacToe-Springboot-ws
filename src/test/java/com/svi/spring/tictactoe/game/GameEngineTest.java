package com.svi.spring.tictactoe.game;

import com.svi.spring.tictactoe.entity.Move;
import com.svi.spring.tictactoe.enums.GameStatus;
import com.svi.spring.tictactoe.enums.ResponseMessage;
import com.svi.spring.tictactoe.enums.Symbol;
import com.svi.spring.tictactoe.exception.InvalidRecordException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameEngineTest {
    private final GameEngine engine = new GameEngine();

    @Test
    void findsWinnerDrawAndGameInProgress() {
        assertThat(engine.statusOf(List.of())).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(engine.statusOf(play(0, 3, 1, 4, 2))).isEqualTo(GameStatus.X_WON);
        assertThat(engine.statusOf(play(0, 2, 1, 4, 8, 6))).isEqualTo(GameStatus.O_WON);
        assertThat(engine.statusOf(play(0, 1, 2, 4, 3, 5, 7, 6, 8))).isEqualTo(GameStatus.DRAW);
        assertThat(engine.statusOf(play(0, 1, 2, 3, 5, 4, 6, 8, 7))).isEqualTo(GameStatus.DRAW);
    }

    @Test
    void winOnTheLastCellIsNotADraw() {
        assertThat(engine.statusOf(play(0, 1, 2, 3, 4, 5, 7, 6, 8))).isEqualTo(GameStatus.X_WON);
    }

    @Test
    void acceptsAlternatingTurnsStartingWithX() {
        assertThatCode(() -> engine.validateMove(List.of(), move("x", Symbol.X, 0))).doesNotThrowAnyException();
        assertThatCode(() -> engine.validateMove(play(0), move("o", Symbol.O, 1))).doesNotThrowAnyException();
    }

    @Test
    void refusesIllegalMoves() {
        assertRefused(List.of(), move("o", Symbol.O, 0), ResponseMessage.NOT_YOUR_TURN);
        assertRefused(play(0), move("x", Symbol.X, 1), ResponseMessage.NOT_YOUR_TURN);
        assertRefused(play(0), move("o", Symbol.O, 0), ResponseMessage.CELL_TAKEN);
        assertRefused(play(0), move("x", Symbol.O, 1), ResponseMessage.SYMBOL_MISMATCH);
        assertRefused(play(0, 1), move("other", Symbol.X, 2), ResponseMessage.SYMBOL_MISMATCH);
        assertRefused(play(0, 3, 1, 4, 2), move("o", Symbol.O, 5), ResponseMessage.GAME_FINISHED);
    }

    private void assertRefused(List<Move> moves, Move move, ResponseMessage reason) {
        assertThatThrownBy(() -> engine.validateMove(moves, move))
                .isInstanceOf(InvalidRecordException.class)
                .hasMessage(reason.getMessage());
    }

    private static List<Move> play(int... locations) {
        return IntStream.range(0, locations.length)
                .mapToObj(turn -> turn % 2 == 0
                        ? move("x", Symbol.X, locations[turn])
                        : move("o", Symbol.O, locations[turn]))
                .toList();
    }

    private static Move move(String playerId, Symbol symbol, int location) {
        return new Move("game", playerId, "Player", symbol, location, LocalDateTime.of(2026, 1, 1, 0, 0));
    }
}
