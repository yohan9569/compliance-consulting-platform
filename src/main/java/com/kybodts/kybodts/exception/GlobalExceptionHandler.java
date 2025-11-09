/*
 * 참고: 이 클래스는 프로젝트 전반의 예외를 처리하기 위해 팀 공용으로 작성된 Exception Handler 입니다.
 * 체계적인 예외 관리를 위해 CustomException, Validation, 기타 서버 오류 등을 모두 이곳에서 처리합니다.
 */
package com.kybodts.kybodts.exception;

import com.kybodts.kybodts.dto.standard.ResponseDto;
import com.kybodts.kybodts.dto.standard.ResponseErrorDto;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private String createTraceId() {
        return UUID.randomUUID()
                .toString();
    }

    private ResponseEntity<ResponseDto<Map<String, String>>> buildErrorResponse(HttpStatus status, String message,
            String traceId) {
        return ResponseEntity
                .status(status)
                .body(ResponseDto.error(HttpStatus.BAD_REQUEST, message, Map.of("traceId", traceId)));
    }

    private ResponseEntity<ResponseErrorDto<Map<String, String>>> buildCustomErrorResponse(ErrorCode errorCode,
            String traceId) {
        Map<String, String> data = traceId != null ? Map.of("traceId", traceId) : null;
        return ResponseEntity
                .status(errorCode.getStatus())
                .body(ResponseErrorDto.of(errorCode.getCustomCode(), errorCode.getMessage(), data));
    }

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ResponseErrorDto<Map<String, String>>> handleCustomException(CustomException ex) {
        String traceId = createTraceId();
        ErrorCode code = ex.getErrorCode();

        log.warn("[CUSTOM ERROR] traceId={} | {}: {}", traceId, ex.getClass()
                .getSimpleName(), ex.getMessage());
        return buildCustomErrorResponse(code, traceId);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ResponseDto<?>> handleAccessDenied(AccessDeniedException ex) {
        String traceId = createTraceId();
        log.warn("[ACCESS DENIED ERROR] traceId={} | {}", traceId, ex.getMessage());
        return ResponseEntity
                .status(403)
                .body(new ResponseDto<>(HttpStatus.FORBIDDEN, "권한이 없습니다.", null));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseDto<Map<String, String>>> handleValidationException(
            MethodArgumentNotValidException ex) {
        String traceId = createTraceId();
        String errorMessage = Objects.requireNonNull(ex.getBindingResult()
                        .getFieldError())
                .getDefaultMessage();

        log.warn("[VALIDATION ERROR] traceId={} | {}", traceId, errorMessage);
        return buildErrorResponse(HttpStatus.BAD_REQUEST, errorMessage, traceId);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ResponseDto<Map<String, String>>> handleEntityNotFound(EntityNotFoundException ex) {
        String traceId = createTraceId();
        log.warn("[NOT FOUND] traceId={} | {}", traceId, ex.getMessage());
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage(), traceId);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ResponseErrorDto<Map<String, String>>> handleMaxSizeException(
            MaxUploadSizeExceededException ex) {
        String traceId = createTraceId();

        ErrorCode code = ErrorCode.MAX_UPLOAD_SIZE_EXCEEDED;
        log.warn("[MAX UPLOAD SIZE ERROR] traceId={} | {}: {}", traceId, ex.getClass()
                .getSimpleName(), ex.getMessage(), ex);

        return buildCustomErrorResponse(code, traceId);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ResponseErrorDto<Map<String, String>>> handleConstraintViolationException(
            ConstraintViolationException ex) {
        String traceId = createTraceId();

        ErrorCode code = ErrorCode.UNSUPPORTED_FILE_EXTENSION;
        log.warn("[CONSTRAINT VIOLATION EXCEPTION] traceId={} | {}: {}", traceId, ex.getClass()
                .getSimpleName(), ex.getMessage(), ex);

        return buildCustomErrorResponse(code, traceId);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseDto<Map<String, String>>> handleException(Exception ex) {
        String traceId = createTraceId();
        log.error("[UNEXPECTED ERROR] traceId={} | {}: {}", traceId, ex.getClass()
                .getSimpleName(), ex.getMessage(), ex);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다.", traceId);
    }
}
