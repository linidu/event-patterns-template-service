package com.eventpatternstemplate.config;

import com.openapi.model.EventPatternsSortByVM;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/**
 * Converts sortBy query parameter values to EventPatternsSortByVM enum, supporting both wire values
 * ("id", "title", etc.) and enum names ("ID", "TITLE") case-insensitively.
 */
@Component
public class EventPatternsSortByVMConverter implements Converter<String, EventPatternsSortByVM> {
  @Override
  public EventPatternsSortByVM convert(String source) {
    if (source == null) {
      return null;
    }
    String val = source.trim();

    try {
      return EventPatternsSortByVM.fromValue(val.toLowerCase());
    } catch (IllegalArgumentException ignored) {
      // Not a wire value match, try enum name next
    }

    try {
      return EventPatternsSortByVM.valueOf(val.toUpperCase());
    } catch (IllegalArgumentException ignored) {
      return null;
    }
  }
}
