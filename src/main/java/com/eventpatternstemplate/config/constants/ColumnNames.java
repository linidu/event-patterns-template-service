package com.eventpatternstemplate.config.constants;

/**
 * Centralized string constants for database column names to be used with jOOQ DSL.field(String).
 * This avoids coupling to typed Field<?> constants and reduces type mismatches across queries.
 */
public final class ColumnNames {

  private ColumnNames() {}

  // Common
  public static final String ID = "id";
  public static final String EVENT_PATTERN_TEMPLATE_ID = "event_pattern_template_id";

  // Event Pattern Template (main)
  public static final String TITLE = "title";
  public static final String RATIONALE = "rationale";
  public static final String GROUP_BY = "group_by";
  public static final String THRESHOLD = "threshold";
  public static final String DURATION = "duration";
  public static final String EMAIL_TEMPLATE_ID = "email_template_id";
  public static final String PUBLISHED = "published";
  public static final String CREATED_TIME = "created_time";
  public static final String LAST_UPDATED_TIME = "last_updated_time";
  public static final String CUSTOMER_ID = "customer_id";

  // Fleet
  public static final String FLEET_ID = "fleet_id";

  public static final String VALID_TO = "valid_to";

  // Locations
  public static final String LOCATION_NAME = "location_name";

  // Stocks
  public static final String STOCK_TYPE_ID = "stock_type_id";
  public static final String STOCK_ID = "stock_id";

  // Group By Options
  public static final String NAME = "name";

  public static final String NUMBER = "number";

  public static final String TYPE = "type";

  public static final String CUSTOMER_NAME = "customer";

  public static final String EMAIL_TEMPLATE_NAME = "template_name";

  public static final String APPLICABILITY = "applicability";
}
