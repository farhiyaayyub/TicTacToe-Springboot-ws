package com.svi.spring.tictactoe.controller;

import com.svi.spring.tictactoe.dto.request.SaveMoveRequest;
import com.svi.spring.tictactoe.dto.response.BoardResponse;
import com.svi.spring.tictactoe.dto.response.MessageResponse;
import com.svi.spring.tictactoe.dto.response.MoveResponse;
import com.svi.spring.tictactoe.dto.response.PageResponse;
import com.svi.spring.tictactoe.service.GameService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(ApiPaths.GAMES)
public class GameController {
    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping(ApiPaths.SAVE)
    public MessageResponse saveMove(@Valid @RequestBody SaveMoveRequest request) {
        return gameService.saveMove(request);
    }

    @GetMapping(ApiPaths.GAME_BY_ID)
    public PageResponse<MoveResponse> getGameMoves(
            @PathVariable UUID gameid,
            @RequestParam(defaultValue = PageDefaults.PAGE) @Min(PageDefaults.MIN_VALUE) int page,
            @RequestParam(defaultValue = PageDefaults.LIMIT) @Min(PageDefaults.MIN_VALUE) int limit) {
        return gameService.getGameMoves(gameid, page, limit);
    }

    @GetMapping(ApiPaths.GAME_BOARD)
    public BoardResponse getBoard(@PathVariable UUID gameid) {
        return gameService.getBoard(gameid);
    }
}
