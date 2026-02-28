package org.example.mobileassignment.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.mobileassignment.dto.response.GeneralResponse;
import org.example.mobileassignment.exception.ResponseException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler({IllegalArgumentException.class})
    public ResponseEntity<GeneralResponse<?>> handleIllegalArgumentException(Exception e) {
        log.error("[handleIllegalArgumentException] - error : ", e);
        return ResponseEntity.ok(GeneralResponse.fromHttpStatus(HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class})
    public ResponseEntity<GeneralResponse<?>> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        log.error("[handleMethodArgumentNotValidException] - error : ", e);
        String errMsg = e.getBindingResult().getAllErrors().getFirst().getDefaultMessage();
        return ResponseEntity.ok(GeneralResponse.error(HttpStatus.BAD_REQUEST.value(), errMsg));
    }

    @ExceptionHandler({ResponseException.class})
    public ResponseEntity<GeneralResponse<?>> handleResponseException(ResponseException e) {
        log.error("[handleResponseException] - error : ", e);
        GeneralResponse<?> response = GeneralResponse.fromHttpStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        if (e.getHttpStatus() != null) {
            response = GeneralResponse.fromHttpStatus(e.getHttpStatus());
        } else {
            if (e.getCode() != 0) {
                response.setCode(e.getCode());
            }
            if (e.getMessage() != null) {
                response.setMsg(e.getMessage());
            }
        }
        return ResponseEntity.ok(response);
    }

    @ExceptionHandler({Exception.class, Throwable.class})
    public ResponseEntity<GeneralResponse<?>> handleException(Exception e) {
        log.error("[handleException] - error : ", e);
        return ResponseEntity.ok(GeneralResponse.error());
    }

}
