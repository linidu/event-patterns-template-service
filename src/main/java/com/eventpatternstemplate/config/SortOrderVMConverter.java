package com.eventpatternstemplate.config;

import com.openapi.model.SortOrderVM;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/**
 * Converts sortOrder query parameter values to SortOrderVM enum, supporting both wire values
 * ("asc", "desc") and enum names ("ASC", "DESC") case-insensitively.
 */
@Component
public class SortOrderVMConverter implements Converter<String, SortOrderVM> {
  @Override
  public SortOrderVM convert(String source) {
    if (source == null) {
      return null;
    }
    String val = source.trim();

    try {
      return SortOrderVM.fromValue(val.toLowerCase());
    } catch (IllegalArgumentException ignored) {
      // Not a wire value match, try enum name next
    }

    try {
      return SortOrderVM.valueOf(val.toUpperCase());
    } catch (IllegalArgumentException ignored) {
      return null;
    }
  }
}
