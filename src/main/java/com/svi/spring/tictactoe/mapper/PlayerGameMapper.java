package com.svi.spring.tictactoe.mapper;

import com.svi.spring.tictactoe.dto.response.GameIdResponse;
import org.springframework.stereotype.Component;

@Component
public class PlayerGameMapper {

    public GameIdResponse toGameIdResponse(String gameId) {
        return new GameIdResponse(gameId);
    }
}
