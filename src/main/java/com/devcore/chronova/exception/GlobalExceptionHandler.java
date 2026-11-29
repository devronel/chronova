package com.devcore.chronova.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.validation.ValidationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);


  // --- Handles @Valid failures (e.g. missing firstName, invalid email) ---
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException ex) {
      
    Map<String, String> fieldErrors = new HashMap<>();
    for (ObjectError error : ex.getBindingResult().getAllErrors()) {
      if(error instanceof FieldError fieldError){
        fieldErrors.put(fieldError.getField(), error.getDefaultMessage());
      }else{
        fieldErrors.put(error.getObjectName(), error.getDefaultMessage());
      }
    }

    Map<String, Object> body = new HashMap<>();
    body.put("timestamp", LocalDateTime.now());
    body.put("status", HttpStatus.UNPROCESSABLE_CONTENT.value());
    body.put("message", "validation_error");
    body.put("errors", fieldErrors);

    return ResponseEntity.unprocessableContent().body(body);
  }


  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<Map<String, Object>> handleResourceNotFound(Exception ex) {
    
    log.warn("Resource not found", ex);
    
    Map<String, Object> body = new HashMap<>();
    body.put("timestamp", LocalDateTime.now());
    body.put("status", HttpStatus.NOT_FOUND.value());
    body.put("message", ex.getMessage());

    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
  }


  @ExceptionHandler(IdempotencyConflictException.class)
  public ResponseEntity<Map<String, Object>> handleIdempotencyConflict(Exception ex) {
    
    log.warn("idempotency_conflict", ex);
    
    Map<String, Object> body = new HashMap<>();
    body.put("timestamp", LocalDateTime.now());
    body.put("status", HttpStatus.CONFLICT.value());
    body.put("message", ex.getMessage());

    return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
  }


  @ExceptionHandler(FieldValidationException.class)
  public ResponseEntity<Map<String, Object>> handleFieldValidation(FieldValidationException ex) {

    Map<String, String> fieldErrors = new HashMap<>();
    
    fieldErrors.put(ex.getField(), ex.getMessage());

    Map<String, Object> body = new HashMap<>();
    body.put("timestamp", LocalDateTime.now());
    body.put("status", HttpStatus.UNPROCESSABLE_CONTENT.value());
    body.put("message", "Validation failed");
    body.put("errors", fieldErrors);

    return ResponseEntity.unprocessableContent().body(body);
  }


  @ExceptionHandler(ValidationException.class)
  public ResponseEntity<Map<String, Object>> handleFieldValidation(ValidationException ex) {

    Map<String, Object> body = new HashMap<>();
    body.put("timestamp", LocalDateTime.now());
    body.put("status", HttpStatus.UNPROCESSABLE_CONTENT.value());
    body.put("message", ex.getMessage());

    return ResponseEntity.unprocessableContent().body(body);
  }


  @ExceptionHandler(PaymentNotPayableException.class)
  public ResponseEntity<Map<String, Object>> handleNotPayable(PaymentNotPayableException ex) {

    log.warn("payment_not_payable", ex);

    Map<String, Object> body = new HashMap<>();
    body.put("timestamp", LocalDateTime.now());
    body.put("status", HttpStatus.CONFLICT.value());
    body.put("type", "payment_not_payable");
    body.put("message", ex.getMessage());

    return ResponseEntity.status(HttpStatus.CONFLICT) .body(body);
  }


  @ExceptionHandler(PaymentExpiredException.class)
  public ResponseEntity<Map<String, Object>> handlePaymentExpired(PaymentExpiredException ex) {

    log.warn("payment_expired", ex);

    Map<String, Object> body = new HashMap<>();
    body.put("timestamp", LocalDateTime.now());
    body.put("status", HttpStatus.GONE.value());
    body.put("type", "payment_expired");
    body.put("message", ex.getMessage());

    return ResponseEntity.status(HttpStatus.GONE).body(body);
  }

}
