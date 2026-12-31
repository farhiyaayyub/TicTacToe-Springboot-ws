package com.svi.spring.tictactoe.validation;

public final class FieldRules {
    public static final String UUID_REGEX =
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";
    public static final String SYMBOL_REGEX = "^[XO]$";
    public static final String PLAYER_NAME_REGEX = "^[^,\\r\\n]*$";
    public static final int PLAYER_NAME_MAX_LENGTH = 20;
    public static final int MIN_LOCATION = 0;
    public static final int MAX_LOCATION = 8;

    public static final String UUID_MESSAGE = "must be a UUID";
    public static final String PLAYER_NAME_MESSAGE = "must not contain a comma or line break";
    public static final String SYMBOL_MESSAGE = "must be X or O";
    public static final String DATE_TIME_MESSAGE = "must be a real date in the format yyyy-MM-dd HH:mm:ss";

    private FieldRules() {
    }
}