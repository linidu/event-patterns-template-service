package com.eventpatternstemplate.exceptions;

/** Exception thrown when validation of event pattern templates fails. */
public class EventPatternTemplateValidationException extends RuntimeException {

  public EventPatternTemplateValidationException(String message) {
    super(message);
  }

  public EventPatternTemplateValidationException(String message, Throwable cause) {
    super(message, cause);
  }
}
