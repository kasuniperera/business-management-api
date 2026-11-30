package com.businessmanagement.exception;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger logger =
	        LoggerFactory.getLogger(GlobalExceptionHandler.class);
	 @ExceptionHandler(MethodArgumentNotValidException.class)
	    public ResponseEntity<Map<String, String>> handleValidationExceptions(
	            MethodArgumentNotValidException ex) {

		 logger.warn("Validation failed for customer request");
	        Map<String, String> errors = new HashMap<>();

	        ex.getBindingResult().getFieldErrors().forEach(error ->
	                errors.put(error.getField(), error.getDefaultMessage())
	        );

	        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
	    }
	 
	 @ExceptionHandler(DuplicateEmailException.class)
	 public ResponseEntity<Map<String, String>> handleDuplicateEmail(
	         DuplicateEmailException ex) {
		 logger.warn("Duplicate email error: {}", ex.getMessage());
	     Map<String, String> error = new HashMap<>();
	     error.put("message", ex.getMessage());

	     return new ResponseEntity<>(error, HttpStatus.CONFLICT);
	 }
	 
	 @ExceptionHandler(DuplicatePhoneException.class)
	 public ResponseEntity<Map<String, String>> handleDuplicatePhone(
	         DuplicatePhoneException ex) {
		 logger.warn("Duplicate phone error: {}", ex.getMessage());
	     Map<String, String> error = new HashMap<>();
	     error.put("message", ex.getMessage());

	     return new ResponseEntity<>(error, HttpStatus.CONFLICT);
	 }
	 
	 @ExceptionHandler(Exception.class)
	 public ResponseEntity<Map<String, String>> handleGeneralException(
	         Exception ex) {

	     logger.error("An unexpected error occurred", ex);

	     Map<String, String> error = new HashMap<>();
	     error.put("message", "An unexpected error occurred");

	     return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
	 }
	 
	 @ExceptionHandler(CustomerNotFoundException.class)
	 public ResponseEntity<Map<String, String>> handleCustomerNotFound(
	         CustomerNotFoundException ex) {

	     logger.warn("Customer not found: {}", ex.getMessage());

	     Map<String, String> error = new HashMap<>();
	     error.put("message", ex.getMessage());

	     return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
	 }
}
