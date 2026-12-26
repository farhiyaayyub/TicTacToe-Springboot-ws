package com.svi.spring.tictactoe.enums;

public enum ResponseMessage {
    OK("OK"),
    RECORD_SAVED("Record saved."),
    RECORDS_FOUND("Records found."),
    ROOM_CREATED("Room created."),
    ROOM_JOINED("Room joined."),

    RECORD_NOT_SAVED("Record could not be saved."),
    RECORD_NOT_FOUND("Record not found."),
    INVALID_REQUEST("Invalid request."),
    ROOM_NOT_JOINED("Room could not be joined."),
    UNSUPPORTED_MEDIA_TYPE("Unsupported media type. Use application/json."),
    SERVER_ERROR("The server ran into an unexpected exception."),

    UNREADABLE_BODY("The request body is missing or is not valid JSON."),
    NOT_A_NUMBER("must be a whole number"),
    SAME_IDS("gameid and playerid must be different."),
    GAME_ID_IS_PLAYER("gameid is already used by a player."),
    PLAYER_ID_IS_GAME("playerid is already used by a game."),
    CELL_TAKEN("The cell is already taken."),
    NOT_YOUR_TURN("It is the other symbol's turn."),
    GAME_FINISHED("The game is already finished."),
    SYMBOL_MISMATCH("The symbol belongs to another player of this game."),
    ROOM_NOT_READY("The room is still waiting for a second player."),
    NOT_IN_ROOM("The player does not have this symbol in the room."),
    ROOM_FULL("The room is already full."),
    ALREADY_IN_ROOM("The player is already in the room.");

    private final String message;

    ResponseMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
