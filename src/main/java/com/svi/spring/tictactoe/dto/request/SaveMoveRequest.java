package com.svi.spring.tictactoe.dto.request;

import com.svi.spring.tictactoe.validation.FieldRules;
import com.svi.spring.tictactoe.validation.ValidDateTime;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SaveMoveRequest(
        @NotNull @Pattern(regexp = FieldRules.UUID_REGEX, message = FieldRules.UUID_MESSAGE)
        String gameid,

        @NotNull @Pattern(regexp = FieldRules.UUID_REGEX, message = FieldRules.UUID_MESSAGE)
        String playerid,

        @NotBlank
        @Size(max = FieldRules.PLAYER_NAME_MAX_LENGTH)
        @Pattern(regexp = FieldRules.PLAYER_NAME_REGEX, message = FieldRules.PLAYER_NAME_MESSAGE)
        String playerName,

        @NotNull @Pattern(regexp = FieldRules.SYMBOL_REGEX, message = FieldRules.SYMBOL_MESSAGE)
        String symbol,

        @NotNull @Min(FieldRules.MIN_LOCATION) @Max(FieldRules.MAX_LOCATION)
        Integer location,

        @NotNull @ValidDateTime
        String datesave) {

    public SaveMoveRequest {
        playerName = playerName == null ? null : playerName.trim();
    }
}