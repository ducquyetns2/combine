package com.ducquyet.combine.handler;

import com.ducquyet.combine.exception.DataNotFoundException;
import com.ducquyet.combine.exception.TokenNotValidException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@RestControllerAdvice
@Slf4j
public class CustomExceptionHandler {
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionResponse> handleException(Exception exp) {
        ExceptionResponse exceptionResponse = ExceptionResponse.builder()
                .time(LocalDateTime.now())
                .message(exp.getMessage())
                .errors(Arrays.stream(exp.getStackTrace()).map(StackTraceElement::toString).toList())
                .businessDescription("Internal errors")
                .build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(exceptionResponse);
    }

    @ExceptionHandler(LockedException.class)
    public ResponseEntity<ExceptionResponse> handleException(LockedException exp) {
        ExceptionResponse exceptionResponse = ExceptionResponse.builder()
                .time(LocalDateTime.now())
                .message(exp.getMessage())
                .businessDescription("Unauthorized")
                .build();
        return ResponseEntity.status(HttpStatus.LOCKED).body(exceptionResponse);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ExceptionResponse> handleException(DisabledException exp) {
        ExceptionResponse exceptionResponse = ExceptionResponse.builder()
                .time(LocalDateTime.now())
                .message(exp.getMessage())
                .businessDescription("No permission")
                .build();
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(exceptionResponse);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ExceptionResponse> handleException(BadCredentialsException exp) {
        ExceptionResponse exceptionResponse = ExceptionResponse.builder()
                .time(LocalDateTime.now())
                .message(exp.getMessage())
                .businessDescription("Username or Password incorrect")
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exceptionResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionResponse> handleException(MethodArgumentNotValidException exp) {
        List<String> errors = exp.getBindingResult().getAllErrors()
                .stream().map(DefaultMessageSourceResolvable::getDefaultMessage).toList();
        ExceptionResponse exceptionResponse = ExceptionResponse.builder()
                .time(LocalDateTime.now())
                .message(exp.getMessage())
                .businessDescription("Input invalid")
                .errors(errors)
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exceptionResponse);
    }

    @ExceptionHandler(DataNotFoundException.class)
    public ResponseEntity<ExceptionResponse> handleException(DataNotFoundException exp) {
        ExceptionResponse exceptionResponse = ExceptionResponse.builder()
                .time(LocalDateTime.now())
                .message(exp.getMessage())
                .businessDescription("Not exist")
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exceptionResponse);
    }

    @ExceptionHandler(TokenNotValidException.class)
    public ResponseEntity<ExceptionResponse> handleException(TokenNotValidException exp) {
        ExceptionResponse exceptionResponse = ExceptionResponse.builder()
                .time(LocalDateTime.now())
                .message(exp.getMessage())
                .businessDescription("Token not valid")
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exceptionResponse);
    }
}
