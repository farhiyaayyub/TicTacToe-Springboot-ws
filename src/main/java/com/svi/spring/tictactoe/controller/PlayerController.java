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
@RequestMapping(ApiPaths.PLAYERS)
public class PlayerController {
    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping(ApiPaths.PLAYER_GAMES)
    public PageResponse<GameIdResponse> getPlayerGames(
            @PathVariable UUID playerid,
            @RequestParam(defaultValue = PageDefaults.PAGE) @Min(PageDefaults.MIN_VALUE) int page,
            @RequestParam(defaultValue = PageDefaults.LIMIT) @Min(PageDefaults.MIN_VALUE) int limit) {
        return playerService.getPlayerGames(playerid, page, limit);
    }
}
