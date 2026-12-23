package com.svi.spring.tictactoe.service;

import com.svi.spring.tictactoe.dto.request.RoomPlayerRequest;
import com.svi.spring.tictactoe.dto.response.PageResponse;
import com.svi.spring.tictactoe.dto.response.RoomResponse;
import com.svi.spring.tictactoe.dto.response.RoomResultResponse;

public interface RoomService {
    RoomResultResponse createRoom(RoomPlayerRequest request);

    RoomResultResponse joinRoom(String roomCode, RoomPlayerRequest request);

    RoomResultResponse getRoom(String roomCode);

    PageResponse<RoomResponse> getRooms(int page, int limit);
}
