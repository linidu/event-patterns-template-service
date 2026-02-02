package com.eventpatternstemplate.repository.helper;

import static com.r3m.gen.postgres.jooq.tables.TableEventPatternTemplate.EVENT_PATTERN_TEMPLATE;

import com.eventpatternstemplate.config.constants.ColumnNames;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.jooq.Field;

/**
 * Centralized mapping of API property names to jOOQ Fields and column names. Update this single
 * place when adding or renaming properties/columns.
 */
public final class FieldMapping {

  private static final Map<String, Field<?>> FIELD_BY_PROPERTY = new HashMap<>();
  private static final Map<String, String> COLUMN_BY_PROPERTY = new HashMap<>();

  static {
    FIELD_BY_PROPERTY.put("id", EVENT_PATTERN_TEMPLATE.ID);
    FIELD_BY_PROPERTY.put("title", EVENT_PATTERN_TEMPLATE.TITLE);
    FIELD_BY_PROPERTY.put("rationale", EVENT_PATTERN_TEMPLATE.RATIONALE);
    FIELD_BY_PROPERTY.put("threshold", EVENT_PATTERN_TEMPLATE.THRESHOLD);
    FIELD_BY_PROPERTY.put("duration", EVENT_PATTERN_TEMPLATE.DURATION);
    FIELD_BY_PROPERTY.put("groupby", EVENT_PATTERN_TEMPLATE.GROUP_BY);
    FIELD_BY_PROPERTY.put("emailtemplateid", EVENT_PATTERN_TEMPLATE.EMAIL_TEMPLATE_ID);
    FIELD_BY_PROPERTY.put("published", EVENT_PATTERN_TEMPLATE.PUBLISHED);
    FIELD_BY_PROPERTY.put("createdtime", EVENT_PATTERN_TEMPLATE.CREATED_TIME);

    COLUMN_BY_PROPERTY.put("title", ColumnNames.TITLE);
    COLUMN_BY_PROPERTY.put("groupby", ColumnNames.GROUP_BY);
    COLUMN_BY_PROPERTY.put("rationale", ColumnNames.RATIONALE);
    COLUMN_BY_PROPERTY.put("threshold", ColumnNames.THRESHOLD);
    COLUMN_BY_PROPERTY.put("duration", ColumnNames.DURATION);
    COLUMN_BY_PROPERTY.put("emailtemplateid", ColumnNames.EMAIL_TEMPLATE_ID);
    COLUMN_BY_PROPERTY.put("published", ColumnNames.PUBLISHED);
    COLUMN_BY_PROPERTY.put("createdtime", ColumnNames.CREATED_TIME);
  }

  private FieldMapping() {}

  public static Field<?> getField(String propertyName) {
    if (propertyName == null) {
      return null;
    }
    return FIELD_BY_PROPERTY.get(propertyName.toLowerCase(Locale.ROOT));
  }

  public static String getColumnName(String propertyName) {
    if (propertyName == null) {
      return null;
    }
    return COLUMN_BY_PROPERTY.get(propertyName.toLowerCase(Locale.ROOT));
  }
}
