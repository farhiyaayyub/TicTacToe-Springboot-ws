package com.svi.spring.tictactoe.service;

import com.svi.spring.tictactoe.dto.request.SaveMoveRequest;
import com.svi.spring.tictactoe.dto.response.BoardResponse;
import com.svi.spring.tictactoe.dto.response.MessageResponse;
import com.svi.spring.tictactoe.dto.response.MoveResponse;
import com.svi.spring.tictactoe.dto.response.PageResponse;

import java.util.UUID;

public interface GameService {
    MessageResponse saveMove(SaveMoveRequest request);

    PageResponse<MoveResponse> getGameMoves(UUID gameId, int page, int limit);

    BoardResponse getBoard(UUID gameId);
}
