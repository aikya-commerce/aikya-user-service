package com.aikya.userservice.exception;
import java.time.Instant;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
@RestControllerAdvice
public class GlobalExceptionHandler {
 private static final Logger log=LoggerFactory.getLogger(GlobalExceptionHandler.class);
 @ExceptionHandler(BaseException.class)
 public ResponseEntity<ErrorResponse> handleBusiness(BaseException ex,HttpServletRequest req){
  log.warn("Request rejected errorCode={}",ex.getErrorCode());
  return build(ex.getStatus(),ex.getErrorCode(),ex.getMessage(),req);
 }
 @ExceptionHandler(MethodArgumentNotValidException.class)
 public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex,HttpServletRequest req){
  String details=ex.getBindingResult().getFieldErrors().stream().map(this::fieldMessage).distinct().collect(Collectors.joining("; "));
  log.warn("Request validation failed");
  return build(HttpStatus.BAD_REQUEST,"VALIDATION_FAILED",details.isBlank()?"Request validation failed":details,req);
 }
 @ExceptionHandler(HttpMessageNotReadableException.class)
 public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex,HttpServletRequest req){
  log.warn("Request body could not be parsed");
  return build(HttpStatus.BAD_REQUEST,"INVALID_REQUEST_BODY","Request body is missing or malformed",req);
 }
 @ExceptionHandler(DataIntegrityViolationException.class)
 public ResponseEntity<ErrorResponse> handleConflict(DataIntegrityViolationException ex,HttpServletRequest req){
  log.warn("Database constraint rejected request");
  return build(HttpStatus.CONFLICT,"DATA_CONFLICT","The request conflicts with existing data",req);
 }
 @ExceptionHandler(Exception.class)
 public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex,HttpServletRequest req){
  log.error("Unhandled request failure path={}",req.getRequestURI(),ex);
  return build(HttpStatus.INTERNAL_SERVER_ERROR,"INTERNAL_SERVER_ERROR","An unexpected error occurred",req);
 }
 private String fieldMessage(FieldError error){return error.getField()+": "+error.getDefaultMessage();}
 private ResponseEntity<ErrorResponse> build(HttpStatus status,String code,String message,HttpServletRequest req){
  return ResponseEntity.status(status).body(new ErrorResponse(Instant.now(),status.value(),code,message,req.getRequestURI(),MDC.get("correlationId")));
 }
}
