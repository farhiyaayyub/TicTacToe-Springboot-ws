package com.svi.spring.tictactoe.dto.response;

import java.util.List;

public record ErrorResponse(String msg, List<String> errors) {
}
