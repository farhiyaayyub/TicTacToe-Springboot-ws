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
@RequestMapping("/api/v1/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping("/save")
    public MessageResponse saveMove(@Valid @RequestBody SaveMoveRequest request) {
        return gameService.saveMove(request);
    }

    @GetMapping("/{gameid}")
    public PageResponse<MoveResponse> getGameMoves(@PathVariable UUID gameid,
                                                   @RequestParam(defaultValue = "1") @Min(1) int page,
                                                   @RequestParam(defaultValue = "10") @Min(1) int limit) {
        return gameService.getGameMoves(gameid, page, limit);
    }

    @GetMapping("/{gameid}/board")
    public BoardResponse getBoard(@PathVariable UUID gameid) {
        return gameService.getBoard(gameid);
    }
}
