package dev.pedrovbb.controladorpagamentos.exception.handler;

import dev.pedrovbb.controladorpagamentos.exception.ClienteImportException;
import dev.pedrovbb.controladorpagamentos.exception.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ClienteImportException.class)
	public ResponseEntity<ErrorResponse> handleClientImportException(ClienteImportException ex) {
		ErrorResponse error = new ErrorResponse(ex.getMessage());
		return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
	}

//	@ExceptionHandler(Exception.class)
//	public ResponseEntity<ErrorResponse> handleGenericRuntimeException(RuntimeException ex) {
//		ErrorResponse error = new ErrorResponse(ex.getMessage());
//		return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
//	}
}