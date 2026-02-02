package com.eventpatternstemplate.repository.impl;

import static com.r3m.gen.postgres.jooq.tables.TableConsist.CONSIST;
import static com.r3m.gen.postgres.jooq.tables.TableCustomer.CUSTOMER;
import static com.r3m.gen.postgres.jooq.tables.TableCustomerFleet.CUSTOMER_FLEET;
import static com.r3m.gen.postgres.jooq.tables.TableEmailTemplate.EMAIL_TEMPLATE;
import static com.r3m.gen.postgres.jooq.tables.TableEventCategory.EVENT_CATEGORY;
import static com.r3m.gen.postgres.jooq.tables.TableEventPatternTemplate.EVENT_PATTERN_TEMPLATE;
import static com.r3m.gen.postgres.jooq.tables.TableEventPatternTemplateGroupBy.EVENT_PATTERN_TEMPLATE_GROUP_BY;
import static com.r3m.gen.postgres.jooq.tables.TableEventPriority.EVENT_PRIORITY;
import static com.r3m.gen.postgres.jooq.tables.TableEventTemplate.EVENT_TEMPLATE;
import static com.r3m.gen.postgres.jooq.tables.TableFleet.FLEET;
import static com.r3m.gen.postgres.jooq.tables.TableGeofence.GEOFENCE;
import static com.r3m.gen.postgres.jooq.tables.TablePoi.POI;
import static com.r3m.gen.postgres.jooq.tables.TablePoiType.POI_TYPE;
import static com.r3m.gen.postgres.jooq.tables.TableStock.STOCK;
import static com.r3m.gen.postgres.jooq.tables.TableStockGroup.STOCK_GROUP;
import static com.r3m.gen.postgres.jooq.tables.TableStockType.STOCK_TYPE;

