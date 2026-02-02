package com.eventpatternstemplate.repository.impl;

import static com.r3m.gen.postgres.jooq.tables.TableEventPatternTemplate.EVENT_PATTERN_TEMPLATE;
import static com.r3m.gen.postgres.jooq.tables.TableEventPatternTemplateFleet.EVENT_PATTERN_TEMPLATE_FLEET;
import static com.r3m.gen.postgres.jooq.tables.TableFleet.FLEET;
import static com.eventpatternstemplate.config.constants.Constants.DEFAULT_SORTING_ASC;
import static com.eventpatternstemplate.config.constants.Constants.DEFAULT_SORTING_DESC;
import static com.eventpatternstemplate.config.constants.Constants.DEFAULT_SORTING_FIELD;
import static com.eventpatternstemplate.config.constants.Constants.EVENT_PATTERN_TEMPLATE_ALIAS;

import com.core.typesafe.ModuleConfiguration;
import com.eventpatternstemplate.config.constants.ColumnNames;
import com.eventpatternstemplate.config.constants.Constants;
import com.eventpatternstemplate.dto.EventPatternTemplateDto;
import com.eventpatternstemplate.exceptions.EventPatternTemplateException;
import com.eventpatternstemplate.exceptions.EventPatternTemplateValidationException;
import com.eventpatternstemplate.exceptions.ResourceNotFoundException;
import com.eventpatternstemplate.mapper.EventPatternTemplateRecordMapper;
import com.eventpatternstemplate.model.EventPatternTemplateResponse;
import com.eventpatternstemplate.repository.EventPatternsTemplateRepository;
import com.eventpatternstemplate.repository.helper.EventPatternTemplateQueryHelper;
import com.eventpatternstemplate.repository.helper.EventPatternTemplateReadHelper;
import com.eventpatternstemplate.repository.helper.EventPatternTemplateWriteHelper;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventPatternsTemplateRepositoryImpl implements EventPatternsTemplateRepository {

  private final ModuleConfiguration mc;
  private final DSLContext dslContext;
  private final EventPatternTemplateReadHelper readHelper;
  private final EventPatternTemplateWriteHelper writeHelper;
  private final EventPatternTemplateQueryHelper queryHelper;

  @Override
  @Transactional
  public Long insertEventPatternTemplate(EventPatternTemplateDto eptDto) {

    try {
      String insertSql = mc.getQuery(Constants.CREATE_TEMPLATES_QUERY);
      Long templateId =
          dslContext
              .resultQuery(
                  insertSql,
                  eptDto.getTitle(),
                  eptDto.getRationale(),
                  eptDto.getThreshold(),
                  eptDto.getDuration(),
                  eptDto.getGroupBy(),
                  eptDto.getEmailTemplateId(),
                  eptDto.getPublished(),
                  Timestamp.from(eptDto.getCreatedTime()),
                  Timestamp.from(eptDto.getLastUpdatedTime()),
                  eptDto.getCustomerId())
              .fetchOneInto(Long.class);

      eptDto.setId(templateId);

      // Insert related entities
      writeHelper.insertFleets(templateId, eptDto);
      writeHelper.insertConsistNumbers(templateId, eptDto);
      writeHelper.insertStockItems(templateId, eptDto);
      writeHelper.insertStockGroups(templateId, eptDto);
      writeHelper.insertCategories(templateId, eptDto);
      writeHelper.insertPriorities(templateId, eptDto);
      writeHelper.insertEventTemplates(templateId, eptDto);
      writeHelper.insertLocations(templateId, eptDto);
      writeHelper.insertMileposts(templateId, eptDto);

      log.info("Successfully inserted event pattern template with ID: {}", templateId);
      return templateId;
    } catch (EventPatternTemplateValidationException e) {
      log.error("Validation failed during template insertion: {}", e.getMessage());
      throw e;
    } catch (Exception e) {
      log.error("Error inserting event pattern template: {}", e.getMessage(), e);
      throw new EventPatternTemplateException(
          "Failed to insert event pattern template: " + e.getMessage(), e);
    }
  }

  @Override
  @Transactional
  public Long updateEventPatternTemplate(EventPatternTemplateDto updateDto) {
    try {
      Long templateId = updateDto.getId();
      EventPatternTemplateDto existingTemplate =
          readHelper.fetchExistingTemplate(updateDto.getId(), updateDto.getCustomerId());

      if (existingTemplate == null) {
        throw new ResourceNotFoundException(
            "Event pattern template not found with ID: " + templateId);
      }

      // Update the main record if changed
      updateMainRecord(existingTemplate, updateDto);

      // Update related entities
      updateRelatedEntities(existingTemplate, updateDto);

      log.info("Successfully updated event pattern template with ID: {}", templateId);
      return templateId;
    } catch (EventPatternTemplateValidationException e) {
      log.error("Validation failed during template update: {}", e.getMessage());
      throw e;
    } catch (ResourceNotFoundException e) {
      log.error("Template not found during update: {}", e.getMessage());
      throw e;
    } catch (Exception e) {
      log.error("Error updating event pattern template: {}", e.getMessage(), e);
      throw new EventPatternTemplateException(
          "Failed to update event pattern template: " + e.getMessage(), e);
    }
  }

  private void updateMainRecord(
      EventPatternTemplateDto existingTemplate, EventPatternTemplateDto updatedTemplate) {
    // Collect changed columns and their new values
    List<String> setClauses = new ArrayList<>();
    List<Object> params = new ArrayList<>();

    if (!readHelper.equal(existingTemplate.getTitle(), updatedTemplate.getTitle())) {
      setClauses.add(ColumnNames.TITLE + " = ?");
      params.add(updatedTemplate.getTitle());
    }
    if (!readHelper.equal(existingTemplate.getRationale(), updatedTemplate.getRationale())) {
      setClauses.add(ColumnNames.RATIONALE + " = ?");
      params.add(updatedTemplate.getRationale());
    }
    if (!readHelper.equal(existingTemplate.getThreshold(), updatedTemplate.getThreshold())) {
      setClauses.add(ColumnNames.THRESHOLD + " = ?");
      params.add(updatedTemplate.getThreshold());
    }
    if (!readHelper.equal(existingTemplate.getDuration(), updatedTemplate.getDuration())) {
      setClauses.add(ColumnNames.DURATION + " = ?");
      params.add(updatedTemplate.getDuration());
    }
    if (!readHelper.equal(existingTemplate.getGroupBy(), updatedTemplate.getGroupBy())) {
      setClauses.add(ColumnNames.GROUP_BY + " = ?");
      params.add(updatedTemplate.getGroupBy());
    }
    if (!readHelper.equal(
        existingTemplate.getEmailTemplateId(), updatedTemplate.getEmailTemplateId())) {
      setClauses.add(ColumnNames.EMAIL_TEMPLATE_ID + " = ?");
      params.add(updatedTemplate.getEmailTemplateId());
    }
    if (!readHelper.equal(existingTemplate.getPublished(), updatedTemplate.getPublished())) {
      setClauses.add(ColumnNames.PUBLISHED + " = ?");
      params.add(updatedTemplate.getPublished());
    }

    // Always update last_updated_time if anything changed
    if (!setClauses.isEmpty()) {
      Instant now = Instant.now();
      setClauses.add(ColumnNames.LAST_UPDATED_TIME + " = ?");
      params.add(java.sql.Timestamp.from(now));

      String setExpr = String.join(", ", setClauses);
      String sql =
          String.format(mc.getQuery(Constants.UPDATE_TEMPLATES_MAIN_DYNAMIC_QUERY), setExpr);

      params.add(updatedTemplate.getId());
      params.add(updatedTemplate.getCustomerId());
      dslContext.resultQuery(sql, params.toArray()).execute();
    }
  }

  private void updateRelatedEntities(
      EventPatternTemplateDto existingTemplate, EventPatternTemplateDto updatedTemplate) {

    writeHelper.updateFleets(existingTemplate, updatedTemplate);
    writeHelper.updateStocks(existingTemplate, updatedTemplate);
    writeHelper.updateConsistNumbers(existingTemplate, updatedTemplate);
    writeHelper.updateStockGroups(existingTemplate, updatedTemplate);
    writeHelper.updateCategories(existingTemplate, updatedTemplate);
    writeHelper.updatePriorities(existingTemplate, updatedTemplate);
    writeHelper.updateEventTemplates(existingTemplate, updatedTemplate);
    writeHelper.updateLocations(existingTemplate, updatedTemplate);
    writeHelper.updateMileposts(existingTemplate, updatedTemplate);
  }

  @Override
  public Page<EventPatternTemplateResponse> searchEventPatternTemplates(
      Integer customerId,
      String title,
      List<String> fleetNames,
      List<String> groupBy,
      List<Boolean> published,
      Pageable pageable) {
    try {
      // Build filter conditions using jOOQ DSL (reused for both count and main query)
      List<Condition> whereConditions =
          buildWhereConditions(customerId, title, fleetNames, groupBy, published);

      // Count total matching records using jOOQ DSL
      Integer countResult =
          dslContext
              .selectCount()
              .from(EVENT_PATTERN_TEMPLATE)
              .where(whereConditions)
              .fetchOne(0, Integer.class);
      int totalCount = (countResult != null) ? countResult : 0;

      // Build the main query with lateral joins for related entities
      // Note: We still use resultQuery for the complex lateral joins query from config
      // but we use jOOQ DSL for the filtering
      String baseQuery = mc.getQuery(Constants.SEARCH_TEMPLATES_QUERY);

      // Build condition strings for the template query placeholders
      Condition fleetCondition = buildFleetCondition(fleetNames);
      Condition titleCondition = buildTitleCondition(title);
      Condition groupByCondition = buildGroupByCondition(groupBy);
      Condition publishedCondition = buildPublishedCondition(published);
      Condition fleetExistsCondition = buildFleetExistsCondition(fleetNames);

      // Format the base query with conditions
      String sql =
          String.format(
              baseQuery
                  .replace("{0}", "%s")
                  .replace("{1}", "%s")
                  .replace("{2}", "%s")
                  .replace("{3}", "%s")
                  .replace("{4}", "%s"),
              fleetCondition.toString(),
              titleCondition.toString(),
              groupByCondition.toString(),
              publishedCondition.toString(),
              fleetExistsCondition.toString());

      // Add sorting - build the ORDER BY clause
      sql = sql + buildOrderByClause(pageable);

      // Add pagination - build the LIMIT/OFFSET clause
      sql = sql + buildPaginationClause(pageable);

      List<EventPatternTemplateResponse> responseTemplates =
          dslContext
              .resultQuery(sql, customerId)
              .fetch(EventPatternTemplateRecordMapper.getInstance());

      return new PageImpl<>(responseTemplates, pageable, totalCount);
    } catch (Exception e) {
      log.error(
          "Error searching event pattern templates for customerId={}: {}",
          customerId,
          e.getMessage(),
          e);
      throw new EventPatternTemplateException(
          "Error searching event pattern templates: " + e.getMessage(), e);
    }
  }

  /**
   * Builds WHERE conditions for filtering event pattern templates.
   *
   * @param customerId the customer ID (required)
   * @param title optional title filter
   * @param fleetNames optional fleet names filter
   * @param groupBy optional group by filter
   * @param published optional published status filter
   * @return list of jOOQ conditions
   */
  private List<Condition> buildWhereConditions(
      Integer customerId,
      String title,
      List<String> fleetNames,
      List<String> groupBy,
      List<Boolean> published) {

    List<Condition> conditions = new ArrayList<>();
    conditions.add(EVENT_PATTERN_TEMPLATE.CUSTOMER_ID.eq(customerId));

    if (title != null && title.length() >= Constants.MIN_TITLE_SEARCH_LENGTH) {
      conditions.add(EVENT_PATTERN_TEMPLATE.TITLE.containsIgnoreCase(title));
    }

    if (groupBy != null && !groupBy.isEmpty()) {
      conditions.add(EVENT_PATTERN_TEMPLATE.GROUP_BY.in(groupBy));
    }

    if (published != null && !published.isEmpty()) {
      conditions.add(EVENT_PATTERN_TEMPLATE.PUBLISHED.in(published));
    }

    if (fleetNames != null && !fleetNames.isEmpty()) {
      conditions.add(
          DSL.exists(
              dslContext
                  .selectOne()
                  .from(EVENT_PATTERN_TEMPLATE_FLEET)
                  .join(FLEET)
                  .on(EVENT_PATTERN_TEMPLATE_FLEET.FLEET_ID.eq(FLEET.ID))
                  .where(
                      EVENT_PATTERN_TEMPLATE_FLEET
                          .EVENT_PATTERN_TEMPLATE_ID
                          .eq(EVENT_PATTERN_TEMPLATE.ID)
                          .and(FLEET.NAME.in(fleetNames)))));
    }

    return conditions;
  }

  /** Builds fleet condition for template query placeholders. */
  private Condition buildFleetCondition(List<String> fleetNames) {
    return (fleetNames == null || fleetNames.isEmpty())
        ? DSL.trueCondition()
        : DSL.field(Constants.FLEET_ALIAS + ColumnNames.NAME, String.class).in(fleetNames);
  }

  /** Builds title condition for template query placeholders. */
  private Condition buildTitleCondition(String title) {
    return (title != null && title.length() >= Constants.MIN_TITLE_SEARCH_LENGTH)
        ? DSL.field(EVENT_PATTERN_TEMPLATE_ALIAS + ColumnNames.TITLE, String.class)
            .containsIgnoreCase(title)
        : DSL.trueCondition();
  }

  /** Builds group by condition for template query placeholders. */
  private Condition buildGroupByCondition(List<String> groupBy) {
    return (groupBy != null && !groupBy.isEmpty())
        ? DSL.field(EVENT_PATTERN_TEMPLATE_ALIAS + ColumnNames.GROUP_BY, String.class).in(groupBy)
        : DSL.trueCondition();
  }

  /** Builds published condition for template query placeholders. */
  private Condition buildPublishedCondition(List<Boolean> published) {
    return (published != null && !published.isEmpty())
        ? DSL.field(EVENT_PATTERN_TEMPLATE_ALIAS + ColumnNames.PUBLISHED, Boolean.class)
            .in(published)
        : DSL.trueCondition();
  }

  /** Builds fleet EXISTS subquery condition for template query placeholders. */
  private Condition buildFleetExistsCondition(List<String> fleetNames) {
    if (fleetNames == null || fleetNames.isEmpty()) {
      return DSL.trueCondition();
    }

    return DSL.exists(
        dslContext
            .selectOne()
            .from(EVENT_PATTERN_TEMPLATE_FLEET.as("eptf"))
            .join(FLEET.as("f"))
            .on(
                DSL.field(Constants.EVENT_PATTERN_TEMPLATE_FLEET_ALIAS + ColumnNames.FLEET_ID)
                    .eq(DSL.field(Constants.FLEET_ALIAS + ColumnNames.ID)))
            .where(
                DSL.field(
                        Constants.EVENT_PATTERN_TEMPLATE_FLEET_ALIAS
                            + ColumnNames.EVENT_PATTERN_TEMPLATE_ID,
                        Long.class)
                    .eq(DSL.field(EVENT_PATTERN_TEMPLATE_ALIAS + ColumnNames.ID, Long.class))
                    .and(
                        DSL.field(Constants.FLEET_ALIAS + ColumnNames.NAME, String.class)
                            .in(fleetNames))));
  }

  /**
   * Builds ORDER BY clause for sorting.
   *
   * @param pageable pagination and sorting info
   * @return SQL ORDER BY clause string
   */
  private String buildOrderByClause(Pageable pageable) {
    StringBuilder orderByClause = new StringBuilder(" ORDER BY ");

    if (pageable != null && pageable.getSort().isSorted()) {
      List<String> sortClauses = new ArrayList<>();

      for (org.springframework.data.domain.Sort.Order order : pageable.getSort()) {
        String propertyColumn = queryHelper.getColumnNameFromProperty(order.getProperty());
        String sortColumn =
            EVENT_PATTERN_TEMPLATE_ALIAS
                + (propertyColumn != null ? propertyColumn : DEFAULT_SORTING_FIELD);
        String sortDirection = order.isAscending() ? DEFAULT_SORTING_ASC : DEFAULT_SORTING_DESC;
        sortClauses.add(sortColumn + " " + sortDirection);
      }

      if (!sortClauses.isEmpty()) {
        orderByClause.append(String.join(", ", sortClauses));
      } else {
        // Fallback to default if no valid sort clauses
        appendDefaultSort(orderByClause);
      }
    } else {
      // Default sorting
      appendDefaultSort(orderByClause);
    }

    return orderByClause.toString();
  }

  /** Appends default sort clause to the builder. */
  private void appendDefaultSort(StringBuilder orderByClause) {
    orderByClause
        .append(EVENT_PATTERN_TEMPLATE_ALIAS)
        .append(DEFAULT_SORTING_FIELD)
        .append(" ")
        .append(DEFAULT_SORTING_ASC);
  }

  /**
   * Builds LIMIT/OFFSET clause for pagination.
   *
   * @param pageable pagination info
   * @return SQL LIMIT/OFFSET clause string (or empty string if unpaged)
   */
  private String buildPaginationClause(Pageable pageable) {
    if (pageable != null && !pageable.isUnpaged()) {
      return " LIMIT " + pageable.getPageSize() + " OFFSET " + pageable.getOffset();
    }
    return "";
  }

  /**
   * Finds an event pattern template by its ID.
   *
   * @param customerId the customer ID
   * @param id the template ID
   * @return the event pattern template response view model
   */
  @Override
  @Transactional(readOnly = true)
  public EventPatternTemplateResponse findEventPatternById(Integer customerId, Long id) {
    String query = mc.getQuery(Constants.GET_TEMPLATE_BY_ID_QUERY);

    return dslContext
        .resultQuery(query, id, customerId)
        .fetchOptional(EventPatternTemplateRecordMapper.getInstance())
        .orElse(null);
  }

  /**
   * Find event pattern templates by group and optional fleets.
   *
   * @param customerId the customer ID
   * @param eventPatternGroup the event pattern group
   * @param fleets optional list of fleet names to filter
   * @return list of matching event pattern templates
   */
  @Override
  @Transactional(readOnly = true)
  public List<EventPatternTemplateResponse> findEventPatternByGroup(
      Integer customerId, String eventPatternGroup, List<String> fleets) {
    String query = mc.getQuery(Constants.GET_TEMPLATE_BY_GROUP_QUERY);

    Condition condition =
        (fleets == null || fleets.isEmpty())
            ? DSL.trueCondition()
            : DSL.field(Constants.EVENT_PATTERN_DB_FLEET_VALUE).in(fleets);

    return dslContext
        .resultQuery(query, customerId, eventPatternGroup, condition)
        .fetch(EventPatternTemplateRecordMapper.getInstance());
  }

  /**
   * Unpublish event pattern template by name.
   *
   * @param customerId the customer ID
   * @param eventPatternTemplateName the event pattern template name
   */
  @Override
  @Transactional
  public void unpublishEventPatternTemplate(
      @NonNull Integer customerId, @NonNull String eventPatternTemplateName) {

    final var newTemplate = EVENT_PATTERN_TEMPLATE.as("newEventPatternTemplate");
    final var prevTemplate = EVENT_PATTERN_TEMPLATE.as("previousEventPatternTemplate");

    int count =
        dslContext
            .update(newTemplate)
            .set(
                DSL.field(
                    DSL.name("newEventPatternTemplate", ColumnNames.PUBLISHED), Boolean.class),
                Boolean.FALSE)
            .from(prevTemplate)
            .where(
                DSL.field(DSL.name("newEventPatternTemplate", ColumnNames.TITLE), String.class)
                    .eq(
                        DSL.field(
                            DSL.name("previousEventPatternTemplate", ColumnNames.TITLE),
                            String.class))
                    .and(
                        DSL.field(
                                DSL.name("newEventPatternTemplate", ColumnNames.CUSTOMER_ID),
                                Integer.class)
                            .eq(customerId)
                            .and(
                                DSL.field(
                                        DSL.name("newEventPatternTemplate", ColumnNames.TITLE),
                                        String.class)
                                    .eq(eventPatternTemplateName))))
            .execute();
    if (count == 0) {
      log.info("No rows updated — likely no record found for name: {}", eventPatternTemplateName);
    }
  }

  @Override
  @Transactional(readOnly = true)
  public EventPatternTemplateResponse getEventPatternByName(String realm, String name) {
    String query = mc.getQuery(Constants.GET_TEMPLATE_BY_NAME_QUERY);

    return dslContext
        .resultQuery(query, name, realm)
        .fetchOptional(EventPatternTemplateRecordMapper.getInstance())
        .orElse(null);
  }
}
