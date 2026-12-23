package com.svi.spring.tictactoe.service.impl;

import com.svi.spring.tictactoe.dto.request.RoomPlayerRequest;
import com.svi.spring.tictactoe.dto.response.PageResponse;
import com.svi.spring.tictactoe.dto.response.RoomResponse;
import com.svi.spring.tictactoe.dto.response.RoomResultResponse;
import com.svi.spring.tictactoe.entity.Room;
import com.svi.spring.tictactoe.entity.RoomPlayer;
import com.svi.spring.tictactoe.enums.ResponseMessage;
import com.svi.spring.tictactoe.enums.Symbol;
import com.svi.spring.tictactoe.exception.InvalidRecordException;
import com.svi.spring.tictactoe.exception.RecordNotFoundException;
import com.svi.spring.tictactoe.exception.RoomConflictException;
import com.svi.spring.tictactoe.game.GameEngine;
import com.svi.spring.tictactoe.game.RoomCodeUtils;
import com.svi.spring.tictactoe.mapper.PageMapper;
import com.svi.spring.tictactoe.mapper.RoomMapper;
import com.svi.spring.tictactoe.repository.GameRepository;
import com.svi.spring.tictactoe.repository.RecordLock;
import com.svi.spring.tictactoe.repository.RoomRepository;
import com.svi.spring.tictactoe.service.RoomService;
import com.svi.spring.tictactoe.websocket.RoomUpdatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class RoomServiceImpl implements RoomService {
    private final RoomRepository roomRepository;
    private final GameRepository gameRepository;
    private final GameEngine gameEngine;
    private final RoomMapper roomMapper;
    private final PageMapper pageMapper;
    private final RecordLock recordLock;
    private final ApplicationEventPublisher eventPublisher;

    public RoomServiceImpl(RoomRepository roomRepository, GameRepository gameRepository, GameEngine gameEngine,
                           RoomMapper roomMapper, PageMapper pageMapper, RecordLock recordLock,
                           ApplicationEventPublisher eventPublisher) {
        this.roomRepository = roomRepository;
        this.gameRepository = gameRepository;
        this.gameEngine = gameEngine;
        this.roomMapper = roomMapper;
        this.pageMapper = pageMapper;
        this.recordLock = recordLock;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public RoomResultResponse createRoom(RoomPlayerRequest request) {
        RoomPlayer player = roomMapper.toRoomPlayer(request, Symbol.X, LocalDateTime.now());
        ensureIsNotGame(player);

        String gameId = generateGameId();
        String roomCode = RoomCodeUtils.fromGameId(gameId);
        roomRepository.addPlayer(roomCode, gameId, player);
        return publishRoom(roomCode, ResponseMessage.ROOM_CREATED);
    }

    @Override
    public RoomResultResponse joinRoom(String roomCode, RoomPlayerRequest request) {
        String code = RoomCodeUtils.normalize(roomCode);
        RoomPlayer player = roomMapper.toRoomPlayer(request, Symbol.O, LocalDateTime.now());
        ensureIsNotGame(player);

        recordLock.runWithLocks(List.of(code), () -> {
            Room room = findRoom(code);
            if (room.hasPlayer(player.playerId())) {
                throw new RoomConflictException(ResponseMessage.ALREADY_IN_ROOM);
            }
            if (room.isFull()) {
                throw new RoomConflictException(ResponseMessage.ROOM_FULL);
            }
            roomRepository.addPlayer(code, room.gameId(), player);
        });
        return publishRoom(code, ResponseMessage.ROOM_JOINED);
    }

    @Override
    public RoomResultResponse getRoom(String roomCode) {
        Room room = findRoom(RoomCodeUtils.normalize(roomCode));
        return new RoomResultResponse(toResponse(room), ResponseMessage.RECORDS_FOUND.getMessage());
    }

    @Override
    public PageResponse<RoomResponse> getRooms(int page, int limit) {
        List<Room> newestFirst = roomRepository.findAll().stream()
                .sorted(Comparator.comparing(Room::dateCreated).reversed().thenComparing(Room::roomCode))
                .toList();
        return pageMapper.toPageResponse(newestFirst, page, limit, this::toResponse);
    }

    private String generateGameId() {
        String gameId;
        do {
            gameId = UUID.randomUUID().toString();
        } while (roomRepository.findByRoomCode(RoomCodeUtils.fromGameId(gameId)).isPresent());
        return gameId;
    }

    private void ensureIsNotGame(RoomPlayer player) {
        if (gameRepository.exists(player.playerId())) {
            throw new InvalidRecordException(ResponseMessage.PLAYER_ID_IS_GAME);
        }
    }

    private Room findRoom(String roomCode) {
        return roomRepository.findByRoomCode(roomCode).orElseThrow(RecordNotFoundException::new);
    }

    private RoomResultResponse publishRoom(String roomCode, ResponseMessage message) {
        RoomResponse response = toResponse(findRoom(roomCode));
        eventPublisher.publishEvent(new RoomUpdatedEvent(response));
        return new RoomResultResponse(response, message.getMessage());
    }

    private RoomResponse toResponse(Room room) {
        return roomMapper.toRoomResponse(room, gameEngine.statusOf(gameRepository.findByGameId(room.gameId())));
    }
}
