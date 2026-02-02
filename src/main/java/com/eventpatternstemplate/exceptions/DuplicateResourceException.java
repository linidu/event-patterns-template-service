package com.eventpatternstemplate.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a resource with duplicate unique values is attempted to be created. This
 * will be mapped to a 422 Unprocessable Entity response.
 */
@ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
public class DuplicateResourceException extends RuntimeException {

  public DuplicateResourceException(String message) {
    super(message);
  }

  public DuplicateResourceException(String message, Throwable cause) {
    super(message, cause);
  }
}
