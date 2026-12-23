package com.svi.spring.tictactoe.controller;

public final class ApiPaths {
    private static final String API_V1 = "/api/v1";

    public static final String ALL_API = API_V1 + "/**";
    public static final String HEALTH = API_V1 + "/health";
    public static final String GAMES = API_V1 + "/games";
    public static final String PLAYERS = API_V1 + "/players";
    public static final String ROOMS = API_V1 + "/rooms";

    public static final String SAVE = "/save";
    public static final String GAME_BY_ID = "/{gameid}";
    public static final String GAME_BOARD = "/{gameid}/board";
    public static final String PLAYER_GAMES = "/{playerid}/games";
    public static final String ROOM_BY_CODE = "/{roomcode:[0-9A-Fa-f]{8}}";
    public static final String ROOM_JOIN = ROOM_BY_CODE + "/join";

    private ApiPaths() {
    }
}
