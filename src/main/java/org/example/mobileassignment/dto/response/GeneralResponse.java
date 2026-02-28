package org.example.mobileassignment.dto.response;

import lombok.Data;
import org.springframework.http.HttpStatus;

@Data
public class GeneralResponse<T> {
    private int code;
    private boolean error;
    private String msg;
    private T data;

    public GeneralResponse(int code, boolean error, String msg, T data) {
        this.code = code;
        this.error = error;
        this.msg = msg;
        this.data = data;
    }

    public static GeneralResponse<?> success() {
        return success(null);
    }

    public static <T> GeneralResponse<T> success(String msg) {
        return success(msg, null);
    }
    public static <T> GeneralResponse<T> success(T data) {
        return success(HttpStatus.OK.getReasonPhrase(), data);
    }

    public static <T> GeneralResponse<T> success(String msg, T data) {
        return success(HttpStatus.OK.value(), msg, data);
    }

    public static <T> GeneralResponse<T> success(int code, String msg, T data) {
        return new GeneralResponse<>(code, false, msg, data);
    }

    public static GeneralResponse<?> error() {
        return new GeneralResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.value(), true, HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(), null);
    }

    public static GeneralResponse<?> error(int code, String msg) {
        return new GeneralResponse<>(code, true, msg, null);
    }

    public static GeneralResponse<?> fromHttpStatus(HttpStatus httpStatus) {
        boolean error = httpStatus.value() > 300;
        return new GeneralResponse<>(httpStatus.value(), error, httpStatus.getReasonPhrase(), null);
    }

}
