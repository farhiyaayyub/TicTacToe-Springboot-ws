package com.svi.spring.tictactoe.game;

import java.util.Locale;

/** A room code is the first 8 characters of the room's gameid, so either one leads to the room. */
public final class RoomCodeUtils {
    private static final int CODE_LENGTH = 8;

    private RoomCodeUtils() {
    }

    public static String fromGameId(String gameId) {
        return normalize(gameId.substring(0, CODE_LENGTH));
    }

    public static String normalize(String roomCode) {
        return roomCode.toUpperCase(Locale.ROOT);
    }
}
