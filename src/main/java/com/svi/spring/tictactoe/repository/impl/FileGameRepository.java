package com.svi.spring.tictactoe.repository.impl;

import com.svi.spring.tictactoe.entity.Move;
import com.svi.spring.tictactoe.enums.Symbol;
import com.svi.spring.tictactoe.repository.GameRepository;
import com.svi.spring.tictactoe.repository.RecordLock;
import com.svi.spring.tictactoe.validation.DateUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.util.List;

/** {@code <gameid>.txt}: gameid,playerid,playerName,symbol,location,datesave */
@Repository
public class FileGameRepository extends AbstractFileRepository implements GameRepository {

    public FileGameRepository(@Value("${tictactoe.records.path}") Path recordsPath, RecordLock recordLock) {
        super(recordsPath, recordLock);
    }

    @Override
    public List<Move> findByGameId(String gameId) {
        List<String> lines = readLines(gameId);
        return isPlayerFile(lines) ? List.of() : lines.stream().map(this::toMove).toList();
    }

    @Override
    public boolean exists(String gameId) {
        List<String> lines = readLines(gameId);
        return !lines.isEmpty() && !isPlayerFile(lines);
    }

    @Override
    public void save(Move move) {
        appendLine(move.gameId(),
                move.gameId(),
                move.playerId(),
                move.playerName(),
                move.symbol().name(),
                String.valueOf(move.location()),
                DateUtils.format(move.dateSave()));
    }

    private Move toMove(String line) {
        String[] fields = line.split(DELIMITER);
        return new Move(fields[0], fields[1], fields[2], Symbol.valueOf(fields[3]),
                Integer.parseInt(fields[4]), DateUtils.parse(fields[5]));
    }
}
