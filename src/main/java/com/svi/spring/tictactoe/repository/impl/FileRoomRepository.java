package com.svi.spring.tictactoe.repository.impl;

import com.svi.spring.tictactoe.entity.Room;
import com.svi.spring.tictactoe.entity.RoomPlayer;
import com.svi.spring.tictactoe.enums.Symbol;
import com.svi.spring.tictactoe.game.RoomCodeUtils;
import com.svi.spring.tictactoe.repository.RecordLock;
import com.svi.spring.tictactoe.repository.RoomRepository;
import com.svi.spring.tictactoe.validation.DateUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/** {@code <roomcode>.txt}: gameid,playerid,playerName,symbol,datejoined (one line per player) */
@Repository
public class FileRoomRepository extends AbstractFileRepository implements RoomRepository {

    public FileRoomRepository(@Value("${tictactoe.rooms.path}") Path roomsPath, RecordLock recordLock) {
        super(roomsPath, recordLock);
    }

    @Override
    public Optional<Room> findByRoomCode(String roomCode) {
        List<String[]> records = readLines(roomCode).stream()
                .map(line -> line.split(DELIMITER))
                .toList();
        if (records.isEmpty()) {
            return Optional.empty();
        }
        List<RoomPlayer> players = records.stream().map(this::toRoomPlayer).toList();
        return Optional.of(new Room(roomCode, records.getFirst()[0], players));
    }

    @Override
    public Optional<Room> findByGameId(String gameId) {
        return findByRoomCode(RoomCodeUtils.fromGameId(gameId))
                .filter(room -> room.gameId().equals(gameId));
    }

    @Override
    public List<Room> findAll() {
        return findIds().stream().map(this::findByRoomCode).flatMap(Optional::stream).toList();
    }

    @Override
    public void addPlayer(String roomCode, String gameId, RoomPlayer player) {
        appendLine(roomCode,
                gameId,
                player.playerId(),
                player.playerName(),
                player.symbol().name(),
                DateUtils.format(player.dateJoined()));
    }

    private RoomPlayer toRoomPlayer(String[] fields) {
        return new RoomPlayer(fields[1], fields[2], Symbol.valueOf(fields[3]), DateUtils.parse(fields[4]));
    }
}
