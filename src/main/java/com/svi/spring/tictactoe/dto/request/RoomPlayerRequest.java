package com.svi.spring.tictactoe.dto.request;

import com.svi.spring.tictactoe.validation.FieldRules;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** The player who creates or joins a room. */
public record RoomPlayerRequest(
        @NotNull @Pattern(regexp = FieldRules.UUID_REGEX, message = "must be a UUID")
        String playerid,

        @NotBlank
        @Size(max = FieldRules.PLAYER_NAME_MAX_LENGTH)
        @Pattern(regexp = FieldRules.PLAYER_NAME_REGEX, message = "must not contain a comma or line break")
        String playerName) {

    public RoomPlayerRequest {
        playerName = playerName == null ? null : playerName.trim();
    }
}
