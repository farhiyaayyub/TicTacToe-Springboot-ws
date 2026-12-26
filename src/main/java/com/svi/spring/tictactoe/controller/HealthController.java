package com.svi.spring.tictactoe.controller;

import com.svi.spring.tictactoe.dto.response.MessageResponse;
import com.svi.spring.tictactoe.enums.ResponseMessage;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/api/v1/health")
    public MessageResponse health() {
        return new MessageResponse(ResponseMessage.OK.getMessage());
    }
}
