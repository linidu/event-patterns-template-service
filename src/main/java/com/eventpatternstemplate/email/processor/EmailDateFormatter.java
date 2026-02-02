package com.eventpatternstemplate.email.processor;

import static org.apache.commons.lang3.ObjectUtils.defaultIfNull;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.TextStyle;
import java.util.Locale;

public final class EmailDateFormatter {

  private EmailDateFormatter() {}

  private static final String DATE_FORMAT_EMAIL = "HH:mm:ss MMM dd, yyyy ";

  /**
   * formats a date.
   *
   * @param instant the instant
   * @return a formatted string for the instant to the system's zone
   */
  public static String format(Instant instant, ZoneId zone) {
    DateTimeFormatter dateTimeFormatter =
        new DateTimeFormatterBuilder()
            .append(DateTimeFormatter.ofPattern(DATE_FORMAT_EMAIL))
            .appendLocalizedOffset(TextStyle.SHORT)
            .toFormatter(Locale.ENGLISH)
            .withZone(defaultIfNull(zone, ZoneId.systemDefault()));
    return dateTimeFormatter.format(instant);
  }
}
