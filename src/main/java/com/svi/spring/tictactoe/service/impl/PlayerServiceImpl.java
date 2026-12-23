package com.svi.spring.tictactoe.service.impl;

import com.svi.spring.tictactoe.dto.response.GameIdResponse;
import com.svi.spring.tictactoe.dto.response.PageResponse;
import com.svi.spring.tictactoe.exception.RecordNotFoundException;
import com.svi.spring.tictactoe.mapper.PageMapper;
import com.svi.spring.tictactoe.mapper.PlayerGameMapper;
import com.svi.spring.tictactoe.repository.PlayerRepository;
import com.svi.spring.tictactoe.service.PlayerService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PlayerServiceImpl implements PlayerService {
    private final PlayerRepository playerRepository;
    private final PlayerGameMapper playerGameMapper;
    private final PageMapper pageMapper;

    public PlayerServiceImpl(PlayerRepository playerRepository, PlayerGameMapper playerGameMapper,
                             PageMapper pageMapper) {
        this.playerRepository = playerRepository;
        this.playerGameMapper = playerGameMapper;
        this.pageMapper = pageMapper;
    }

    @Override
    public PageResponse<GameIdResponse> getPlayerGames(UUID playerId, int page, int limit) {
        List<String> gameIds = playerRepository.findGameIds(playerId.toString());
        if (gameIds.isEmpty()) {
            throw new RecordNotFoundException();
        }
        return pageMapper.toPageResponse(gameIds, page, limit, playerGameMapper::toGameIdResponse);
    }
}
