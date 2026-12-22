package com.mb.blog_application.exception;

import com.mb.blog_application.controller.PostController;
import com.mb.blog_application.dto.ResponseDTO;
import com.mb.blog_application.security.SecurityUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.NoSuchElementException;

@RestControllerAdvice(assignableTypes = PostController.class)
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ResponseDTO<Void>> handleAccessDenied(AccessDeniedException ex) {
        HttpStatus status = SecurityUtils.isLoggedIn() ? HttpStatus.FORBIDDEN : HttpStatus.UNAUTHORIZED;
        return ResponseEntity.status(status)
                .body(ResponseDTO.fail("Access denied", status.getReasonPhrase()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ResponseDTO<Void>> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ResponseDTO.fail("Resource not found", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseDTO<Void>> handleOther(Exception ex) {
        logger.error("Unhandled error", ex);
        return ResponseEntity.internalServerError()
                .body(ResponseDTO.fail("Something went wrong", "Internal Server Error"));
    }

    // Wraps Spring's own errors (bad JSON, wrong parameter type etc.) in the same format
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode status, WebRequest request) {
        HttpStatus httpStatus = HttpStatus.valueOf(status.value());
        return ResponseEntity.status(status)
                .headers(headers)
                .body(ResponseDTO.fail("Request failed", httpStatus.getReasonPhrase()));
    }
}