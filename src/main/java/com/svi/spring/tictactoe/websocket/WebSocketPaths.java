package com.svi.spring.tictactoe.websocket;

public final class WebSocketPaths {
    public static final String ENDPOINT = "/ws";
    public static final String BROKER = "/topic";
    public static final String LOBBY_TOPIC = BROKER + "/rooms";
    public static final String GAME_TOPIC_PREFIX = BROKER + "/games/";

    private WebSocketPaths() {
    }
}
