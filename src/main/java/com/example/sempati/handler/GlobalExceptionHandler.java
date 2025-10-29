package com.example.sempati.handler;

import com.example.sempati.enums.StatusCodeEnum;
import com.example.sempati.exception.*;
import com.example.sempati.model.RootEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.net.Inet4Address;
import java.net.UnknownHostException;
import java.util.*;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BaseException.class)
    public ResponseEntity<RootEntity<?>> handleBaseException(BaseException ex, WebRequest webRequest) {
        ApiError<String> apiError = createApiError(ex.getMessage(), webRequest, StatusCodeEnum.BAD_REQUEST);
        return ResponseEntity.badRequest().body(RootEntity.error(apiError));
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<RootEntity<?>> handleUserNotFoundException(UserNotFoundException ex, WebRequest webRequest) {
        ApiError<String> apiError = createApiError(ex.getMessage(), webRequest, StatusCodeEnum.NOT_FOUND);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(RootEntity.error(apiError));
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<RootEntity<?>> handleUserAlreadyExistsException(UserAlreadyExistsException ex, WebRequest webRequest) {
        ApiError<String> apiError = createApiError(ex.getMessage(), webRequest, StatusCodeEnum.BAD_REQUEST);
        return ResponseEntity.badRequest().body(RootEntity.error(apiError));
    }

    @ExceptionHandler(PetNotFoundException.class)
    public ResponseEntity<RootEntity<?>> handlePetNotFoundException(PetNotFoundException ex, WebRequest webRequest) {
        ApiError<String> apiError = createApiError(ex.getMessage(), webRequest, StatusCodeEnum.NOT_FOUND);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(RootEntity.error(apiError));
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<RootEntity<?>> handleUnauthorizedException(UnauthorizedException ex, WebRequest webRequest) {
        ApiError<String> apiError = createApiError(ex.getMessage(), webRequest, StatusCodeEnum.UNAUTHORIZED_ERROR);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(RootEntity.error(apiError));
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<RootEntity<?>> handleForbiddenException(ForbiddenException ex, WebRequest webRequest) {
        ApiError<String> apiError = createApiError(ex.getMessage(), webRequest, StatusCodeEnum.FORBIDDEN_ERROR);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(RootEntity.error(apiError));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<RootEntity<?>> handleRuntimeException(RuntimeException ex, WebRequest webRequest) {
        ApiError<String> apiError = createApiError("Beklenmeyen bir hata oluştu: " + ex.getMessage(), webRequest, StatusCodeEnum.INTERNAL_SERVER);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(RootEntity.error(apiError));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RootEntity<?>> handleValidationException(MethodArgumentNotValidException ex, WebRequest webRequest) {
        Map<String, List<String>> map = new HashMap<>();

        for (ObjectError objectError : ex.getBindingResult().getAllErrors()) {
            String fieldName = ((FieldError) objectError).getField();
            map.computeIfAbsent(fieldName, k -> new ArrayList<>()).add(objectError.getDefaultMessage());
        }

        ApiError<Map<String, List<String>>> apiError = createApiError(map, webRequest, StatusCodeEnum.BAD_REQUEST);
        return ResponseEntity.badRequest().body(RootEntity.error(apiError));
    }

    private <T> ApiError<T> createApiError(T message, WebRequest webRequest, StatusCodeEnum statusCode) {
        ApiError<T> apiError = new ApiError<>();
        Exception<T> exceptionDetail = new Exception<>();

        apiError.setCode(statusCode.getCode());
        exceptionDetail.setHostName(getHostName());
        exceptionDetail.setMessage(message);
        exceptionDetail.setCreateTime(new Date());
        exceptionDetail.setPath(webRequest.getDescription(false).substring(4));

        apiError.setException(exceptionDetail);

        return apiError;
    }

    private String getHostName() {
        try {
            return Inet4Address.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return "unknown";
        }
    }
}