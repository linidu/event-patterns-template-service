package com.eventpatternstemplate.config.constants;

public final class Constants {
  public static final String SPRING_DEV_PROFILE = "local";

  public static final int MIN_TITLE_SEARCH_LENGTH = 2;

  // Validation constants
  public static final int MAX_TITLE_LENGTH = 40;
  public static final int MAX_RATIONALE_LENGTH = 300;
  public static final int MIN_THRESHOLD_VALUE = 1;
  public static final int MAX_THRESHOLD_VALUE = 99999;

  public static final String GET_TEMPLATE_BY_ID_QUERY = "getEventPatternsTemplateById";
  public static final String GET_TEMPLATE_BY_GROUP_QUERY = "getEventPatternsTemplateByGroup";
  public static final String EVENT_PATTERN_DB_FLEET_VALUE = "ef.fleet_name";
  public static final String GET_TEMPLATE_BY_NAME_QUERY = "getEventPatternsTemplateByName";

  public static final String GET_ALL_GROUP_BY_OPTIONS_QUERY = "getAllGroupByOptions";
  public static final String GET_GROUP_BY_BY_NAME_QUERY = "getGroupByByName";

  // Create/Update main template
  public static final String CREATE_TEMPLATES_QUERY = "createEventPatternTemplate";
  public static final String UPDATE_TEMPLATES_MAIN_DYNAMIC_QUERY =
      "updateEventPatternTemplateMainDynamic";

  // Insert queries for related entities
  public static final String INSERT_TEMPLATE_FLEET_QUERY = "insertEventPatternTemplateFleet";
  public static final String INSERT_TEMPLATE_CONSIST_QUERY = "insertEventPatternTemplateConsist";
  public static final String INSERT_TEMPLATE_STOCK_QUERY = "insertEventPatternTemplateStock";
  public static final String INSERT_TEMPLATE_STOCK_GROUP_QUERY =
      "insertEventPatternTemplateStockGroup";
  public static final String INSERT_TEMPLATE_CATEGORY_QUERY = "insertEventPatternTemplateCategory";
  public static final String INSERT_TEMPLATE_PRIORITY_QUERY = "insertEventPatternTemplatePriority";
  public static final String INSERT_TEMPLATE_EVENT_TEMPLATE_QUERY =
      "insertEventPatternTemplateEventTemplate";
  public static final String INSERT_TEMPLATE_LOCATION_QUERY = "insertEventPatternTemplateLocation";
  public static final String INSERT_TEMPLATE_MILEPOST_QUERY = "insertEventPatternTemplateMilepost";

  // Delete queries (bulk via dynamic IN)
  public static final String DELETE_TEMPLATE_FLEETS_QUERY = "deleteEventPatternTemplateFleets";
  public static final String DELETE_TEMPLATE_CONSIST_QUERY = "deleteEventPatternTemplateConsists";
  public static final String DELETE_TEMPLATE_STOCK_GROUPS_QUERY =
      "deleteEventPatternTemplateStockGroups";
  public static final String DELETE_TEMPLATE_CATEGORIES_QUERY =
      "deleteEventPatternTemplateCategories";
  public static final String DELETE_TEMPLATE_PRIORITIES_QUERY =
      "deleteEventPatternTemplatePriorities";
  public static final String DELETE_TEMPLATE_EVENT_TEMPLATES_QUERY =
      "deleteEventPatternTemplateEventTemplates";
  public static final String DELETE_TEMPLATE_LOCATIONS_QUERY =
      "deleteEventPatternTemplateLocations";
  public static final String DELETE_TEMPLATE_MILEPOSTS_QUERY =
      "deleteEventPatternTemplateMileposts";

  // Delete stock by composite key
  public static final String DELETE_TEMPLATE_STOCKS_QUERY = "deleteEventPatternTemplateStocks";

  public static final String GET_EMAIL_TEMPLATE_NAME_BY_ID_QUERY = "getEmailTemplateNameById";
  public static final String GET_TEMPLATE_DTO_BY_ID_QUERY = "getEventPatternTemplateDtoById";
  public static final String SEARCH_TEMPLATES_QUERY = "searchEventPatternTemplates";
  public static final String GET_STOCK_TYPES_FOR_CATEGORIZATION_QUERY =
      "getStockTypesForCategorization";
  public static final String GET_STOCK_INFO_BY_ID_QUERY = "getStockInfoById";

  public static final String MILEPOST = "Milepost";
  public static final String UNIT = "unit";
  public static final String VEHICLE = "vehicle";
  public static final String LOCO = "loco";
  public static final String EMAIL_TEMPLATE_TYPE = "Event Pattern Template";

  public static final String EVENT_PATTERN_TEMPLATE_ALIAS = "ept.";
  public static final String FLEET_ALIAS = "f.";
  public static final String EVENT_PATTERN_TEMPLATE_FLEET_ALIAS = "eptf.";
  public static final String DEFAULT_SORTING_FIELD = "id";
  public static final String DEFAULT_SORTING_ASC = "ASC";
  public static final String DEFAULT_SORTING_DESC = "DESC";

  private Constants() {}
}
