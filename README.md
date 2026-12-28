# Tic Tac Toe Web Service

Spring Boot web service for Tic Tac Toe rooms, moves and game history, stored in flat files.
Migrated from Java 8 / JAX-RS / Payara Micro to **Spring Boot 4.2 and Java 25**.

## How to run

Requires a JDK 25 with `JAVA_HOME` set. Windows PowerShell:

```
$env:JAVA_HOME = "$HOME\.jdks\ms-25.0.5.0.2"
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

If Maven fails with `PKIX path building failed`, let Java use the Windows certificate store:

```
$env:MAVEN_OPTS = "-Djavax.net.ssl.trustStoreType=Windows-ROOT"
```

| Item | URL |
|------|-----|
| Base URL | `http://localhost:8081/api/v1` |
| Actuator health | `http://localhost:8081/actuator/health` |
| Live lobby and board | `http://localhost:8081/` |

## Project structure

```
src/main/java/com/svi/spring/tictactoe/
├── TictactoeApplication
├── controller    GameController, HealthController, PlayerController, RoomController
├── service       interfaces, impl = business logic
├── repository    interfaces, impl = flat-file access
├── dto           request and response records (the only types the API shows)
├── mapper        entity <-> DTO
├── entity        Move, Room, RoomPlayer (stored data)
├── game          GameEngine (turns, win, draw)
├── websocket     events, RealtimePublisher (events -> STOMP)
├── validation    @ValidDateTime, FieldRules
├── util          DateUtils
├── exception     custom exceptions, GlobalExceptionHandler (@RestControllerAdvice)
├── enums         GameStatus, ResponseMessage, Symbol
└── config        CorsConfig, WebSocketConfig
```

Request flow: **controller → service → repository**. The controller validates and calls the service.
The service applies the rules and uses mappers. Only the repositories read and write files. Errors go
to `GlobalExceptionHandler`, the only class that turns an exception into an HTTP status.

## Configuration

Settings are in `src/main/resources/application.properties`. An environment variable overrides them.

| Property | Environment variable | Default |
|----------|----------------------|---------|
| `server.port` | `SERVER_PORT` | `8081` |
| `tictactoe.records.path` | `TICTACTOE_RECORDS_PATH` | `${user.home}/tictactoe-webservice/records` |
| `tictactoe.games.path` | `TICTACTOE_GAMES_PATH` | `${tictactoe.records.path}/games` |
| `tictactoe.players.path` | `TICTACTOE_PLAYERS_PATH` | `${tictactoe.records.path}/players` |
| `tictactoe.rooms.path` | `TICTACTOE_ROOMS_PATH` | `${tictactoe.records.path}/rooms` |
| `tictactoe.cors.allowed-origins` | `TICTACTOE_CORS_ALLOWED_ORIGINS` | `http://localhost:8080,http://127.0.0.1:5500` |

## Endpoints

| Method | Path | Purpose | Success |
|--------|------|---------|---------|
| GET | `/api/v1/health` | Health check | 200 |
| POST | `/api/v1/games/save` | Save one move | 200 |
| GET | `/api/v1/games/{gameid}` | Moves of a game by `datesave` (paged) | 200 |
| GET | `/api/v1/games/{gameid}/board` | Board, status, next turn, winner | 200 |
| GET | `/api/v1/players/{playerid}/games` | Games of a player (paged) | 200 |
| POST | `/api/v1/rooms` | Create a room, the creator is X | 201 |
| GET | `/api/v1/rooms` | Rooms, newest first (paged) | 200 |
| GET | `/api/v1/rooms/{roomcode}` | One room | 200 |
| POST | `/api/v1/rooms/{roomcode}/join` | Join as O | 200 |

Save a move:

```json
{
  "gameid": "e35f5f93-51f7-4854-af72-fccc6f13bb55",
  "playerid": "5a1c2f0e-8b7d-4c3a-9e6f-2d4b8a7c1e90",
  "playerName": "Player 1",
  "symbol": "X",
  "location": 4,
  "datesave": "2021-11-11 01:00:00"
}
```

Create or join a room: `{"playerid": "<uuid>", "playerName": "Player 1"}`. Use the returned `gameid`
to save the moves of the room.

### Pagination

Every list takes `page` (default 1) and `limit` (default 10), and always returns both with `total`:

```json
{ "list": [], "page": 1, "limit": 10, "total": 0, "msg": "Records found." }
```

### Errors

Every API error has the same body. `errors` gives the reasons and can be empty.

```json
{ "msg": "Record could not be saved.", "errors": ["The cell is already taken."] }
```

| Code | When |
|------|------|
| 400 | invalid field, body, `page` or `limit`; a move that breaks a game rule |
| 404 | no such game, player, room or URL; an id that is not a UUID |
| 405, 406, 415 | wrong method, `Accept` or `Content-Type` |
| 409 | the room is full, or the player is already in it |
| 500 | unexpected error, for example a file could not be written |

Requests from an origin that is not allowed get Spring's own 403 answer, which has no JSON body.

## Game rules

- X goes first, then the symbols alternate. One symbol belongs to one player for the whole game.
- A taken cell is refused, and so is any move after a win or a draw.
- In a room, only its two players can move, and only after both have joined.
- A `gameid` without a room is accepted too, so clients of the old service keep working.

## Files

UTF-8 text, only ever appended to.

One subfolder per record kind, so the folder alone tells a game file apart
from a player file or a room file — no need to open a file to know what it is.

| File | Line |
|------|------|
| `records/games/<gameid>.txt` | `gameid,playerid,playerName,symbol,location,datesave` |
| `records/players/<playerid>.txt` | `gameid` |
| `records/rooms/<roomcode>.txt` | `gameid,playerid,playerName,symbol,datejoined` (one line per player) |

A room code is the first 8 characters of its `gameid`. An id cannot be both a game and a player.
Saving a move and joining a room are `synchronized`, so simultaneous requests cannot take the same cell or seat.

## WebSocket (STOMP)

Connect to `ws://localhost:8081/ws` and subscribe:

| Topic | Message |
|-------|---------|
| `/topic/rooms` | a room that was created, joined or finished |
| `/topic/games/{gameid}` | the board after each move |

## Postman

Import `postman/tictactoe.postman_collection.json` and run it in order with the Collection Runner.
Change `baseUrl` and `serverUrl` if the port is different.
