package org.example.mobileassignment.exception;

import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

@Getter
@Setter
public class ResponseException extends RuntimeException {

    private int code;
    private String message;
    private HttpStatus httpStatus;

    public ResponseException() {
        super();
        setHttpStatus(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public ResponseException(String message) {
        super(message);
        setCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
        setMessage(message);
    }

    public ResponseException(HttpStatus httpStatus) {
        super(httpStatus.getReasonPhrase());
        setHttpStatus(httpStatus);
    }

    public ResponseException(Throwable cause) {
        super(cause);
        setCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
        setMessage(message);
    }

}