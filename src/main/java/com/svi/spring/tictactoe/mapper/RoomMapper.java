package com.svi.spring.tictactoe.mapper;

import com.svi.spring.tictactoe.dto.request.RoomPlayerRequest;
import com.svi.spring.tictactoe.dto.response.RoomPlayerResponse;
import com.svi.spring.tictactoe.dto.response.RoomResponse;
import com.svi.spring.tictactoe.entity.Room;
import com.svi.spring.tictactoe.entity.RoomPlayer;
import com.svi.spring.tictactoe.enums.GameStatus;
import com.svi.spring.tictactoe.enums.Symbol;
import com.svi.spring.tictactoe.validation.DateUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Locale;

@Component
public class RoomMapper {

    public RoomPlayer toRoomPlayer(RoomPlayerRequest request, Symbol symbol, LocalDateTime dateJoined) {
        return new RoomPlayer(
                request.playerid().toLowerCase(Locale.ROOT), request.playerName(), symbol, dateJoined);
    }

    public RoomResponse toRoomResponse(Room room, GameStatus gameStatus) {
        return new RoomResponse(
                room.roomCode(),
                room.gameId(),
                room.isFull() ? gameStatus : GameStatus.WAITING_FOR_PLAYER,
                room.players().stream().map(this::toRoomPlayerResponse).toList(),
                DateUtils.format(room.dateCreated()));
    }

    private RoomPlayerResponse toRoomPlayerResponse(RoomPlayer player) {
        return new RoomPlayerResponse(player.playerName(), player.symbol());
    }
}
