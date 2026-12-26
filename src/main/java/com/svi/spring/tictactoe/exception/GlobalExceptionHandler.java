package com.svi.spring.tictactoe.exception;

import com.svi.spring.tictactoe.dto.response.ErrorResponse;
import com.svi.spring.tictactoe.enums.ResponseMessage;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;
import java.util.UUID;

/** Turns every error into the same body: {"msg": ..., "errors": [...]}. */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(RecordNotFoundException.class)
    public ResponseEntity<Object> handleRecordNotFound() {
        return build(HttpStatus.NOT_FOUND, ResponseMessage.RECORD_NOT_FOUND.getMessage(), List.of());
    }

    @ExceptionHandler(InvalidRecordException.class)
    public ResponseEntity<Object> handleInvalidRecord(InvalidRecordException exception) {
        return build(HttpStatus.BAD_REQUEST, ResponseMessage.RECORD_NOT_SAVED.getMessage(),
                List.of(exception.getMessage()));
    }

    @ExceptionHandler(RoomConflictException.class)
    public ResponseEntity<Object> handleRoomConflict(RoomConflictException exception) {
        return build(HttpStatus.CONFLICT, ResponseMessage.ROOM_NOT_JOINED.getMessage(),
                List.of(exception.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception exception) {
        logger.error("Unexpected exception", exception);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ResponseMessage.SERVER_ERROR.getMessage(), List.of());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers, HttpStatusCode status,
            WebRequest request) {
        List<String> errors = exception.getFieldErrors().stream()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .sorted()
                .toList();
        return build(status, ResponseMessage.RECORD_NOT_SAVED.getMessage(), errors);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception, HttpHeaders headers, HttpStatusCode status,
            WebRequest request) {
        return build(status, ResponseMessage.RECORD_NOT_SAVED.getMessage(),
                List.of(ResponseMessage.UNREADABLE_BODY.getMessage()));
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException exception, HttpHeaders headers, HttpStatusCode status,
            WebRequest request) {
        List<String> errors = exception.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> result.getMethodParameter().getParameterName()
                                + " " + error.getDefaultMessage()))
                .toList();
        return build(status, ResponseMessage.INVALID_REQUEST.getMessage(), errors);
    }

    /** An id that is not a UUID cannot name a record, so it is "not found" rather than "bad request". */
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (UUID.class.equals(exception.getRequiredType())) {
            return handleRecordNotFound();
        }
        return build(status, ResponseMessage.INVALID_REQUEST.getMessage(),
                List.of(exception.getPropertyName() + " " + ResponseMessage.NOT_A_NUMBER.getMessage()));
    }

    /** Every other Spring MVC error (unknown URL, wrong method, wrong media type) keeps its status. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (status.is5xxServerError()) {
            return handleUnexpected(exception);
        }
        HttpStatus httpStatus = HttpStatus.valueOf(status.value());
        String msg = switch (httpStatus) {
            case NOT_FOUND -> ResponseMessage.RECORD_NOT_FOUND.getMessage();
            case UNSUPPORTED_MEDIA_TYPE -> ResponseMessage.UNSUPPORTED_MEDIA_TYPE.getMessage();
            default -> httpStatus.getReasonPhrase();
        };
        return build(status, msg, List.of());
    }

    private ResponseEntity<Object> build(HttpStatusCode status, String msg, List<String> errors) {
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ErrorResponse(msg, errors));
    }
}
