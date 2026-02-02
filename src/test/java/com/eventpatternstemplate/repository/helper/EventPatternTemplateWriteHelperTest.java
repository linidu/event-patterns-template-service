package com.eventpatternstemplate.repository.helper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.core.typesafe.ModuleConfiguration;
import com.eventpatternstemplate.config.constants.ColumnNames;
import com.eventpatternstemplate.config.constants.Constants;
import com.eventpatternstemplate.dto.EventPatternTemplateDto;
import com.eventpatternstemplate.repository.helper.EventPatternTemplateQueryHelper;
import com.eventpatternstemplate.repository.helper.EventPatternTemplateReadHelper;
import com.eventpatternstemplate.repository.helper.EventPatternTemplateWriteHelper;
import java.util.Collections;
import java.util.List;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EventPatternTemplateWriteHelperTest {

  @Mock(answer = Answers.RETURNS_DEEP_STUBS)
  private DSLContext dsl;

  @Mock private EventPatternTemplateReadHelper readHelper;

  @Mock private ModuleConfiguration mc;

  private EventPatternTemplateWriteHelper helper;

  @BeforeEach
  void setUp() {
    helper = new EventPatternTemplateWriteHelper(dsl, readHelper, mc);
  }

  // ==================== updateFleets Tests ====================

  @Test
  @DisplayName("Should delete missing fleets and insert new ones")
  void updateFleets_deletesMissingAndInsertsNew() {
    // Arrange
    when(mc.getQuery(Constants.DELETE_TEMPLATE_FLEETS_QUERY))
        .thenReturn(
            "DELETE FROM eventdb.event_pattern_template_fleet WHERE event_pattern_template_id = ? AND fleet_id IN (%s)");

    EventPatternTemplateWriteHelper spyHelper = spy(helper);

    Long tid = 100L;
    EventPatternTemplateDto existing = new EventPatternTemplateDto();
    EventPatternTemplateDto updated = new EventPatternTemplateDto();

    existing.setEpFleets(List.of(1, 2));
    updated.setId(tid);
    updated.setEpFleets(List.of(2, 3));

    doNothing().when(spyHelper).insertFleets(eq(tid), any(EventPatternTemplateDto.class));

    // Act
    spyHelper.updateFleets(existing, updated);

    // Assert
    ArgumentCaptor<EventPatternTemplateDto> captor =
        ArgumentCaptor.forClass(EventPatternTemplateDto.class);
    verify(spyHelper).insertFleets(eq(tid), captor.capture());

    EventPatternTemplateDto dtoForInsert = captor.getValue();
    assertNotNull(dtoForInsert);
    assertNotNull(dtoForInsert.getEpFleets());
    assertEquals(1, dtoForInsert.getEpFleets().size());
    assertEquals(3, dtoForInsert.getEpFleets().get(0));
  }

  @Test
  @DisplayName("Should handle null existing fleets during update")
  void updateFleets_handlesNullExistingFleets() {
    // Arrange
    EventPatternTemplateWriteHelper spyHelper = spy(helper);
    Long tid = 100L;
    EventPatternTemplateDto existing = new EventPatternTemplateDto();
    EventPatternTemplateDto updated = new EventPatternTemplateDto();

    existing.setEpFleets(null);
    updated.setId(tid);
    updated.setEpFleets(List.of(1, 2));

    when(mc.getQuery(Constants.DELETE_TEMPLATE_FLEETS_QUERY)).thenReturn("DELETE FROM ...");
    doNothing().when(spyHelper).insertFleets(eq(tid), any(EventPatternTemplateDto.class));

    // Act
    spyHelper.updateFleets(existing, updated);

    // Assert - should insert all items from updated
    verify(spyHelper).insertFleets(eq(tid), any(EventPatternTemplateDto.class));
  }

  @Test
  @DisplayName("Should handle empty fleet lists during update")
  void updateFleets_handlesEmptyLists() {
    // Arrange
    EventPatternTemplateWriteHelper spyHelper = spy(helper);
    Long tid = 100L;
    EventPatternTemplateDto existing = new EventPatternTemplateDto();
    EventPatternTemplateDto updated = new EventPatternTemplateDto();

    existing.setEpFleets(Collections.emptyList());
    updated.setId(tid);
    updated.setEpFleets(Collections.emptyList());

    when(mc.getQuery(Constants.DELETE_TEMPLATE_FLEETS_QUERY)).thenReturn("DELETE FROM ...");

    // Act
    spyHelper.updateFleets(existing, updated);

    // Assert - no inserts should happen
    verify(spyHelper, never()).insertFleets(eq(tid), any(EventPatternTemplateDto.class));
  }

  // ==================== insertFleets Tests ====================

  @Test
  @DisplayName("Should not execute when DTO is null")
  void insertFleets_nullNoop() {
    // Act
    helper.insertFleets(1L, null);

    // Assert
    verify(dsl, never()).resultQuery(anyString(), any());
  }

  @Test
  @DisplayName("Should not execute when fleet list is null")
  void insertFleets_nullFleetList() {
    // Arrange
    EventPatternTemplateDto dto = new EventPatternTemplateDto();
    dto.setEpFleets(null);

    // Act
    helper.insertFleets(1L, dto);

    // Assert
    verify(dsl, never()).resultQuery(anyString(), any());
  }

  @Test
  @DisplayName("Should not execute when fleet list is empty")
  void insertFleets_emptyFleetList() {
    // Arrange
    EventPatternTemplateDto dto = new EventPatternTemplateDto();
    dto.setEpFleets(Collections.emptyList());

    // Act
    helper.insertFleets(1L, dto);

    // Assert
    verify(dsl, never()).resultQuery(anyString(), any());
  }

  @Test
  @DisplayName("Should insert all fleets when list contains multiple items")
  void insertFleets_insertsMultipleFleets() {
    // Arrange
    Long templateId = 42L;
    String sql = "INSERT INTO fleet...";
    EventPatternTemplateDto dto = new EventPatternTemplateDto();
    dto.setEpFleets(List.of(1, 2, 3));

    when(mc.getQuery(Constants.INSERT_TEMPLATE_FLEET_QUERY)).thenReturn(sql);

    // Act
    helper.insertFleets(templateId, dto);

    // Assert
    verify(mc).getQuery(Constants.INSERT_TEMPLATE_FLEET_QUERY);
    // Verify that resultQuery was called for each fleet ID
    verify(dsl, times(3)).resultQuery(eq(sql), eq(templateId), anyInt());
    // Verify batch().execute() was called once (the actual implementation uses batch insert)
    verify(dsl.batch(anyList())).execute();
  }

  @Test
  @DisplayName("Should insert single fleet correctly")
  void insertFleets_insertsSingleFleet() {
    // Arrange
    Long templateId = 42L;
    String sql = "INSERT INTO fleet...";
    EventPatternTemplateDto dto = new EventPatternTemplateDto();
    dto.setEpFleets(List.of(5));

    when(mc.getQuery(Constants.INSERT_TEMPLATE_FLEET_QUERY)).thenReturn(sql);

    // Act
    helper.insertFleets(templateId, dto);

    // Assert
    verify(dsl, times(1)).resultQuery(eq(sql), eq(templateId), eq(5));
  }

  // ==================== insertConsistNumbers Tests ====================

  @Test
  @DisplayName("Should not execute when DTO is null for consist numbers")
  void insertConsistNumbers_nullNoop() {
    // Act
    helper.insertConsistNumbers(1L, null);

    // Assert
    verify(dsl, never()).resultQuery(anyString(), any());
  }

  @Test
  @DisplayName("Should not execute when consist list is null")
  void insertConsistNumbers_nullConsistList() {
    // Arrange
    EventPatternTemplateDto dto = new EventPatternTemplateDto();
    dto.setEpConsists(null);

    // Act
    helper.insertConsistNumbers(1L, dto);

    // Assert
    verify(dsl, never()).resultQuery(anyString(), any());
  }

  @Test
  @DisplayName("Should insert all consist numbers when list contains multiple items")
  void insertConsistNumbers_insertsMultipleConsists() {
    // Arrange
    Long templateId = 42L;
    String sql = "INSERT INTO consist...";
    EventPatternTemplateDto dto = new EventPatternTemplateDto();
    dto.setEpConsists(List.of(101, 102, 103));

    when(mc.getQuery(Constants.INSERT_TEMPLATE_CONSIST_QUERY)).thenReturn(sql);

    // Act
    helper.insertConsistNumbers(templateId, dto);

    // Assert
    verify(dsl, times(3)).resultQuery(eq(sql), eq(templateId), anyInt());
  }

  // ==================== insertStockItems Tests ====================

  @Test
  @DisplayName("Should not execute when DTO is null for stock items")
  void insertStockItems_nullNoop() {
    // Act
    helper.insertStockItems(1L, null);

    // Assert
    verify(dsl, never()).resultQuery(anyString(), any());
  }

  @Test
  @DisplayName("Should insert all stock items when list contains multiple items")
  void insertStockItems_insertsMultipleStocks() {
    // Arrange
    Long templateId = 42L;
    String sql = "INSERT INTO stock...";
    EventPatternTemplateDto dto = new EventPatternTemplateDto();
    dto.setEpStocks(List.of(201, 202, 203));

    when(mc.getQuery(Constants.INSERT_TEMPLATE_STOCK_QUERY)).thenReturn(sql);

    // Act
    helper.insertStockItems(templateId, dto);

    // Assert
    verify(dsl, times(3)).resultQuery(eq(sql), eq(templateId), anyInt());
  }

  @Test
  @DisplayName("Should handle empty stock list")
  void insertStockItems_emptyStockList() {
    // Arrange
    EventPatternTemplateDto dto = new EventPatternTemplateDto();
    dto.setEpStocks(Collections.emptyList());

    // Act
    helper.insertStockItems(1L, dto);

    // Assert
    verify(dsl, never()).resultQuery(anyString(), any());
  }

  // ==================== insertStockGroups Tests ====================

  @Test
  @DisplayName("Should not execute when DTO is null for stock groups")
  void insertStockGroups_nullNoop() {
    // Act
    helper.insertStockGroups(1L, null);

    // Assert
    verify(dsl, never()).resultQuery(anyString(), any());
  }

  @Test
  @DisplayName("Should insert all stock groups when list contains multiple items")
  void insertStockGroups_insertsMultipleStockGroups() {
    // Arrange
    Long templateId = 42L;
    String sql = "INSERT INTO stock_group...";
    EventPatternTemplateDto dto = new EventPatternTemplateDto();
    dto.setEpStockGroups(List.of(301, 302));

    when(mc.getQuery(Constants.INSERT_TEMPLATE_STOCK_GROUP_QUERY)).thenReturn(sql);

    // Act
    helper.insertStockGroups(templateId, dto);

    // Assert
    verify(dsl, times(2)).resultQuery(eq(sql), eq(templateId), anyInt());
  }

  // ==================== insertCategories Tests ====================

  @Test
  @DisplayName("Should not execute when DTO is null for categories")
  void insertCategories_nullNoop() {
    // Act
    helper.insertCategories(1L, null);

    // Assert
    verify(dsl, never()).resultQuery(anyString(), any());
  }

  @Test
  @DisplayName("Should insert all categories when list contains multiple items")
  void insertCategories_insertsMultipleCategories() {
    // Arrange
    Long templateId = 42L;
    String sql = "INSERT INTO category...";
    EventPatternTemplateDto dto = new EventPatternTemplateDto();
    dto.setEpCategories(List.of(401, 402, 403, 404));

    when(mc.getQuery(Constants.INSERT_TEMPLATE_CATEGORY_QUERY)).thenReturn(sql);

    // Act
    helper.insertCategories(templateId, dto);

    // Assert
    verify(dsl, times(4)).resultQuery(eq(sql), eq(templateId), anyInt());
  }

  // ==================== insertPriorities Tests ====================

  @Test
  @DisplayName("Should not execute when DTO is null for priorities")
  void insertPriorities_nullNoop() {
    // Act
    helper.insertPriorities(1L, null);

    // Assert
    verify(dsl, never()).resultQuery(anyString(), any());
  }

  @Test
  @DisplayName("Should insert all priorities when list contains multiple items")
  void insertPriorities_insertsMultiplePriorities() {
    // Arrange
    Long templateId = 42L;
    String sql = "INSERT INTO priority...";
    EventPatternTemplateDto dto = new EventPatternTemplateDto();
    dto.setEpPriorities(List.of(1, 2, 3));

    when(mc.getQuery(Constants.INSERT_TEMPLATE_PRIORITY_QUERY)).thenReturn(sql);

    // Act
    helper.insertPriorities(templateId, dto);

    // Assert
    verify(dsl, times(3)).resultQuery(eq(sql), eq(templateId), anyInt());
  }

  // ==================== insertEventTemplates Tests ====================

  @Test
  @DisplayName("Should not execute when DTO is null for event templates")
  void insertEventTemplates_nullNoop() {
    // Act
    helper.insertEventTemplates(1L, null);

    // Assert
    verify(dsl, never()).resultQuery(anyString(), any());
  }

  @Test
  @DisplayName("Should insert all event templates when list contains multiple items")
  void insertEventTemplates_insertsMultipleEventTemplates() {
    // Arrange
    Long templateId = 42L;
    String sql = "INSERT INTO event_template...";
    EventPatternTemplateDto dto = new EventPatternTemplateDto();
    dto.setEpEventTemplates(List.of(501, 502));

    when(mc.getQuery(Constants.INSERT_TEMPLATE_EVENT_TEMPLATE_QUERY)).thenReturn(sql);

    // Act
    helper.insertEventTemplates(templateId, dto);

    // Assert
    verify(dsl, times(2)).resultQuery(eq(sql), eq(templateId), anyInt());
  }

  // ==================== insertLocations Tests ====================

  @Test
  @DisplayName("Should not execute when DTO is null for locations")
  void insertLocations_nullNoop() {
    // Act
    helper.insertLocations(1L, null);

    // Assert
    verify(dsl, never()).resultQuery(anyString(), any());
  }

  @Test
  @DisplayName("Should insert all locations when list contains multiple items")
  void insertLocations_insertsMultipleLocations() {
    // Arrange
    Long templateId = 42L;
    String sql = "INSERT INTO location...";
    EventPatternTemplateDto dto = new EventPatternTemplateDto();
    dto.setEpLocations(List.of(601, 602, 603));

    when(mc.getQuery(Constants.INSERT_TEMPLATE_LOCATION_QUERY)).thenReturn(sql);

    // Act
    helper.insertLocations(templateId, dto);

    // Assert
    verify(dsl, times(3)).resultQuery(eq(sql), eq(templateId), anyInt());
  }

  // ==================== insertMileposts Tests ====================

  @Test
  @DisplayName("Should not execute when DTO is null for mileposts")
  void insertMileposts_nullNoop() {
    // Act
    helper.insertMileposts(1L, null);

    // Assert
    verify(dsl, never()).resultQuery(anyString(), any());
  }

  @Test
  @DisplayName("Should insert all mileposts when list contains multiple items")
  void insertMileposts_insertsMultipleMileposts() {
    // Arrange
    Long templateId = 42L;
    String sql = "INSERT INTO milepost...";
    EventPatternTemplateDto dto = new EventPatternTemplateDto();
    dto.setEpMileposts(List.of(701, 702));

    when(mc.getQuery(Constants.INSERT_TEMPLATE_MILEPOST_QUERY)).thenReturn(sql);

    // Act
    helper.insertMileposts(templateId, dto);

    // Assert
    verify(dsl, times(2)).resultQuery(eq(sql), eq(templateId), anyInt());
  }

  // ==================== loadAllowedStockTypes Tests ====================

  @Test
  @DisplayName("Should load and categorize stock types correctly")
  void loadAllowedStockTypes_categorizesCorrectly() {
    // Arrange
    Integer customerId = 1;
    String sql = "SELECT id, name FROM stock_type...";

    Record record1 = mock(Record.class);
    Record record2 = mock(Record.class);
    Record record3 = mock(Record.class);

    when(record1.get(any(org.jooq.Field.class)))
        .thenAnswer(
            invocation -> {
              org.jooq.Field<?> field = invocation.getArgument(0);
              if (field.getName().equals(ColumnNames.ID)) return 1L;
              if (field.getName().equals(ColumnNames.NAME)) return "Unit";
              return null;
            });

    when(record2.get(any(org.jooq.Field.class)))
        .thenAnswer(
            invocation -> {
              org.jooq.Field<?> field = invocation.getArgument(0);
              if (field.getName().equals(ColumnNames.ID)) return 2L;
              if (field.getName().equals(ColumnNames.NAME)) return "Vehicle";
              return null;
            });

    when(record3.get(any(org.jooq.Field.class)))
        .thenAnswer(
            invocation -> {
              org.jooq.Field<?> field = invocation.getArgument(0);
              if (field.getName().equals(ColumnNames.ID)) return 3L;
              if (field.getName().equals(ColumnNames.NAME)) return "Loco";
              return null;
            });

    Result<Record> result = mock(Result.class);
    List<Record> records = List.of(record1, record2, record3);
    when(result.iterator()).thenReturn(records.iterator());

    when(mc.getQuery(Constants.GET_STOCK_TYPES_FOR_CATEGORIZATION_QUERY)).thenReturn(sql);
    when(dsl.resultQuery(sql, customerId).fetch()).thenReturn(result);

    // Act
    EventPatternTemplateQueryHelper.StockTypeLookup lookup =
        helper.loadAllowedStockTypes(customerId);

    // Assert
    assertNotNull(lookup);
    assertEquals(1, lookup.getUnitTypeIds().size());
    assertEquals(1, lookup.getVehicleTypeIds().size());
    assertEquals(1, lookup.getLocoTypeIds().size());
    assertEquals(3, lookup.getAllowedTypeIds().size());
  }

  @Test
  @DisplayName("Should skip null stock type names")
  void loadAllowedStockTypes_skipsNullNames() {
    // Arrange
    Integer customerId = 1;
    String sql = "SELECT id, name FROM stock_type...";

    Record record1 = mock(Record.class);
    Record record2 = mock(Record.class);

    when(record1.get(any(org.jooq.Field.class)))
        .thenAnswer(
            invocation -> {
              org.jooq.Field<?> field = invocation.getArgument(0);
              if (field.getName().equals(ColumnNames.ID)) return 1L;
              if (field.getName().equals(ColumnNames.NAME)) return null;
              return null;
            });

    when(record2.get(any(org.jooq.Field.class)))
        .thenAnswer(
            invocation -> {
              org.jooq.Field<?> field = invocation.getArgument(0);
              if (field.getName().equals(ColumnNames.ID)) return 2L;
              if (field.getName().equals(ColumnNames.NAME)) return "Unit";
              return null;
            });

    Result<Record> result = mock(Result.class);
    List<Record> records = List.of(record1, record2);
    when(result.iterator()).thenReturn(records.iterator());

    when(mc.getQuery(Constants.GET_STOCK_TYPES_FOR_CATEGORIZATION_QUERY)).thenReturn(sql);
    when(dsl.resultQuery(sql, customerId).fetch()).thenReturn(result);

    // Act
    EventPatternTemplateQueryHelper.StockTypeLookup lookup =
        helper.loadAllowedStockTypes(customerId);

    // Assert
    assertNotNull(lookup);
    assertEquals(1, lookup.getUnitTypeIds().size());
    assertEquals(1, lookup.getAllowedTypeIds().size());
  }

  @Test
  @DisplayName("Should skip null stock type IDs")
  void loadAllowedStockTypes_skipsNullIds() {
    // Arrange
    Integer customerId = 1;
    String sql = "SELECT id, name FROM stock_type...";

    Record record1 = mock(Record.class);
    Record record2 = mock(Record.class);

    when(record1.get(any(org.jooq.Field.class)))
        .thenAnswer(
            invocation -> {
              org.jooq.Field<?> field = invocation.getArgument(0);
              if (field.getName().equals(ColumnNames.ID)) return null;
              if (field.getName().equals(ColumnNames.NAME)) return "Unit";
              return null;
            });

    when(record2.get(any(org.jooq.Field.class)))
        .thenAnswer(
            invocation -> {
              org.jooq.Field<?> field = invocation.getArgument(0);
              if (field.getName().equals(ColumnNames.ID)) return 2L;
              if (field.getName().equals(ColumnNames.NAME)) return "Vehicle";
              return null;
            });

    Result<Record> result = mock(Result.class);
    List<Record> records = List.of(record1, record2);
    when(result.iterator()).thenReturn(records.iterator());

    when(mc.getQuery(Constants.GET_STOCK_TYPES_FOR_CATEGORIZATION_QUERY)).thenReturn(sql);
    when(dsl.resultQuery(sql, customerId).fetch()).thenReturn(result);

    // Act
    EventPatternTemplateQueryHelper.StockTypeLookup lookup =
        helper.loadAllowedStockTypes(customerId);

    // Assert
    assertNotNull(lookup);
    assertEquals(1, lookup.getVehicleTypeIds().size());
    assertEquals(1, lookup.getAllowedTypeIds().size());
  }

  @Test
  @DisplayName("Should handle case-insensitive stock type names")
  void loadAllowedStockTypes_handlesCaseInsensitive() {
    // Arrange
    Integer customerId = 1;
    String sql = "SELECT id, name FROM stock_type...";

    Record record1 = mock(Record.class);
    Record record2 = mock(Record.class);
    Record record3 = mock(Record.class);

    when(record1.get(any(org.jooq.Field.class)))
        .thenAnswer(
            invocation -> {
              org.jooq.Field<?> field = invocation.getArgument(0);
              if (field.getName().equals(ColumnNames.ID)) return 1L;
              if (field.getName().equals(ColumnNames.NAME)) return "UNIT";
              return null;
            });

    when(record2.get(any(org.jooq.Field.class)))
        .thenAnswer(
            invocation -> {
              org.jooq.Field<?> field = invocation.getArgument(0);
              if (field.getName().equals(ColumnNames.ID)) return 2L;
              if (field.getName().equals(ColumnNames.NAME)) return "VeHiClE";
              return null;
            });

    when(record3.get(any(org.jooq.Field.class)))
        .thenAnswer(
            invocation -> {
              org.jooq.Field<?> field = invocation.getArgument(0);
              if (field.getName().equals(ColumnNames.ID)) return 3L;
              if (field.getName().equals(ColumnNames.NAME)) return "loco";
              return null;
            });

    Result<Record> result = mock(Result.class);
    List<Record> records = List.of(record1, record2, record3);
    when(result.iterator()).thenReturn(records.iterator());

    when(mc.getQuery(Constants.GET_STOCK_TYPES_FOR_CATEGORIZATION_QUERY)).thenReturn(sql);
    when(dsl.resultQuery(sql, customerId).fetch()).thenReturn(result);

    // Act
    EventPatternTemplateQueryHelper.StockTypeLookup lookup =
        helper.loadAllowedStockTypes(customerId);

    // Assert
    assertNotNull(lookup);
    assertEquals(1, lookup.getUnitTypeIds().size());
    assertEquals(1, lookup.getVehicleTypeIds().size());
    assertEquals(1, lookup.getLocoTypeIds().size());
  }

  @Test
  @DisplayName("Should skip duplicate stock type IDs")
  void loadAllowedStockTypes_skipsDuplicateIds() {
    // Arrange
    Integer customerId = 1;
    String sql = "SELECT id, name FROM stock_type...";

    Record record1 = mock(Record.class);
    Record record2 = mock(Record.class);

    when(record1.get(any(org.jooq.Field.class)))
        .thenAnswer(
            invocation -> {
              org.jooq.Field<?> field = invocation.getArgument(0);
              if (field.getName().equals(ColumnNames.ID)) return 1L;
              if (field.getName().equals(ColumnNames.NAME)) return "Unit";
              return null;
            });

    when(record2.get(any(org.jooq.Field.class)))
        .thenAnswer(
            invocation -> {
              org.jooq.Field<?> field = invocation.getArgument(0);
              if (field.getName().equals(ColumnNames.ID)) return 1L;
              if (field.getName().equals(ColumnNames.NAME)) return "Vehicle";
              return null;
            });

    Result<Record> result = mock(Result.class);
    List<Record> records = List.of(record1, record2);
    when(result.iterator()).thenReturn(records.iterator());

    when(mc.getQuery(Constants.GET_STOCK_TYPES_FOR_CATEGORIZATION_QUERY)).thenReturn(sql);
    when(dsl.resultQuery(sql, customerId).fetch()).thenReturn(result);

    // Act
    EventPatternTemplateQueryHelper.StockTypeLookup lookup =
        helper.loadAllowedStockTypes(customerId);

    // Assert
    assertNotNull(lookup);
    // Should only process the first occurrence
    assertEquals(1, lookup.getUnitTypeIds().size());
    assertEquals(0, lookup.getVehicleTypeIds().size());
    assertEquals(1, lookup.getAllowedTypeIds().size());
  }

  @Test
  @DisplayName("Should return empty lookup when no stock types found")
  void loadAllowedStockTypes_emptyResult() {
    // Arrange
    Integer customerId = 1;
    String sql = "SELECT id, name FROM stock_type...";

    Result<Record> result = mock(Result.class);
    when(result.iterator()).thenReturn(Collections.emptyIterator());

    when(mc.getQuery(Constants.GET_STOCK_TYPES_FOR_CATEGORIZATION_QUERY)).thenReturn(sql);
    when(dsl.resultQuery(sql, customerId).fetch()).thenReturn(result);

    // Act
    EventPatternTemplateQueryHelper.StockTypeLookup lookup =
        helper.loadAllowedStockTypes(customerId);

    // Assert
    assertNotNull(lookup);
    assertTrue(lookup.getUnitTypeIds().isEmpty());
    assertTrue(lookup.getVehicleTypeIds().isEmpty());
    assertTrue(lookup.getLocoTypeIds().isEmpty());
    assertTrue(lookup.getAllowedTypeIds().isEmpty());
  }
}
