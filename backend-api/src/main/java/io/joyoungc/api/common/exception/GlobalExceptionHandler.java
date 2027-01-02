package io.joyoungc.api.common.exception;

import io.joyoungc.application.exception.ApplicationException;
import io.joyoungc.domain.constant.ErrorCode;
import io.joyoungc.domain.enums.CommonError;
import io.joyoungc.domain.enums.ErrorType;
import io.joyoungc.domain.model.common.CommonResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.validation.ConstraintViolationException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CommonResponse> handleValidationException(MethodArgumentNotValidException e) {
        log.warn("Validation error occurred: {}", e.getMessage());

        String errorMessage = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse(CommonError.VALIDATION_FAILED.getMessage());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(CommonResponse.of(CommonError.VALIDATION_FAILED, errorMessage));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<CommonResponse> handleConstraintViolationException(ConstraintViolationException e) {
        log.warn("Constraint violation occurred: {}", e.getMessage());
        return toResponse(CommonError.VALIDATION_FAILED);
    }

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<CommonResponse> handleApplicationException(ApplicationException e) {
        ErrorCode errorCode = e.getErrorCode();
        if (errorCode.getType() == ErrorType.INTERNAL) {
            log.error("ApplicationException occurred: {}", e.getMessage(), e);
        } else {
            log.warn("ApplicationException occurred: {}", e.getMessage());
        }
        return toResponse(errorCode);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<CommonResponse> handleUnreadableRequestException(Exception e) {
        log.warn("Unreadable request: {}", e.getMessage());
        return toResponse(CommonError.INVALID_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<CommonResponse> handleException(Exception e) {
        // 없는 URL(404), 지원하지 않는 메서드(405) 등 Spring MVC가 상태 코드를 정한 클라이언트 오류
        if (e instanceof ErrorResponse errorResponse && errorResponse.getStatusCode().is4xxClientError()) {
            HttpStatusCode status = errorResponse.getStatusCode();
            log.warn("Client error occurred: {} {}", status, e.getMessage());
            return ResponseEntity
                    .status(status)
                    .headers(errorResponse.getHeaders())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(CommonResponse.of(toClientError(status)));
        }

        log.error("Unexpected exception occurred: {}", e.getMessage(), e);
        return toResponse(CommonError.INTERNAL_SERVER_ERROR);
    }

    private ErrorCode toClientError(HttpStatusCode status) {
        return switch (status.value()) {
            case 404 -> CommonError.ENDPOINT_NOT_FOUND;
            case 405 -> CommonError.METHOD_NOT_ALLOWED;
            case 415 -> CommonError.UNSUPPORTED_MEDIA_TYPE;
            default -> CommonError.INVALID_REQUEST;
        };
    }

    private ResponseEntity<CommonResponse> toResponse(ErrorCode errorCode) {
        HttpStatus status = switch (errorCode.getType()) {
            case INVALID_REQUEST -> HttpStatus.BAD_REQUEST;
            case UNAUTHENTICATED -> HttpStatus.UNAUTHORIZED;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case INTERNAL -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
        // 형식을 지정하지 않으면 JSON을 받지 않는 요청의 오류가 빈 500 응답으로 바뀐다
        return ResponseEntity
                .status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(CommonResponse.of(errorCode));
    }
}
