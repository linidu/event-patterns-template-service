package com.eventpatternstemplate.exceptions;

public class EventPatternTemplateException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public EventPatternTemplateException(String message) {
    super(message);
  }

  public EventPatternTemplateException(String message, Throwable cause) {
    super(message, cause);
  }
}
