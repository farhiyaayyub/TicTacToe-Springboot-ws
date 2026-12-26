package com.svi.spring.tictactoe.controller;

import com.svi.spring.tictactoe.dto.request.RoomPlayerRequest;
import com.svi.spring.tictactoe.dto.response.PageResponse;
import com.svi.spring.tictactoe.dto.response.RoomResponse;
import com.svi.spring.tictactoe.dto.response.RoomResultResponse;
import com.svi.spring.tictactoe.service.RoomService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResultResponse createRoom(@Valid @RequestBody RoomPlayerRequest request) {
        return roomService.createRoom(request);
    }

    @GetMapping
    public PageResponse<RoomResponse> getRooms(@RequestParam(defaultValue = "1") @Min(1) int page,
                                               @RequestParam(defaultValue = "10") @Min(1) int limit) {
        return roomService.getRooms(page, limit);
    }

    @GetMapping("/{roomcode:[0-9A-Fa-f]{8}}")
    public RoomResultResponse getRoom(@PathVariable String roomcode) {
        return roomService.getRoom(roomcode);
    }

    @PostMapping("/{roomcode:[0-9A-Fa-f]{8}}/join")
    public RoomResultResponse joinRoom(@PathVariable String roomcode,
                                       @Valid @RequestBody RoomPlayerRequest request) {
        return roomService.joinRoom(roomcode, request);
    }
}
