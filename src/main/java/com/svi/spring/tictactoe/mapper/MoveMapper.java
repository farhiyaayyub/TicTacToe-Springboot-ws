package com.svi.spring.tictactoe.mapper;

import com.svi.spring.tictactoe.dto.request.SaveMoveRequest;
import com.svi.spring.tictactoe.dto.response.MoveResponse;
import com.svi.spring.tictactoe.entity.Move;
import com.svi.spring.tictactoe.enums.Symbol;
import com.svi.spring.tictactoe.validation.DateUtils;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class MoveMapper {

    public Move toMove(SaveMoveRequest request) {
        return new Move(
                request.gameid().toLowerCase(Locale.ROOT),
                request.playerid().toLowerCase(Locale.ROOT),
                request.playerName(),
                Symbol.valueOf(request.symbol()),
                request.location(),
                DateUtils.parse(request.datesave()));
    }

    public MoveResponse toMoveResponse(Move move) {
        return new MoveResponse(
                move.gameId(),
                move.playerId(),
                move.playerName(),
                move.symbol().name(),
                move.location(),
                DateUtils.format(move.dateSave()));
    }
}
