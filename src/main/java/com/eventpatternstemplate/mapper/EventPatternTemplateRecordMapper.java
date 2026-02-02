package com.eventpatternstemplate.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.eventpatternstemplate.exceptions.EventPatternTemplateException;
import com.eventpatternstemplate.model.EventPatternTemplateResponse;
import java.time.Instant;
import org.jooq.Record;
import org.jooq.RecordMapper;

/**
 * Mapper class responsible for converting database records to EventPatternTemplateResponse objects.
 * This class implements the jOOQ RecordMapper interface and follows the singleton pattern to ensure
 * efficient reuse of the mapper instance across the application.
 */
public class EventPatternTemplateRecordMapper
    implements RecordMapper<Record, EventPatternTemplateResponse> {

  private static final EventPatternTemplateRecordMapper INSTANCE =
      new EventPatternTemplateRecordMapper();
  private static final ObjectMapper objectMapper = new ObjectMapper();

  private EventPatternTemplateRecordMapper() {
    // Private constructor to enforce singleton pattern
  }

  public static EventPatternTemplateRecordMapper getInstance() {
    return INSTANCE;
  }

  @Override
  public EventPatternTemplateResponse map(Record record) {
    if (record == null) {
      return null;
    }

    EventPatternTemplateResponse response = new EventPatternTemplateResponse();
    response.setId(record.get("id", Long.class));
    response.setTitle(record.get("title", String.class));
    response.setRationale(record.get("rationale", String.class));
    response.setGroupBy(record.get("group_by", String.class));
    response.setThreshold(record.get("threshold", Integer.class));
    response.setDuration(record.get("duration", Integer.class));
    response.setEmailTemplateId(record.get("email_template_id", Long.class));
    response.setEmailTemplateName(
        record.field("email_template_name") != null
            ? record.get("email_template_name", String.class)
            : null);
    response.setPublished(record.get("published", Boolean.class));
    response.setCreatedTime(record.get("created_time", Instant.class));
    response.setLastUpdatedTime(record.get("last_updated_time", Instant.class));

    try {
      String fleetJson =
          record.field("event_pattern_fleets") != null
              ? record.get("event_pattern_fleets", String.class)
              : null;
      if (fleetJson != null) {
        response.setEventPatternFleets(objectMapper.readValue(fleetJson, new TypeReference<>() {}));
      }

      String consistJson =
          record.field("event_pattern_consist_numbers") != null
              ? record.get("event_pattern_consist_numbers", String.class)
              : null;
      if (consistJson != null) {
        response.setEventPatternConsistNumbers(
            objectMapper.readValue(consistJson, new TypeReference<>() {}));
      }

      String stockJson =
          record.field("event_pattern_stocks") != null
              ? record.get("event_pattern_stocks", String.class)
              : null;
      if (stockJson != null) {
        response.setEventPatternStocks(objectMapper.readValue(stockJson, new TypeReference<>() {}));
      }

      String stockGroupJson =
          record.field("event_pattern_stock_groups") != null
              ? record.get("event_pattern_stock_groups", String.class)
              : null;
      if (stockGroupJson != null) {
        response.setEventPatternStockGroups(
            objectMapper.readValue(stockGroupJson, new TypeReference<>() {}));
      }

      String categoryJson =
          record.field("event_pattern_categories") != null
              ? record.get("event_pattern_categories", String.class)
              : null;
      if (categoryJson != null) {
        response.setEventPatternCategories(
            objectMapper.readValue(categoryJson, new TypeReference<>() {}));
      }

      String priorityJson =
          record.field("event_pattern_priorities") != null
              ? record.get("event_pattern_priorities", String.class)
              : null;
      if (priorityJson != null) {
        response.setEventPatternPriorities(
            objectMapper.readValue(priorityJson, new TypeReference<>() {}));
      }

      String eventTemplateJson =
          record.field("event_pattern_event_templates") != null
              ? record.get("event_pattern_event_templates", String.class)
              : null;
      if (eventTemplateJson != null) {
        response.setEventPatternEventTemplates(
            objectMapper.readValue(eventTemplateJson, new TypeReference<>() {}));
      }

      String locationJson =
          record.field("event_pattern_locations") != null
              ? record.get("event_pattern_locations", String.class)
              : null;
      if (locationJson != null) {
        response.setEventPatternLocations(
            objectMapper.readValue(locationJson, new TypeReference<>() {}));
      }

      String milepostJson =
          record.field("event_pattern_mileposts") != null
              ? record.get("event_pattern_mileposts", String.class)
              : null;
      if (milepostJson != null) {
        response.setEventPatternMileposts(
            objectMapper.readValue(milepostJson, new TypeReference<>() {}));
      }
    } catch (Exception e) {
      throw new EventPatternTemplateException("Error mapping JSON fields", e);
    }

    return response;
  }
}
