package com.habib.sessionservice.controllers;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.habib.sessionservice.models.ErrorBody;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

// Every error has the same body: status, error, message.
@RestControllerAdvice
public class ErrorHandler {

    // The errors that our own code throws, for example 404, 409, 422 and 503.
    @ExceptionHandler
    public ResponseEntity<ErrorBody> handleKnownError(ResponseStatusException exception) {
        return answer(HttpStatus.valueOf(exception.getStatusCode().value()), exception.getReason());
    }

    // A field breaks a rule of the request class.
    @ExceptionHandler
    public ResponseEntity<ErrorBody> handleInvalidField(MethodArgumentNotValidException exception) {
        String message = exception.getFieldErrors().stream()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining(", "));
        return answer(HttpStatus.BAD_REQUEST, message);
    }

    // The body is not valid JSON, or a value is not one of the allowed values.
    @ExceptionHandler
    public ResponseEntity<ErrorBody> handleUnreadableBody(HttpMessageNotReadableException exception) {
        if (exception.getCause() instanceof InvalidFormatException wrongValue) {
            String field = wrongValue.getPath().get(0).getFieldName();
            return answer(HttpStatus.BAD_REQUEST, field + " cannot be " + wrongValue.getValue());
        }
        return answer(HttpStatus.BAD_REQUEST, "The body is not valid JSON");
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorBody> handleWrongAddress(Exception exception) {
        return answer(HttpStatus.BAD_REQUEST, "The id in the address is missing or is not a number");
    }

    private ResponseEntity<ErrorBody> answer(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(new ErrorBody(status.value(), status.getReasonPhrase(), message));
    }
}
