package com.group.cover_hub.common.exception;

import com.group.cover_hub.common.exception.dto.ApiError;
import com.group.cover_hub.common.exception.dto.ErrorResponse;
import io.minio.errors.MinioException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler
        extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            ResourceNotFoundException e
    ) {
        return buildResponse(
                HttpStatus.NOT_FOUND,
                e.getField(),
                e.getCode(),
                e.getMessage()
        );
    }

    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleConflict(
            ResourceAlreadyExistsException e
    ) {
        return buildResponse(
                HttpStatus.CONFLICT,
                e.getField(),
                e.getCode(),
                e.getMessage()
        );
    }

    @ExceptionHandler(AuthenticationCredentialsNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationCredentialsNotFound(
            AuthenticationCredentialsNotFoundException e
    ) {
        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                null,
                "AUTHENTICATION_REQUIRED",
                e.getMessage()
        );
    }

    @ExceptionHandler(ResourceConflictException.class)
    public ResponseEntity<ErrorResponse> handleResourceConflict(
            ResourceConflictException e
    ) {
        return buildResponse(
                HttpStatus.CONFLICT,
                null,
                e.getCode(),
                e.getMessage()
        );
    }

    @ExceptionHandler(InvalidArgumentException.class)
    public ResponseEntity<ErrorResponse> handleInvalidArgument(
            InvalidArgumentException e
    ) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                e.getField(),
                e.getCode(),
                e.getMessage()
        );
    }

    @ExceptionHandler(StorageException.class)
    public ResponseEntity<ErrorResponse> handleStorageException(
            StorageException e
    ) {
        log.error("Storage error: {}", e.getCode(), e);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                null,
                e.getCode(),
                e.getMessage()
        );
    }

    @ExceptionHandler(UnsupportedMediaTypeException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(
            UnsupportedMediaTypeException e
    ) {
        return buildResponse(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "file",
                "UNSUPPORTED_MEDIA_TYPE",
                e.getMessage()
        );
    }

    @ExceptionHandler(ExternalServiceException.class)
    public ResponseEntity<ErrorResponse> handleExternalService(
            ExternalServiceException e
    ) {
        log.warn(
                "External service error: {}",
                e.getCode(),
                e
        );

        return buildResponse(
                e.getStatus(),
                null,
                e.getCode(),
                e.getMessage()
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException e
    ) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                null,
                "INVALID_ARGUMENT",
                e.getMessage()
        );
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(
            AuthenticationException e
    ) {
        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                null,
                "AUTHENTICATION_FAILED",
                "Не удалось выполнить аутентификацию"
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException e
    ) {
        return buildResponse(
                HttpStatus.FORBIDDEN,
                null,
                "ACCESS_DENIED",
                "Недостаточно прав для выполнения операции"
        );
    }

    @ExceptionHandler(TaskRejectedException.class)
    public ResponseEntity<ErrorResponse> handleTaskRejected(
            TaskRejectedException e
    ) {
        return buildResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                null,
                "PROCESSING_QUEUE_FULL",
                "Сервис обработки перегружен. Попробуйте позже"
        );
    }

    @ExceptionHandler(MinioException.class)
    public ResponseEntity<ErrorResponse> handleMinioException(
            MinioException e
    ) {
        log.error("Ошибка взаимодействия с MinIO", e);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                null,
                "STORAGE_ERROR",
                "Ошибка файлового хранилища"
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException e
    ) {
        return buildResponse(
                HttpStatus.CONFLICT,
                null,
                "DATA_CONFLICT",
                "Операция нарушает ограничение целостности данных"
        );
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleInternalServerError(
            RuntimeException e
    ) {
        log.error("Необработанное исключение", e);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                null,
                "INTERNAL_SERVER_ERROR",
                "Внутренняя ошибка сервера"
        );
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorized(
            UnauthorizedException e
    ){
        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                null,
                e.getCode(),
                e.getMessage()
        );
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        List<ApiError> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new ApiError(
                        error.getField(),
                        error.getCode(),
                        error.getDefaultMessage()
                ))
                .toList();

        return new ResponseEntity<>(
                new ErrorResponse(status.value(), errors), headers, status
        );
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        ApiError error = new ApiError(
                null,
                "INVALID_REQUEST_BODY",
                "Некорректный формат тела запроса"
        );

        return new ResponseEntity<>(
                new ErrorResponse(status.value(), List.of(error)), headers, status
        );
    }

    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String field,
            String code,
            String message
    ) {
        ApiError error = new ApiError(
                field,
                code,
                message
        );

        ErrorResponse response = new ErrorResponse(
                status.value(),
                List.of(error)
        );

        return ResponseEntity
                .status(status)
                .body(response);
    }
}