import com.eventpatternstemplate.config.constants.ColumnNames;
import com.eventpatternstemplate.config.constants.Constants;
import com.eventpatternstemplate.model.StockType;
import com.eventpatternstemplate.repository.ReferenceDataRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jooq.DSLContext;
import org.jooq.Record1;
import org.jooq.Record2;
import org.jooq.Record3;
import org.jooq.Result;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReferenceDataRepositoryImpl implements ReferenceDataRepository {

  private final DSLContext dslContext;

  @Override
  public boolean existsGroupBy(String groupBy) {
    if (groupBy == null || groupBy.isEmpty()) {
      return true;
    }
    Result<Record1<String>> result =
        dslContext
            .select(DSL.field(ColumnNames.NAME, String.class))
            .from(EVENT_PATTERN_TEMPLATE_GROUP_BY)
            .where(DSL.field(ColumnNames.NAME).eq(groupBy))
            .fetch();
    return !result.isEmpty();
  }

  @Override
  public Map<Integer, String> getValidFleets(List<String> fleetNames, Integer customerId) {
    if (CollectionUtils.isEmpty(fleetNames)) {
      return Collections.emptyMap();
    }
    return getValidFleetIdsByCustomerAndFleets(fleetNames, customerId);
  }

  @Override
  public Map<Integer, String> getValidConsists(
      List<String> consistNumbers, Integer customerId, List<String> fleetNames) {
    if (CollectionUtils.isEmpty(consistNumbers)) {
      return Collections.emptyMap();
    }

    // Get valid fleet IDs based on whether fleet names are provided or not
    List<Integer> validFleetIdList =
        !CollectionUtils.isEmpty(fleetNames)
            ? new ArrayList<>(getValidFleetIdsByCustomerAndFleets(fleetNames, customerId).keySet())
            : getValidFleetIdsByCustomer(customerId);

    if (validFleetIdList.isEmpty()) {
      return Collections.emptyMap();
    }

    // Find consist IDs that belong to the valid fleets
    Result<Record2<String, Integer>> result =
        dslContext
            .select(
                DSL.field(DSL.name("c", ColumnNames.NUMBER), String.class),
                DSL.field(DSL.name("c", ColumnNames.ID), Integer.class))
            .from(CONSIST.as("c"))
            .where(DSL.field(DSL.name("c", ColumnNames.FLEET_ID)).in(validFleetIdList))
            .and(DSL.field(DSL.name("c", ColumnNames.NUMBER)).in(consistNumbers))
            .and(DSL.field(DSL.name("c", ColumnNames.VALID_TO)).isNull())
            .fetch();

    return result.stream()
        .collect(
            Collectors.toMap(
                r -> r.get(DSL.field(DSL.name("c", ColumnNames.ID), Integer.class)),
                r -> r.get(DSL.field(DSL.name("c", ColumnNames.NUMBER), String.class))));
  }

  @Override
  public Map<Integer, String> getValidStocks(
      List<String> stockNumbers,
      Integer customerId,
      List<String> fleetNames,
      String stockTypeName) {
    if (CollectionUtils.isEmpty(stockNumbers)) {
      return Collections.emptyMap();
    }

    List<Integer> validFleetIdList =
        !CollectionUtils.isEmpty(fleetNames)
            ? new ArrayList<>(getValidFleetIdsByCustomerAndFleets(fleetNames, customerId).keySet())
            : getValidFleetIdsByCustomer(customerId);

    if (validFleetIdList.isEmpty()) {
      return Collections.emptyMap();
    }

    // Find stock IDs that belong to these fleets and match the stock type name
    // Join with stock_type table to match by name instead of ID
    Result<Record3<String, Integer, Integer>> result =
        dslContext
            .select(
                DSL.field(DSL.name("s", ColumnNames.NAME), String.class),
                DSL.field(DSL.name("s", ColumnNames.ID), Integer.class),
                DSL.field(DSL.name("s", ColumnNames.STOCK_TYPE_ID), Integer.class))
            .from(STOCK.as("s"))
            .join(STOCK_TYPE.as("st"))
            .on(
                DSL.field(DSL.name("s", ColumnNames.STOCK_TYPE_ID))
                    .eq(DSL.field(DSL.name("st", ColumnNames.ID))))
            .where(DSL.field(DSL.name("s", ColumnNames.FLEET_ID)).in(validFleetIdList))
            .and(DSL.field(DSL.name("s", ColumnNames.NAME)).in(stockNumbers))
            .and(
                DSL.lower(DSL.field(DSL.name("st", ColumnNames.NAME), String.class))
                    .eq(stockTypeName.toLowerCase()))
            .fetch();

    return result.stream()
        .collect(
            Collectors.toMap(
                r -> r.get(DSL.field(DSL.name("s", ColumnNames.ID), Integer.class)),
                r -> r.get(DSL.field(DSL.name("s", ColumnNames.NAME), String.class))));
  }

  @Override
  public Map<Integer, String> getValidStockGroups(
      List<String> stockGroupNames, Integer customerId) {
    if (CollectionUtils.isEmpty(stockGroupNames)) {
      return Collections.emptyMap();
    }

    Result<Record2<String, Integer>> result =
        dslContext
            .select(
                DSL.field(DSL.name("sg", ColumnNames.NAME), String.class),
                DSL.field(DSL.name("sg", ColumnNames.ID), Integer.class))
            .from(STOCK_GROUP.as("sg"))
            .join(CUSTOMER.as("c"))
            .on(DSL.field(DSL.name("sg", "realm")).eq(DSL.field(DSL.name("c", "realm"))))
            .where(DSL.field(DSL.name("sg", ColumnNames.NAME)).in(stockGroupNames))
            .and(DSL.field(DSL.name("c", ColumnNames.ID)).eq(customerId))
            .fetch();

    return result.stream()
        .collect(
            Collectors.toMap(
                r -> r.get(DSL.field(DSL.name("sg", ColumnNames.ID), Integer.class)),
                r -> r.get(DSL.field(DSL.name("sg", ColumnNames.NAME), String.class))));
  }

  @Override
  public Map<Integer, String> getValidCategories(List<String> categoryNames, Integer customerId) {
    if (CollectionUtils.isEmpty(categoryNames)) {
      return Collections.emptyMap();
    }

    Result<Record2<String, Integer>> result =
        dslContext
            .select(
                DSL.field(ColumnNames.NAME, String.class), DSL.field(ColumnNames.ID, Integer.class))
            .from(EVENT_CATEGORY)
            .where(DSL.field(ColumnNames.NAME).in(categoryNames))
            .and(DSL.field(ColumnNames.CUSTOMER_ID).eq(customerId))
            .fetch();

    return result.stream()
        .collect(
            Collectors.toMap(
                r -> r.get(DSL.field(ColumnNames.ID, Integer.class)),
                r -> r.get(DSL.field(ColumnNames.NAME, String.class))));
  }

  @Override
  public Map<Integer, String> getValidPriorities(List<String> priorityNames, Integer customerId) {
    if (CollectionUtils.isEmpty(priorityNames)) {
      return Collections.emptyMap();
    }

    Result<Record2<String, Integer>> result =
        dslContext
            .select(
                DSL.field(ColumnNames.NAME, String.class), DSL.field(ColumnNames.ID, Integer.class))
            .from(EVENT_PRIORITY)
            .where(DSL.field(ColumnNames.NAME).in(priorityNames))
            .and(DSL.field(ColumnNames.CUSTOMER_ID).eq(customerId))
            .fetch();

    return result.stream()
        .collect(
            Collectors.toMap(
                r -> r.get(DSL.field(ColumnNames.ID, Integer.class)),
                r -> r.get(DSL.field(ColumnNames.NAME, String.class))));
  }

  @Override
  public Map<Integer, String> getValidEventTemplates(
      List<String> eventTemplateNames, Integer customerId, List<String> fleetNames) {

    if (CollectionUtils.isEmpty(eventTemplateNames)) {
      return Collections.emptyMap();
    }

    // Get valid fleet IDs based on whether fleet names are provided or not
    List<Integer> validFleetIds =
        !CollectionUtils.isEmpty(fleetNames)
            ? new ArrayList<>(getValidFleetIdsByCustomerAndFleets(fleetNames, customerId).keySet())
            : getValidFleetIdsByCustomer(customerId);

    if (validFleetIds.isEmpty()) {
      return Collections.emptyMap();
    }

    // Build the query to find event template IDs that belong to these fleets
    var query =
        dslContext
            .select(
                DSL.field(DSL.name("et", ColumnNames.NAME), String.class),
                DSL.field(DSL.name("et", ColumnNames.ID), Integer.class))
            .from(EVENT_TEMPLATE.as("et"))
            .where(DSL.field(DSL.name("et", ColumnNames.FLEET_ID)).in(validFleetIds))
            .and(DSL.field(DSL.name("et", ColumnNames.NAME)).in(eventTemplateNames))
            .and(DSL.field(DSL.name("et", ColumnNames.CUSTOMER_ID)).eq(customerId));

    // Execute the query
    Result<Record2<String, Integer>> result = query.fetch();

    Map<Integer, String> validTemplates =
        result.stream()
            .collect(
                Collectors.toMap(
                    r -> r.get(DSL.field(DSL.name("et", ColumnNames.ID), Integer.class)),
                    r -> r.get(DSL.field(DSL.name("et", ColumnNames.NAME), String.class))));

    // Check for invalid templates that were requested but not found
    List<String> invalidTemplates =
        eventTemplateNames.stream()
            .filter(name -> !validTemplates.containsValue(name))
            .collect(Collectors.toList());

    if (!invalidTemplates.isEmpty()) {
      log.warn(
          "WARNING: getValidEventTemplates - The following event templates were requested but NOT FOUND in database: {}",
          invalidTemplates);
    }

    return validTemplates;
  }

  @Override
  public boolean existsEmailTemplate(Long emailTemplateId, Integer customerId) {
    if (emailTemplateId == null) {
      return true;
    }
    Result<Record1<Long>> result =
        dslContext
            .select(DSL.field(ColumnNames.ID, Long.class))
            .from(EMAIL_TEMPLATE)
            .where(DSL.field(ColumnNames.ID, Long.class).eq(emailTemplateId))
            .and(DSL.field(ColumnNames.CUSTOMER_ID).eq(customerId))
            .and(
                DSL.field(ColumnNames.APPLICABILITY, String.class)
                    .eq(Constants.EMAIL_TEMPLATE_TYPE))
            .fetch();
    return !result.isEmpty();
  }

  @Override
  public Map<Integer, String> getValidLocations(List<String> locationNames, Integer customerId) {
    if (CollectionUtils.isEmpty(locationNames)) {
      return Collections.emptyMap();
    }
    Result<Record2<Integer, String>> result =
        dslContext
            .select(
                DSL.field(DSL.name("g", ColumnNames.ID), Integer.class),
                DSL.field(DSL.name("g", ColumnNames.LOCATION_NAME), String.class))
            .from(GEOFENCE.as("g"))
            .join(CUSTOMER.as("c"))
            .on(
                DSL.field(DSL.name("g", ColumnNames.CUSTOMER_NAME))
                    .eq(DSL.field(DSL.name("c", ColumnNames.NAME))))
            .where(DSL.field(DSL.name("g", ColumnNames.LOCATION_NAME)).in(locationNames))
            .and(DSL.field(DSL.name("c", ColumnNames.ID)).eq(customerId))
            .fetch();

    return result.stream()
        .collect(
            Collectors.toMap(
                r -> r.get(DSL.field(DSL.name("g", ColumnNames.ID), Integer.class)),
                r -> r.get(DSL.field(DSL.name("g", ColumnNames.LOCATION_NAME), String.class))));
  }

  @Override
  public Map<Integer, String> getValidMileposts(List<String> milepostNames, Integer customerId) {
    if (CollectionUtils.isEmpty(milepostNames)) {
      return Collections.emptyMap();
    }

    Result<Record2<Integer, String>> result =
        dslContext
            .select(
                DSL.field(DSL.name("p", ColumnNames.ID), Integer.class),
                DSL.field(DSL.name("p", ColumnNames.LOCATION_NAME), String.class))
            .from(POI.as("p"))
            .join(POI_TYPE.as("pt"))
            .on(
                DSL.field(DSL.name("p", ColumnNames.TYPE))
                    .eq(DSL.field(DSL.name("pt", ColumnNames.ID))))
            .join(CUSTOMER.as("c"))
            .on(
                DSL.field(DSL.name("p", ColumnNames.CUSTOMER_NAME))
                    .eq(DSL.field(DSL.name("c", ColumnNames.NAME))))
            .where(
                DSL.field(DSL.name("p", ColumnNames.LOCATION_NAME), String.class).in(milepostNames))
            .and(DSL.field(DSL.name("pt", ColumnNames.NAME)).eq(Constants.MILEPOST))
            .and(DSL.field(DSL.name("c", ColumnNames.ID)).eq(customerId))
            .fetch();

    return result.stream()
        .collect(
            Collectors.toMap(
                r -> r.get(DSL.field(DSL.name("p", ColumnNames.ID), Integer.class)),
                r -> r.get(DSL.field(DSL.name("p", ColumnNames.LOCATION_NAME), String.class))));
  }

  /**
   * Helper method to get valid fleet IDs for a customer filtered by fleet names. Joins fleet table
   * with customer_fleet to ensure fleets belong to the customer.
   *
   * @param fleetNames List of fleet names to validate
   * @param customerId Customer ID to validate against
   * @return Map of valid fleet IDs to their names that belong to the customer
   */
  private Map<Integer, String> getValidFleetIdsByCustomerAndFleets(
      List<String> fleetNames, Integer customerId) {
    if (CollectionUtils.isEmpty(fleetNames)) {
      return Collections.emptyMap();
    }

    Result<Record2<String, Integer>> result =
        dslContext
            .select(
                DSL.field(DSL.name("f", ColumnNames.NAME), String.class),
                DSL.field(DSL.name("f", ColumnNames.ID), Integer.class))
            .from(FLEET.as("f"))
            .join(CUSTOMER_FLEET.as("cf"))
            .on(
                DSL.field(DSL.name("f", ColumnNames.ID))
                    .eq(DSL.field(DSL.name("cf", ColumnNames.FLEET_ID))))
            .where(DSL.field(DSL.name("cf", ColumnNames.CUSTOMER_ID)).eq(customerId))
            .and(DSL.field(DSL.name("f", ColumnNames.NAME)).in(fleetNames))
            .fetch();

    return result.stream()
        .collect(
            Collectors.toMap(
                r -> r.get(DSL.field(DSL.name("f", ColumnNames.ID), Integer.class)),
                r -> r.get(DSL.field(DSL.name("f", ColumnNames.NAME), String.class))));
  }

  /**
   * Helper method to get ALL valid fleet IDs for a customer. Joins fleet table with customer_fleet
   * to ensure fleets belong to the customer. This returns all fleets associated with the customer,
   * not filtered by fleet names.
   *
   * @param customerId Customer ID to validate against
   * @return List of all fleet IDs that belong to the customer
   */
  private List<Integer> getValidFleetIdsByCustomer(Integer customerId) {
    Result<Record1<Integer>> result =
        dslContext
            .select(DSL.field(DSL.name("f", ColumnNames.ID), Integer.class))
            .from(FLEET.as("f"))
            .join(CUSTOMER_FLEET.as("cf"))
            .on(
                DSL.field(DSL.name("f", ColumnNames.ID))
                    .eq(DSL.field(DSL.name("cf", ColumnNames.FLEET_ID))))
            .where(DSL.field(DSL.name("cf", ColumnNames.CUSTOMER_ID)).eq(customerId))
            .fetch();

    return result.map(r -> r.get(DSL.field(DSL.name("f", ColumnNames.ID), Integer.class)));
  }

  /**
   * Fetches stock types associated with the given fleet names.
   *
   * @param fleetNames List of fleet names to fetch stock types for
   * @return List of StockType objects associated with the provided fleet names
   */
  @Override
  public List<StockType> fetchStockTypesByFleetNames(List<String> fleetNames, Integer customerId) {
    // If fleetNames is empty or null, fetch stock types for all fleets belonging to the customer
    List<Integer> fleetIdList;
    if (CollectionUtils.isEmpty(fleetNames)) {
      // Get all fleet IDs for the customer
      fleetIdList = getValidFleetIdsByCustomer(customerId);
      if (fleetIdList == null || fleetIdList.isEmpty()) {
        return Collections.emptyList();
      }
    } else {
      // Map provided fleet names to IDs for the customer
      var fleetMap = getValidFleetIdsByCustomerAndFleets(fleetNames, customerId);
      if (fleetMap == null || fleetMap.isEmpty()) {
        return Collections.emptyList();
      }
      fleetIdList = new ArrayList<>(fleetMap.keySet());
    }

    Result<Record3<Integer, Integer, String>> result =
        dslContext
            .select(
                DSL.field(DSL.name("st", ColumnNames.ID), Integer.class),
                DSL.field(DSL.name("st", ColumnNames.FLEET_ID), Integer.class),
                DSL.field(DSL.name("st", ColumnNames.NAME), String.class))
            .from(STOCK_TYPE.as("st"))
            .where(DSL.field(DSL.name("st", ColumnNames.FLEET_ID)).in(fleetIdList))
            .fetch();

    return result.map(
        r ->
            new StockType(
                r.get(DSL.field(DSL.name("st", ColumnNames.ID), Integer.class)),
                r.get(DSL.field(DSL.name("st", ColumnNames.FLEET_ID), Integer.class)),
                r.get(DSL.field(DSL.name("st", ColumnNames.NAME), String.class))));
  }

  @Override
  public boolean existsTitle(String title, Integer customerId) {
    Result<Record1<String>> result =
        dslContext
            .select(DSL.field(ColumnNames.TITLE, String.class))
            .from(EVENT_PATTERN_TEMPLATE)
            .where(DSL.field(ColumnNames.TITLE).eq(title))
            .and(DSL.field(ColumnNames.CUSTOMER_ID).eq(customerId))
            .fetch();
    return !result.isEmpty();
  }

  @Override
  public boolean existsTitle(String title, Integer customerId, Long excludeTemplateId) {
    Result<Record1<String>> result =
        dslContext
            .select(DSL.field(ColumnNames.TITLE, String.class))
            .from(EVENT_PATTERN_TEMPLATE)
            .where(DSL.field(ColumnNames.TITLE).eq(title))
            .and(DSL.field(ColumnNames.CUSTOMER_ID).eq(customerId))
            .and(DSL.field(ColumnNames.ID).notEqual(excludeTemplateId))
            .fetch();
    return !result.isEmpty();
  }
}
