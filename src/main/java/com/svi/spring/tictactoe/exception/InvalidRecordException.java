package com.svi.spring.tictactoe.exception;

import com.svi.spring.tictactoe.enums.ResponseMessage;

public class InvalidRecordException extends RuntimeException {

    public InvalidRecordException(ResponseMessage reason) {
        super(reason.getMessage());
    }
}
