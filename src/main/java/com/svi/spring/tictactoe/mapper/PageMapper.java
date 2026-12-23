package com.svi.spring.tictactoe.mapper;

import com.svi.spring.tictactoe.dto.response.PageResponse;
import com.svi.spring.tictactoe.enums.ResponseMessage;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;

@Component
public class PageMapper {

    /** Only the items of the requested page are converted. A page past the end gives an empty list. */
    public <S, T> PageResponse<T> toPageResponse(List<S> items, int page, int limit, Function<S, T> converter) {
        List<T> list = items.stream()
                .skip((page - 1L) * limit)
                .limit(limit)
                .map(converter)
                .toList();
        return new PageResponse<>(list, page, limit, items.size(), ResponseMessage.RECORDS_FOUND.getMessage());
    }
}
