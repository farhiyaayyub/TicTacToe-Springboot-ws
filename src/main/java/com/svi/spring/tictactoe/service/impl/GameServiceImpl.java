package com.svi.spring.tictactoe.service.impl;

import com.svi.spring.tictactoe.dto.request.SaveMoveRequest;
import com.svi.spring.tictactoe.dto.response.BoardResponse;
import com.svi.spring.tictactoe.dto.response.MessageResponse;
import com.svi.spring.tictactoe.dto.response.MoveResponse;
import com.svi.spring.tictactoe.dto.response.PageResponse;
import com.svi.spring.tictactoe.entity.Move;
import com.svi.spring.tictactoe.entity.Room;
import com.svi.spring.tictactoe.enums.GameStatus;
import com.svi.spring.tictactoe.enums.ResponseMessage;
import com.svi.spring.tictactoe.exception.InvalidRecordException;
import com.svi.spring.tictactoe.exception.RecordNotFoundException;
import com.svi.spring.tictactoe.game.GameEngine;
import com.svi.spring.tictactoe.game.RoomCodeUtils;
import com.svi.spring.tictactoe.mapper.BoardMapper;
import com.svi.spring.tictactoe.mapper.MoveMapper;
import com.svi.spring.tictactoe.mapper.PageMapper;
import com.svi.spring.tictactoe.mapper.RoomMapper;
import com.svi.spring.tictactoe.repository.GameRepository;
import com.svi.spring.tictactoe.repository.PlayerRepository;
import com.svi.spring.tictactoe.repository.RecordLock;
import com.svi.spring.tictactoe.repository.RoomRepository;
import com.svi.spring.tictactoe.service.GameService;
import com.svi.spring.tictactoe.websocket.BoardUpdatedEvent;
import com.svi.spring.tictactoe.websocket.RoomUpdatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class GameServiceImpl implements GameService {
    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;
    private final RoomRepository roomRepository;
    private final GameEngine gameEngine;
    private final MoveMapper moveMapper;
    private final BoardMapper boardMapper;
    private final RoomMapper roomMapper;
    private final PageMapper pageMapper;
    private final RecordLock recordLock;
    private final ApplicationEventPublisher eventPublisher;

    public GameServiceImpl(GameRepository gameRepository, PlayerRepository playerRepository,
                           RoomRepository roomRepository, GameEngine gameEngine, MoveMapper moveMapper,
                           BoardMapper boardMapper, RoomMapper roomMapper, PageMapper pageMapper,
                           RecordLock recordLock, ApplicationEventPublisher eventPublisher) {
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
        this.roomRepository = roomRepository;
        this.gameEngine = gameEngine;
        this.moveMapper = moveMapper;
        this.boardMapper = boardMapper;
        this.roomMapper = roomMapper;
        this.pageMapper = pageMapper;
        this.recordLock = recordLock;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public MessageResponse saveMove(SaveMoveRequest request) {
        Move move = moveMapper.toMove(request);
        String gameId = move.gameId();
        String playerId = move.playerId();

        recordLock.runWithLocks(List.of(gameId, playerId, RoomCodeUtils.fromGameId(gameId)), () -> {
            Optional<Room> room = roomRepository.findByGameId(gameId);
            ensureIdsKeepTheirKind(gameId, playerId);
            room.ifPresent(found -> ensurePlayerMayMove(found, move));
            gameEngine.validateMove(gameRepository.findByGameId(gameId), move);

            if (!playerRepository.findGameIds(playerId).contains(gameId)) {
                playerRepository.addGameId(playerId, gameId);
            }
            gameRepository.save(move);
            publishUpdates(gameId, room);
        });
        return new MessageResponse(ResponseMessage.RECORD_SAVED.getMessage());
    }

    @Override
    public PageResponse<MoveResponse> getGameMoves(UUID gameId, int page, int limit) {
        List<Move> moves = gameRepository.findByGameId(gameId.toString()).stream()
                .sorted(Comparator.comparing(Move::dateSave))
                .toList();
        if (moves.isEmpty()) {
            throw new RecordNotFoundException();
        }
        return pageMapper.toPageResponse(moves, page, limit, moveMapper::toMoveResponse);
    }

    @Override
    public BoardResponse getBoard(UUID gameId) {
        String id = gameId.toString();
        List<Move> moves = gameRepository.findByGameId(id);
        Optional<Room> room = roomRepository.findByGameId(id);
        if (moves.isEmpty() && room.isEmpty()) {
            throw new RecordNotFoundException();
        }
        boolean isWaiting = room.isPresent() && !room.get().isFull();
        return toBoard(id, moves, isWaiting ? GameStatus.WAITING_FOR_PLAYER : gameEngine.statusOf(moves));
    }

    /**
     * Game files and player files live in the same folder and are named after their id, so an id
     * that already names one kind of file must never be written as the other kind.
     */
    private void ensureIdsKeepTheirKind(String gameId, String playerId) {
        if (gameId.equals(playerId)) {
            throw new InvalidRecordException(ResponseMessage.SAME_IDS);
        }
        if (playerRepository.exists(gameId)) {
            throw new InvalidRecordException(ResponseMessage.GAME_ID_IS_PLAYER);
        }
        if (gameRepository.exists(playerId)) {
            throw new InvalidRecordException(ResponseMessage.PLAYER_ID_IS_GAME);
        }
    }

    private void ensurePlayerMayMove(Room room, Move move) {
        if (!room.isFull()) {
            throw new InvalidRecordException(ResponseMessage.ROOM_NOT_READY);
        }
        if (!room.hasPlayer(move.playerId(), move.symbol())) {
            throw new InvalidRecordException(ResponseMessage.NOT_IN_ROOM);
        }
    }

    private void publishUpdates(String gameId, Optional<Room> room) {
        List<Move> moves = gameRepository.findByGameId(gameId);
        GameStatus status = gameEngine.statusOf(moves);
        eventPublisher.publishEvent(new BoardUpdatedEvent(toBoard(gameId, moves, status)));
        if (status != GameStatus.IN_PROGRESS) {
            room.map(found -> new RoomUpdatedEvent(roomMapper.toRoomResponse(found, status)))
                    .ifPresent(eventPublisher::publishEvent);
        }
    }

    private BoardResponse toBoard(String gameId, List<Move> moves, GameStatus status) {
        return boardMapper.toBoardResponse(gameId, moves, status, gameEngine.nextTurn(moves));
    }
}
