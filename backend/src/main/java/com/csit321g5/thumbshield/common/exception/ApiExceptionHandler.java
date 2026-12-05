package com.csit321g5.thumbshield.common.exception;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.http.*; import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*; import java.util.*;
@RestControllerAdvice public class ApiExceptionHandler {
 @ExceptionHandler(MethodArgumentNotValidException.class)
 public ResponseEntity<Map<String,Object>> validation(MethodArgumentNotValidException ex){
  Map<String,String> errors=new LinkedHashMap<>();
  ex.getBindingResult().getFieldErrors().forEach(e->errors.put(e.getField(),e.getDefaultMessage()));
  return ResponseEntity.badRequest().body(Map.of("message","Validation failed","errors",errors));
 }
 @ExceptionHandler(DataIntegrityViolationException.class)
 public ResponseEntity<Map<String,String>> conflict(DataIntegrityViolationException ex){
  return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","Database constraint violation: check unique values and referenced IDs."));
 }
 @ExceptionHandler(ApiException.class)
 public ResponseEntity<Map<String,String>> api(ApiException ex){
  return ResponseEntity.status(ex.getStatus()).body(Map.of("message",ex.getMessage()));
 }
 @ExceptionHandler(HttpMessageNotReadableException.class)
 public ResponseEntity<Map<String,String>> unreadable(HttpMessageNotReadableException ex){
  return ResponseEntity.badRequest().body(Map.of("message","Request body is missing or is not valid JSON."));
 }
 @ExceptionHandler(MaxUploadSizeExceededException.class)
 public ResponseEntity<Map<String,String>> tooLarge(MaxUploadSizeExceededException ex){
  return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(Map.of("message","That file is too large (maximum 10 MB)."));
 }
 @ExceptionHandler(MissingServletRequestPartException.class)
 public ResponseEntity<Map<String,String>> missingPart(MissingServletRequestPartException ex){
  return ResponseEntity.badRequest().body(Map.of("message","Choose a PDF file to upload."));
 }
}
