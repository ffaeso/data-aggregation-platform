package com.fd.backend.exception;

import com.fd.backend.dto.general.ErrorResponseDto;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

  @ExceptionHandler({Exception.class})
  public ResponseEntity<ErrorResponseDto> handleGlobalException(
      Exception exception, WebRequest request) {
    log.error("Unexpected error occurred: {}", exception.getMessage(), exception);

    ErrorResponseDto errorResponseDto =
        new ErrorResponseDto(
            request.getDescription(false),
            HttpStatus.INTERNAL_SERVER_ERROR.toString(),
            exception.getMessage(),
            LocalDateTime.now());

    return new ResponseEntity<>(errorResponseDto, HttpStatus.INTERNAL_SERVER_ERROR);
  }

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponseDto> handleResourceNotFoundException(
      ResourceNotFoundException exception, WebRequest request) {
    log.warn("Resource not found: {}", exception.getMessage());

    ErrorResponseDto errorResponseDto =
        new ErrorResponseDto(
            request.getDescription(false),
            HttpStatus.NOT_FOUND.toString(),
            exception.getMessage(),
            LocalDateTime.now());

    return new ResponseEntity<>(errorResponseDto, HttpStatus.NOT_FOUND);
  }

  @ExceptionHandler(ResourceAlreadyExistsException.class)
  public ResponseEntity<ErrorResponseDto> handleResourceAlreadyExistsException(
      ResourceAlreadyExistsException exception, WebRequest request) {
    log.warn("Resource already exists: {}", exception.getMessage());

    ErrorResponseDto errorResponseDto =
        new ErrorResponseDto(
            request.getDescription(false),
            HttpStatus.CONFLICT.toString(),
            exception.getMessage(),
            LocalDateTime.now());

    return new ResponseEntity<>(errorResponseDto, HttpStatus.CONFLICT);
  }

  @ExceptionHandler(PdfProcessingException.class)
  public ResponseEntity<ErrorResponseDto> handlePdfProcessingException(
      PdfProcessingException exception, WebRequest request) {
    log.error("PDF processing failed: {}", exception.getMessage());

    ErrorResponseDto errorResponseDto =
        new ErrorResponseDto(
            request.getDescription(false),
            HttpStatus.BAD_REQUEST.toString(),
            exception.getMessage(),
            LocalDateTime.now());

    return new ResponseEntity<>(errorResponseDto, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(EmailProcessingException.class)
  public ResponseEntity<ErrorResponseDto> handleEmailProcessingException(
      EmailProcessingException exception, WebRequest request) {
    log.error("Email processing failed: {}", exception.getMessage());

    ErrorResponseDto errorResponseDto =
        new ErrorResponseDto(
            request.getDescription(false),
            HttpStatus.INTERNAL_SERVER_ERROR.toString(),
            exception.getMessage(),
            LocalDateTime.now());

    return new ResponseEntity<>(errorResponseDto, HttpStatus.INTERNAL_SERVER_ERROR);
  }

  @ExceptionHandler(IOException.class)
  public ResponseEntity<ErrorResponseDto> handleIOException(
      IOException exception, WebRequest request) {
    log.error("IO error occurred: {}", exception.getMessage(), exception);

    ErrorResponseDto errorResponseDto =
        new ErrorResponseDto(
            request.getDescription(false),
            HttpStatus.INTERNAL_SERVER_ERROR.toString(),
            "File processing error: " + exception.getMessage(),
            LocalDateTime.now());

    return new ResponseEntity<>(errorResponseDto, HttpStatus.INTERNAL_SERVER_ERROR);
  }

  /**
   * Handles validation errors for request body fields annotated with validation constraints
   * (e.g., @NotNull, @Size, @Email).
   *
   * <p>This method is triggered when Spring's validation fails on controller method arguments
   * annotated with @Valid or @Validated.
   *
   * <p>Example: If a DTO has {@code @NotNull String name}, and null is passed, this handler catches
   * it and returns a map like: {"name": "must not be null"}
   *
   * @param ex The exception containing all validation errors
   * @param headers HTTP headers (unused but required by override)
   * @param status HTTP status code (unused but required by override)
   * @param request The web request context
   * @return ResponseEntity with a map of field names to error messages, with 400 BAD_REQUEST status
   */
  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    Map<String, String> validationErrors = new HashMap<>();
    List<ObjectError> validationErrorList = ex.getBindingResult().getAllErrors();

    validationErrorList.forEach(
        error -> {
          String fieldName = ((FieldError) error).getField();
          String validationMsg = error.getDefaultMessage();
          validationErrors.put(fieldName, validationMsg);
        });

    log.warn("Validation failed: {}", validationErrors);
    return new ResponseEntity<>(validationErrors, HttpStatus.BAD_REQUEST);
  }
}
