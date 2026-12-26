package com.svi.spring.tictactoe.dto.response;

import java.util.List;

public record PageResponse<T>(List<T> list, int page, int limit, int total, String msg) {
}
