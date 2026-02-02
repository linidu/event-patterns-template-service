package com.eventpatternstemplate;

public class Constants {
  // Canonical keys used by the processor when building the placeholder map
  public static final String KEY_EVENT_PATTERN_TITLE = "eventPatternTitle";
  public static final String KEY_GROUP_CRITERIA = "groupCriteria";
  public static final String KEY_EVENT_COUNT = "eventCount";
  public static final String KEY_DATE_TIME = "dateTime";
  public static final String KEY_AGGREGATION_KEY = "aggregationKey";

  // Placeholder tokens (as used in email templates)
  public static final String PH_EVENT_PATTERN_TITLE = "{Event_Pattern_Title}";
  public static final String PH_GROUP_CRITERIA = "{Group_Criteria}";
  public static final String PH_EVENT_COUNT = "{Events_Count}";
  public static final String PH_DATE_TIME = "{Date/Time}";
  public static final String PH_AGGREGATION_KEY = "{Aggregation_Key}";

  // Prefix used when values are empty
  public static final String EMPTY_PREFIX = "EMPTY_";
}
