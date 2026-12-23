package com.svi.spring.tictactoe.dto.response;

import java.util.List;

/** Body of every endpoint that returns a list. */
public record PageResponse<T>(List<T> list, int page, int limit, int total, String msg) {
}
