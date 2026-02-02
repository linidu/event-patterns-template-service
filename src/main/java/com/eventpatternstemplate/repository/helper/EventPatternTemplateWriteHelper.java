package com.eventpatternstemplate.repository.helper;

import com.core.typesafe.ModuleConfiguration;
import com.eventpatternstemplate.config.constants.ColumnNames;
import com.eventpatternstemplate.config.constants.Constants;
import com.eventpatternstemplate.dto.EventPatternTemplateDto;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Component;

/**
 * Helper class for write operations related to EventPatternsTemplate repository. Contains all the
 * methods for inserting and updating event pattern template entities.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventPatternTemplateWriteHelper {

  private final DSLContext dslContext;
  private final EventPatternTemplateReadHelper readHelper;
  private final ModuleConfiguration mc;

  public EventPatternTemplateQueryHelper.StockTypeLookup loadAllowedStockTypes(Integer customerId) {
    EventPatternTemplateQueryHelper.StockTypeLookup lookup =
        new EventPatternTemplateQueryHelper.StockTypeLookup();

    Field<Long> typeIdCol = DSL.field(ColumnNames.ID, Long.class);
    Field<String> typeNameCol = DSL.field(ColumnNames.NAME, String.class);

    String sql = mc.getQuery(Constants.GET_STOCK_TYPES_FOR_CATEGORIZATION_QUERY);
    var records = dslContext.resultQuery(sql, customerId).fetch();

    // Use sets to track which IDs we've already processed
    Set<Integer> processedIds = new HashSet<>();

    for (Record r : records) {
      String name = r.get(typeNameCol);
      Long idLong = r.get(typeIdCol);
      Integer id = (idLong != null) ? idLong.intValue() : null;

      if (name == null || id == null || processedIds.contains(id)) {
        continue; // Skip null values and already processed IDs
      }

      processedIds.add(id); // Mark this ID as processed

      switch (name.toLowerCase()) {
        case Constants.UNIT:
          lookup.unitTypeIds.add(id);
          lookup.allowedTypeIds.add(id);
          break;
        case Constants.VEHICLE:
          lookup.vehicleTypeIds.add(id);
          lookup.allowedTypeIds.add(id);
          break;
        case Constants.LOCO:
          lookup.locoTypeIds.add(id);
          lookup.allowedTypeIds.add(id);
          break;
        default:
          log.warn("Unexpected stock type: {}", name.toLowerCase());
          break;
      }
    }
    return lookup;
  }

  private boolean isAllowedStockType(Integer stockTypeId, Set<Integer> allowedTypeIds) {
    return stockTypeId != null && allowedTypeIds.contains(stockTypeId);
  }

  /**
   * Generic method to batch insert related entities for a template. This eliminates duplicate code
   * across all insert methods.
   *
   * @param templateId the template ID
   * @param entityIds list of entity IDs to insert
   * @param queryKey the query key to fetch the SQL statement
   * @param entityName name of the entity type (for logging)
   */
  private void batchInsertEntities(
      Long templateId, List<Integer> entityIds, String queryKey, String entityName) {
    if (entityIds == null || entityIds.isEmpty()) {
      return;
    }

    String sql = mc.getQuery(queryKey);
    var batch =
        dslContext.batch(
            entityIds.stream()
                .map(entityId -> dslContext.resultQuery(sql, templateId, entityId))
                .collect(Collectors.toList()));
    batch.execute();
    log.debug("Batch inserted {} {} for template {}", entityIds.size(), entityName, templateId);
  }

  /**
   * Insert fleets for a template using batch operation.
   *
   * @param templateId the template ID
   * @param eptDto the event pattern template DTO containing validated fleet data with IDs
   */
  public void insertFleets(Long templateId, EventPatternTemplateDto eptDto) {
    if (eptDto != null) {
      batchInsertEntities(
          templateId, eptDto.getEpFleets(), Constants.INSERT_TEMPLATE_FLEET_QUERY, "fleets");
    }
  }

  /**
   * Insert train IDs for a template using batch operation.
   *
   * @param templateId the template ID
   * @param eptDto the event pattern template DTO
   */
  public void insertConsistNumbers(Long templateId, EventPatternTemplateDto eptDto) {
    if (eptDto != null) {
      batchInsertEntities(
          templateId, eptDto.getEpConsists(), Constants.INSERT_TEMPLATE_CONSIST_QUERY, "consists");
    }
  }

  /**
   * Insert stock items for a template using batch operation.
   *
   * @param templateId the template ID
   * @param eptDto the event pattern template DTO
   */
  public void insertStockItems(Long templateId, EventPatternTemplateDto eptDto) {
    if (eptDto != null) {
      batchInsertEntities(
          templateId, eptDto.getEpStocks(), Constants.INSERT_TEMPLATE_STOCK_QUERY, "stocks");
    }
  }

  /**
   * Insert stock groups for a template using batch operation.
   *
   * @param templateId the template ID
   * @param eptDto the event pattern template DTO
   */
  public void insertStockGroups(Long templateId, EventPatternTemplateDto eptDto) {
    if (eptDto != null) {
      batchInsertEntities(
          templateId,
          eptDto.getEpStockGroups(),
          Constants.INSERT_TEMPLATE_STOCK_GROUP_QUERY,
          "stock groups");
    }
  }

  /**
   * Insert categories for a template using batch operation.
   *
   * @param templateId the template ID
   * @param eptDto the event pattern template DTO
   */
  public void insertCategories(Long templateId, EventPatternTemplateDto eptDto) {
    if (eptDto != null) {
      batchInsertEntities(
          templateId,
          eptDto.getEpCategories(),
          Constants.INSERT_TEMPLATE_CATEGORY_QUERY,
          "categories");
    }
  }

  /**
   * Insert priorities for a template using batch operation.
   *
   * @param templateId the template ID
   * @param eptDto the event pattern template DTO
   */
  public void insertPriorities(Long templateId, EventPatternTemplateDto eptDto) {
    if (eptDto != null) {
      batchInsertEntities(
          templateId,
          eptDto.getEpPriorities(),
          Constants.INSERT_TEMPLATE_PRIORITY_QUERY,
          "priorities");
    }
  }

  /**
   * Insert event templates for a template using batch operation.
   *
   * @param templateId the template ID
   * @param eptDto the event pattern template DTO
   */
  public void insertEventTemplates(Long templateId, EventPatternTemplateDto eptDto) {
    if (eptDto != null) {
      batchInsertEntities(
          templateId,
          eptDto.getEpEventTemplates(),
          Constants.INSERT_TEMPLATE_EVENT_TEMPLATE_QUERY,
          "event templates");
    }
  }

  /**
   * Insert locations for a template using batch operation.
   *
   * @param templateId the template ID
   * @param eptDto the event pattern template DTO
   */
  public void insertLocations(Long templateId, EventPatternTemplateDto eptDto) {
    if (eptDto != null) {
      batchInsertEntities(
          templateId,
          eptDto.getEpLocations(),
          Constants.INSERT_TEMPLATE_LOCATION_QUERY,
          "locations");
    }
  }

  /**
   * Insert mileposts for a template using batch operation.
   *
   * @param templateId the template ID
   * @param eptDto the event pattern template DTO
   */
  public void insertMileposts(Long templateId, EventPatternTemplateDto eptDto) {
    if (eptDto != null) {
      batchInsertEntities(
          templateId,
          eptDto.getEpMileposts(),
          Constants.INSERT_TEMPLATE_MILEPOST_QUERY,
          "mileposts");
    }
  }

  /**
   * Update fleets for a template.
   *
   * @param existingTemplate the existing template DTO
   * @param updatedTemplate the updated template DTO
   */
  public void updateFleets(
      EventPatternTemplateDto existingTemplate, EventPatternTemplateDto updatedTemplate) {
    updateItems(
        updatedTemplate.getId(),
        existingTemplate.getEpFleets(),
        updatedTemplate.getEpFleets(),
        mc.getQuery(Constants.DELETE_TEMPLATE_FLEETS_QUERY),
        EventPatternTemplateDto::setEpFleets,
        this::insertFleets,
        "fleets");
  }

  /**
   * Update consist numbers for a template.
   *
   * @param existingTemplate the existing template DTO
   * @param updatedTemplate the updated template DTO
   */
  public void updateConsistNumbers(
      EventPatternTemplateDto existingTemplate, EventPatternTemplateDto updatedTemplate) {
    updateItems(
        updatedTemplate.getId(),
        existingTemplate.getEpConsists(),
        updatedTemplate.getEpConsists(),
        mc.getQuery(Constants.DELETE_TEMPLATE_CONSIST_QUERY),
        EventPatternTemplateDto::setEpConsists,
        this::insertConsistNumbers,
        "consists");
  }

  /**
   * Update stock groups for a template.
   *
   * @param existingTemplate the existing template DTO
   * @param updatedTemplate the updated template DTO
   */
  public void updateStockGroups(
      EventPatternTemplateDto existingTemplate, EventPatternTemplateDto updatedTemplate) {
    updateItems(
        updatedTemplate.getId(),
        existingTemplate.getEpStockGroups(),
        updatedTemplate.getEpStockGroups(),
        mc.getQuery(Constants.DELETE_TEMPLATE_STOCK_GROUPS_QUERY),
        EventPatternTemplateDto::setEpStockGroups,
        this::insertStockGroups,
        "stock groups");
  }

  /**
   * Update categories for a template.
   *
   * @param existingTemplate the existing template DTO
   * @param updatedTemplate the updated template DTO
   */
  public void updateCategories(
      EventPatternTemplateDto existingTemplate, EventPatternTemplateDto updatedTemplate) {
    updateItems(
        updatedTemplate.getId(),
        existingTemplate.getEpCategories(),
        updatedTemplate.getEpCategories(),
        mc.getQuery(Constants.DELETE_TEMPLATE_CATEGORIES_QUERY),
        EventPatternTemplateDto::setEpCategories,
        this::insertCategories,
        "categories");
  }

  /**
   * Update priorities for a template.
   *
   * @param existingTemplate the existing template DTO
   * @param updatedTemplate the updated template DTO
   */
  public void updatePriorities(
      EventPatternTemplateDto existingTemplate, EventPatternTemplateDto updatedTemplate) {
    updateItems(
        updatedTemplate.getId(),
        existingTemplate.getEpPriorities(),
        updatedTemplate.getEpPriorities(),
        mc.getQuery(Constants.DELETE_TEMPLATE_PRIORITIES_QUERY),
        EventPatternTemplateDto::setEpPriorities,
        this::insertPriorities,
        "priorities");
  }

  /**
   * Update event templates for a template.
   *
   * @param existingTemplate the existing template DTO
   * @param updatedTemplate the updated template DTO
   */
  public void updateEventTemplates(
      EventPatternTemplateDto existingTemplate, EventPatternTemplateDto updatedTemplate) {
    updateItems(
        updatedTemplate.getId(),
        existingTemplate.getEpEventTemplates(),
        updatedTemplate.getEpEventTemplates(),
        mc.getQuery(Constants.DELETE_TEMPLATE_EVENT_TEMPLATES_QUERY),
        EventPatternTemplateDto::setEpEventTemplates,
        this::insertEventTemplates,
        "event templates");
  }

  /**
   * Update locations for a template.
   *
   * @param existingTemplate the existing template DTO
   * @param updatedTemplate the updated template DTO
   */
  public void updateLocations(
      EventPatternTemplateDto existingTemplate, EventPatternTemplateDto updatedTemplate) {
    updateItems(
        updatedTemplate.getId(),
        existingTemplate.getEpLocations(),
        updatedTemplate.getEpLocations(),
        mc.getQuery(Constants.DELETE_TEMPLATE_LOCATIONS_QUERY),
        EventPatternTemplateDto::setEpLocations,
        this::insertLocations,
        "locations");
  }

  /**
   * Update mileposts for a template.
   *
   * @param existingTemplate the existing template DTO
   * @param updatedTemplate the updated template DTO
   */
  public void updateMileposts(
      EventPatternTemplateDto existingTemplate, EventPatternTemplateDto updatedTemplate) {
    updateItems(
        updatedTemplate.getId(),
        existingTemplate.getEpMileposts(),
        updatedTemplate.getEpMileposts(),
        mc.getQuery(Constants.DELETE_TEMPLATE_MILEPOSTS_QUERY),
        EventPatternTemplateDto::setEpMileposts,
        this::insertMileposts,
        "mileposts");
  }

  /**
   * Update stocks for a template.
   *
   * @param existingTemplate the existing template
   * @param updatedTemplate the updated template
   */
  public void updateStocks(
      EventPatternTemplateDto existingTemplate, EventPatternTemplateDto updatedTemplate) {

    Long templateId = updatedTemplate.getId();
    Integer customerId = updatedTemplate.getCustomerId();
    // Load allowed stock types
    EventPatternTemplateQueryHelper.StockTypeLookup stockTypes = loadAllowedStockTypes(customerId);

    // Get all existing stocks and categorize them by type
    List<Integer> existingStockIds = existingTemplate.getEpStocks();
    List<Integer> existingUnitIds = new ArrayList<>();
    List<Integer> existingVehicleIds = new ArrayList<>();
    List<Integer> existingLocoIds = new ArrayList<>();

    Integer existingUnitTypeId = null;
    Integer existingVehicleTypeId = null;
    Integer existingLocoTypeId = null;

    if (existingStockIds != null) {
      Map<Integer, Integer> stockInfo = readHelper.getStockInfoById(existingStockIds);
      for (Integer stockId : existingStockIds) {
        Integer stockTypeId = stockInfo.get(stockId);

        if (!isAllowedStockType(stockTypeId, stockTypes.getAllowedTypeIds())) {
          log.warn(
              "Skipping existing stock categorization due to unknown stock_type_id: {} for stock_id: {}",
              stockTypeId,
              stockId);
          continue;
        }

        if (stockTypes.getUnitTypeIds().contains(stockTypeId)) {
          existingUnitIds.add(stockId);
          existingUnitTypeId = stockTypeId;
        } else if (stockTypes.getVehicleTypeIds().contains(stockTypeId)) {
          existingVehicleIds.add(stockId);
          existingVehicleTypeId = stockTypeId;
        } else if (stockTypes.getLocoTypeIds().contains(stockTypeId)) {
          existingLocoIds.add(stockId);
          existingLocoTypeId = stockTypeId;
        }
      }
    }

    // Create lists for updated stocks
    List<Integer> updatedUnitIds = new ArrayList<>();
    List<Integer> updatedVehicleIds = new ArrayList<>();
    List<Integer> updatedLocoIds = new ArrayList<>();

    Integer updatedUnitTypeId = null;
    Integer updatedVehicleTypeId = null;
    Integer updatedLocoTypeId = null;

    // Categorize stocks from the main stocks list by type
    List<Integer> mainStockIds = updatedTemplate.getEpStocks();
    if (mainStockIds != null) {
      Map<Integer, Integer> updatingStockInfo = readHelper.getStockInfoById(mainStockIds);

      for (Integer stockId : mainStockIds) {
        Integer stockTypeId = updatingStockInfo.get(stockId);
        if (!isAllowedStockType(stockTypeId, stockTypes.getAllowedTypeIds())) {
          log.warn(
              "Skipping update stock categorization due to unknown stock_type_id: {} for stock_id: {}",
              stockTypeId,
              stockId);
          continue;
        }

        if (stockTypes.getUnitTypeIds().contains(stockTypeId)) {
          updatedUnitIds.add(stockId);
          updatedUnitTypeId = stockTypeId;
        } else if (stockTypes.getVehicleTypeIds().contains(stockTypeId)) {
          updatedVehicleIds.add(stockId);
          updatedVehicleTypeId = stockTypeId;
        } else if (stockTypes.getLocoTypeIds().contains(stockTypeId)) {
          updatedLocoIds.add(stockId);
          updatedLocoTypeId = stockTypeId;
        }
      }
    }

    log.debug(
        "Existing stocks - Units: {}, Vehicles: {}, Locos: {}",
        existingUnitIds.size(),
        existingVehicleIds.size(),
        existingLocoIds.size());
    log.debug(
        "Updated stocks - Units: {}, Vehicles: {}, Locos: {}",
        updatedUnitIds.size(),
        updatedVehicleIds.size(),
        updatedLocoIds.size());

    // Process units - use the type ID from the actual items
    if (!updatedUnitIds.isEmpty() || !existingUnitIds.isEmpty()) {
      Integer unitTypeId = null;
      if (!updatedUnitIds.isEmpty()) {
        unitTypeId = updatedUnitTypeId;
      } else {
        unitTypeId = existingUnitTypeId;
      }
      if (stockTypes.getUnitTypeIds().contains(unitTypeId)) {
        processStockTypeChangesForType(templateId, existingUnitIds, updatedUnitIds, unitTypeId);
      }
    }

    // Process vehicles
    if (!updatedVehicleIds.isEmpty() || !existingVehicleIds.isEmpty()) {
      Integer vehicleTypeId = null;
      if (!updatedVehicleIds.isEmpty()) {
        vehicleTypeId = updatedVehicleTypeId;
      } else {
        vehicleTypeId = existingVehicleTypeId;
      }
      if (stockTypes.getVehicleTypeIds().contains(vehicleTypeId)) {
        processStockTypeChangesForType(
            templateId, existingVehicleIds, updatedVehicleIds, vehicleTypeId);
      }
    }

    // Process locos
    if (!updatedLocoIds.isEmpty() || !existingLocoIds.isEmpty()) {
      Integer locoTypeId = null;
      if (!updatedLocoIds.isEmpty()) {
        locoTypeId = updatedLocoTypeId;
      } else {
        locoTypeId = existingLocoTypeId;
      }
      if (stockTypes.getLocoTypeIds().contains(locoTypeId)) {
        processStockTypeChangesForType(templateId, existingLocoIds, updatedLocoIds, locoTypeId);
      }
    }

    log.debug("Finished updateStocks for templateId: {}", templateId);
  }

  private void processStockTypeChangesForType(
      Long templateId, List<Integer> existingItems, List<Integer> updatedItems, int stockType) {

    // Extract stock IDs for this specific type
    Set<Integer> existingStocks = new HashSet<>(existingItems);
    Set<Integer> updatedStocks = new HashSet<>(updatedItems);

    // Find items of this type to delete
    Set<Integer> stocksToDelete = new HashSet<>(existingStocks);
    stocksToDelete.removeAll(updatedStocks);

    // Find items to insert
    List<Integer> itemsToInsert =
        updatedItems.stream().filter(stockId -> !existingStocks.contains(stockId)).toList();

    // Delete items that are no longer needed (only of this specific type) using batch
    if (!stocksToDelete.isEmpty()) {
      String sql = mc.getQuery(Constants.DELETE_TEMPLATE_STOCKS_QUERY);
      var batch =
          dslContext.batch(
              stocksToDelete.stream()
                  .map(stockId -> dslContext.resultQuery(sql, templateId, stockId))
                  .collect(Collectors.toList()));
      batch.execute();
      log.debug(
          "Batch deleted {} stocks of type {} for template {}",
          stocksToDelete.size(),
          stockType,
          templateId);
    }

    // Insert new items using batch operation
    if (!itemsToInsert.isEmpty()) {
      String sql = mc.getQuery(Constants.INSERT_TEMPLATE_STOCK_QUERY);
      var batch =
          dslContext.batch(
              itemsToInsert.stream()
                  .map(stockId -> dslContext.resultQuery(sql, templateId, stockId))
                  .collect(Collectors.toList()));
      batch.execute();
      log.debug(
          "Batch inserted {} stocks of type {} for template {}",
          itemsToInsert.size(),
          stockType,
          templateId);
    }
  }

  /**
   * Common method to update integer-based items (like fleets, consists, etc.) for a template. This
   * follows the new approach where we work directly with Integer IDs
   *
   * @param templateId The template ID
   * @param existingIds The list of existing item IDs
   * @param updatedIds The list of updated item IDs
   * @param deleteQuery The SQL query for delete operation (must support IN clause with
   *     placeholders)
   * @param dtoSetter Function to set the IDs on the DTO (e.g.,
   *     EventPatternTemplateDto::setEpFleets)
   * @param inserter Function to insert new items (accepts templateId and EventPatternTemplateDto)
   * @param entityName Name of the entity type (for logging)
   */
  private void updateItems(
      Long templateId,
      List<Integer> existingIds,
      List<Integer> updatedIds,
      String deleteQuery,
      BiConsumer<EventPatternTemplateDto, List<Integer>> dtoSetter,
      BiConsumer<Long, EventPatternTemplateDto> inserter,
      String entityName) {

    if (existingIds == null && updatedIds == null) {
      return;
    }

    List<Integer> existing = existingIds != null ? existingIds : new ArrayList<>();
    List<Integer> updated = updatedIds != null ? updatedIds : new ArrayList<>();

    // Convert to sets for easier comparison
    Set<Integer> existingValues = new HashSet<>(existing);
    Set<Integer> updatedValues = new HashSet<>(updated);

    // Find IDs to delete (exist in existing but not in updated)
    Set<Integer> idsToDelete = new HashSet<>(existingValues);
    idsToDelete.removeAll(updatedValues);

    // Find IDs to insert (exist in updated but not in existing)
    List<Integer> idsToInsert =
        updated.stream().filter(id -> !existingValues.contains(id)).collect(Collectors.toList());

    // Delete items that are no longer needed
    if (!idsToDelete.isEmpty()) {
      List<Integer> idsToDeleteList = new ArrayList<>(idsToDelete);
      String placeholders = String.join(", ", idsToDeleteList.stream().map(i -> "?").toList());
      String sql = String.format(deleteQuery, placeholders);

      List<Object> params = new ArrayList<>();
      params.add(templateId);
      params.addAll(idsToDeleteList);

      dslContext.resultQuery(sql, params.toArray()).execute();
      log.debug("Deleted {} {} with IDs: {}", idsToDelete.size(), entityName, idsToDeleteList);
    }

    // Insert new items
    if (!idsToInsert.isEmpty()) {
      EventPatternTemplateDto dtoForInsert = new EventPatternTemplateDto();
      dtoSetter.accept(dtoForInsert, idsToInsert);
      inserter.accept(templateId, dtoForInsert);
      log.debug("Inserted {} new {}", idsToInsert.size(), entityName);
    }
  }
}
