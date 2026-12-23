package com.svi.spring.tictactoe.repository.impl;

import com.svi.spring.tictactoe.repository.PlayerRepository;
import com.svi.spring.tictactoe.repository.RecordLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.util.List;

/** {@code <playerid>.txt}: one gameid per line */
@Repository
public class FilePlayerRepository extends AbstractFileRepository implements PlayerRepository {

    public FilePlayerRepository(@Value("${tictactoe.records.path}") Path recordsPath, RecordLock recordLock) {
        super(recordsPath, recordLock);
    }

    @Override
    public List<String> findGameIds(String playerId) {
        List<String> lines = readLines(playerId);
        return isPlayerFile(lines) ? lines.stream().distinct().toList() : List.of();
    }

    @Override
    public boolean exists(String playerId) {
        return isPlayerFile(readLines(playerId));
    }

    @Override
    public void addGameId(String playerId, String gameId) {
        appendLine(playerId, gameId);
    }
}
