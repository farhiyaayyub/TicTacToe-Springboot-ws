package com.svi.spring.tictactoe.controller;

import com.svi.spring.tictactoe.dto.response.GameIdResponse;
import com.svi.spring.tictactoe.dto.response.PageResponse;
import com.svi.spring.tictactoe.service.PlayerService;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/players")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping("/{playerid}/games")
    public PageResponse<GameIdResponse> getPlayerGames(@PathVariable UUID playerid,
                                                       @RequestParam(defaultValue = "1") @Min(1) int page,
                                                       @RequestParam(defaultValue = "10") @Min(1) int limit) {
        return playerService.getPlayerGames(playerid, page, limit);
    }
}
