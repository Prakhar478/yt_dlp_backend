package com.music.backend.exception;

import com.music.backend.dto.ApiErrorResponse;
import com.music.backend.service.YtDlpService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingParameter(
            MissingServletRequestParameterException exception,
            HttpServletRequest request
    ) {
        String message = "Required parameter '" + exception.getParameterName() + "' is missing";
        return ResponseEntity.badRequest().body(ApiErrorResponse.error(message, request.getRequestURI()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleBadRequest(IllegalArgumentException exception, HttpServletRequest request) {
        return ResponseEntity.badRequest().body(ApiErrorResponse.error(exception.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(YtDlpService.NoSearchResultsException.class)
    public ResponseEntity<ApiErrorResponse> handleNoSearchResults(
            YtDlpService.NoSearchResultsException exception,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiErrorResponse.error(exception.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(YtDlpService.YtDlpTimeoutException.class)
    public ResponseEntity<ApiErrorResponse> handleYtDlpTimeout(
            YtDlpService.YtDlpTimeoutException exception,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).body(ApiErrorResponse.error(exception.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(YtDlpService.YtDlpCommandException.class)
    public ResponseEntity<ApiErrorResponse> handleYtDlpCommand(
            YtDlpService.YtDlpCommandException exception,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(ApiErrorResponse.error(exception.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpectedError(Exception exception, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiErrorResponse.error("Unexpected server error", request.getRequestURI()));
    }
}
