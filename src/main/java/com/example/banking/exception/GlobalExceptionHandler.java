package com.example.banking.exception;

import com.example.banking.dto.TransactionStatus;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Comparator;

@RestControllerAdvice
public class GlobalExceptionHandler {

    static final int CUSTOMER_NOT_FOUND_CODE = 401;

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<TransactionStatus> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .sorted(Comparator.comparing(FieldError::getField))
                .map(FieldError::getDefaultMessage)
                .findFirst()
                .orElse("Invalid request");
        return badRequest(message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<TransactionStatus> handleUnreadable(HttpMessageNotReadableException ex) {
        Throwable cause = ex.getMostSpecificCause();
        String message = cause instanceof IllegalArgumentException && cause.getMessage() != null
                && cause.getMessage().startsWith("Invalid account type")
                ? cause.getMessage()
                : "Malformed request body";
        return badRequest(message);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<TransactionStatus> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return badRequest("Invalid customer number");
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<TransactionStatus> handleNotFound(CustomerNotFoundException ex) {
        return ResponseEntity.status(CUSTOMER_NOT_FOUND_CODE)
                .body(new TransactionStatus(CUSTOMER_NOT_FOUND_CODE, ex.getMessage()));
    }

    private ResponseEntity<TransactionStatus> badRequest(String message) {
        return ResponseEntity.badRequest()
                .body(new TransactionStatus(HttpStatus.BAD_REQUEST.value(), message));
    }
}
