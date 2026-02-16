package com.drgtn.land_router.exception;

import com.drgtn.land_router.model.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.OffsetDateTime;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(NoPathException.class)
	public ResponseEntity<ErrorResponse> handleNoPath(
			NoPathException ex, HttpServletRequest request) {
		return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
	}

	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ErrorResponse> handleNotFound(
			NoResourceFoundException ex, HttpServletRequest request) {
		return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleGenericException(
			Exception ex, HttpServletRequest request) {
		log.error("Unexpected error on {}: {}", request.getRequestURI(), ex.getMessage(), ex);
		return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,
				"An unexpected error occurred", request);
	}

	private ResponseEntity<ErrorResponse> buildResponse(
			HttpStatus status, String message, HttpServletRequest request) {
		ErrorResponse error = new ErrorResponse();
		error.setTimestamp(OffsetDateTime.now());
		error.setStatus(status.value());
		error.setError(status.getReasonPhrase());
		error.setMessage(message);
		error.setPath(request.getRequestURI());
		return ResponseEntity.status(status).body(error);
	}
}
