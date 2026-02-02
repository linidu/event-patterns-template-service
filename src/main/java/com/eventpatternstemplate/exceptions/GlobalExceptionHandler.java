package com.eventpatternstemplate.exceptions;

import com.auth.exceptions.UnauthorizedRequestException;
import com.core.http.BadRequestException;
import com.core.http.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.zalando.problem.Status;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  /**
   * Handler for {@link NotFoundException} class.
   *
   * @return a problem response containing additional info
   */
  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<Object> handleNotFoundException(NotFoundException ex) {
    return ResponseEntity.status(Status.NOT_FOUND.getStatusCode()).body(ex.getMessage());
  }

  /**
   * Handler for {@link BadRequestException} class.
   *
   * @return a problem response containing additional info
   */
  @ExceptionHandler(BadRequestException.class)
  public ResponseEntity<Object> handleBadRequestException(BadRequestException ex) {
    return ResponseEntity.status(Status.BAD_REQUEST.getStatusCode()).body(ex.getMessage());
  }

  @ExceptionHandler(UnauthorizedRequestException.class)
  public ResponseEntity<Object> handleUnauthorizedRequestException(
      UnauthorizedRequestException ex) {
    return ResponseEntity.status(Status.FORBIDDEN.getStatusCode()).body(ex.getMessage());
  }

  @ExceptionHandler(IllegalStateException.class)
  protected ResponseEntity<Object> handleInternalServerException(RuntimeException ex) {
    return ResponseEntity.status(Status.INTERNAL_SERVER_ERROR.getStatusCode())
        .body(ex.getMessage());
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Object> handleIllegalArgumentException(RuntimeException ex) {

    final var unProcessableRequestStatusCode = HttpStatus.UNPROCESSABLE_ENTITY.value();
    return ResponseEntity.status(unProcessableRequestStatusCode).body(ex.getMessage());
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  protected ResponseEntity<Object> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
    return ResponseEntity.status(Status.BAD_REQUEST.getStatusCode()).body(ex.getMessage());
  }

  /**
   * Handler for {@link DuplicateResourceException} class. Returns a 422 Unprocessable Entity
   * response with the exception message.
   *
   * @return a problem response with 422 status code and error message
   */
  @ExceptionHandler(DuplicateResourceException.class)
  public ResponseEntity<Object> handleDuplicateResourceException(DuplicateResourceException ex) {
    return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY.value()).body(ex.getMessage());
  }

  /**
   * Handler for {@link ResourceNotFoundException} class. Returns a 404 Not Found response with the
   * exception message.
   *
   * @return a problem response with 404 status code and error message
   */
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<Object> handleResourceNotFoundException(ResourceNotFoundException ex) {
    return ResponseEntity.status(Status.NOT_FOUND.getStatusCode()).body(ex.getMessage());
  }

  /**
   * Handler for {@link EventPatternTemplateValidationException} class. Returns a 422 Unprocessable
   * Entity response with the aggregated validation error message.
   */
  @ExceptionHandler(EventPatternTemplateValidationException.class)
  public ResponseEntity<Object> handleValidationException(
      EventPatternTemplateValidationException ex) {
    return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY.value()).body(ex.getMessage());
  }
}
