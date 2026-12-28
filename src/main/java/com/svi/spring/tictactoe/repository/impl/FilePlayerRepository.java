package com.svi.spring.tictactoe.repository.impl;

import com.svi.spring.tictactoe.repository.PlayerRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.util.List;

@Repository
public class FilePlayerRepository extends AbstractFileRepository implements PlayerRepository {

    public FilePlayerRepository(@Value("${tictactoe.players.path}") Path playersPath) {
        super(playersPath);
    }

    @Override
    public List<String> findGameIds(String playerId) {
        return readLines(playerId).stream().distinct().toList();
    }

    @Override
    public boolean exists(String playerId) {
        return !readLines(playerId).isEmpty();
    }

    @Override
    public void addGameId(String playerId, String gameId) {
        appendLine(playerId, gameId);
    }
}
