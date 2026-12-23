package com.svi.spring.tictactoe.exception;

import com.svi.spring.tictactoe.enums.ResponseMessage;

public class RoomConflictException extends RuntimeException {

    public RoomConflictException(ResponseMessage reason) {
        super(reason.getMessage());
    }
}
