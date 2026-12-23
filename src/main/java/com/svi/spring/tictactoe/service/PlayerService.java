package com.svi.spring.tictactoe.service;

import com.svi.spring.tictactoe.dto.response.GameIdResponse;
import com.svi.spring.tictactoe.dto.response.PageResponse;

import java.util.UUID;

public interface PlayerService {
    PageResponse<GameIdResponse> getPlayerGames(UUID playerId, int page, int limit);
}
