package com.eventpatternstemplate.repository;

import static com.eventpatternstemplate.config.constants.Constants.GET_TEMPLATE_BY_NAME_QUERY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.core.typesafe.ModuleConfiguration;
import com.eventpatternstemplate.dto.EventPatternTemplateDto;
import com.eventpatternstemplate.mapper.EventPatternTemplateRecordMapper;
import com.eventpatternstemplate.model.EventPatternTemplateResponse;
import com.eventpatternstemplate.repository.helper.EventPatternTemplateQueryHelper;
import com.eventpatternstemplate.repository.helper.EventPatternTemplateReadHelper;
import com.eventpatternstemplate.repository.helper.EventPatternTemplateWriteHelper;
import com.eventpatternstemplate.repository.impl.EventPatternsTemplateRepositoryImpl;
import com.openapi.model.EventPatternTemplateResponseVM;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Record1;
import org.jooq.RecordMapper;
import org.jooq.ResultQuery;
import org.jooq.Table;
import org.jooq.UpdateConditionStep;
import org.jooq.UpdateSetFirstStep;
import org.jooq.UpdateSetMoreStep;
import org.jooq.UpdateWhereStep;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EventPatternsTemplateRepositoryTest {

  private EventPatternsTemplateRepositoryImpl repository;
  private static final String TEST_REALM = "test-realm";
  private ResultQuery<Record> resultQuery;
  private ModuleConfiguration mc;
  private DSLContext dslContext;
  private EventPatternTemplateReadHelper readHelper;
  private EventPatternTemplateWriteHelper writeHelper;
  private EventPatternTemplateQueryHelper queryHelper;

  @BeforeEach
  void setUp() {
    mc = mock(ModuleConfiguration.class);
    dslContext = mock(DSLContext.class);
    resultQuery = mock(ResultQuery.class);
    readHelper = mock(EventPatternTemplateReadHelper.class);
    writeHelper = mock(EventPatternTemplateWriteHelper.class);
    queryHelper = mock(EventPatternTemplateQueryHelper.class);

    repository =
        new EventPatternsTemplateRepositoryImpl(
            mc, dslContext, readHelper, writeHelper, queryHelper);
  }

  @Test
  void findEventPatternById_ShouldReturnTemplate_WhenIdExists() {
    // Arrange
    String query = "SELECT * FROM event_pattern_template WHERE id = ?";
    Long templateId = 1L;
    Integer customerId = 1;
    EventPatternTemplateResponse response = new EventPatternTemplateResponse();
    response.setId(templateId);
    response.setTitle("Test Template");

    when(mc.getQuery(anyString())).thenReturn(query);
    when(dslContext.resultQuery(query, templateId, customerId)).thenReturn(resultQuery);
    when(resultQuery.fetchOptional(any(RecordMapper.class))).thenReturn(Optional.of(response));

    // Act
    EventPatternTemplateResponse result = repository.findEventPatternById(customerId, templateId);

    // Assert
    assertNotNull(result);
    assertEquals(templateId, result.getId());
    assertEquals("Test Template", result.getTitle());
  }

  @Test
  void updateEventPatternTemplate_ShouldReturnUpdatedId() {
    // Arrange
    Long templateId = 1L;
    Integer customerId = 1;

    // Existing template in database
    EventPatternTemplateDto existingDto = new EventPatternTemplateDto();
    existingDto.setId(templateId);
    existingDto.setTitle("Old Title");
    existingDto.setRationale("Old Rationale");
    existingDto.setThreshold(5);
    existingDto.setDuration(10);
    existingDto.setGroupBy("location");
    existingDto.setEmailTemplateId(null);
    existingDto.setPublished(false);
    existingDto.setCustomerId(customerId);
    existingDto.setCreatedTime(Instant.now());
    existingDto.setLastUpdatedTime(Instant.now());

    // Updated DTO from service layer (already validated)
    EventPatternTemplateDto updateDto = new EventPatternTemplateDto();
    updateDto.setId(templateId);
    updateDto.setTitle("Updated Title");
    updateDto.setRationale("Old Rationale");
    updateDto.setThreshold(5);
    updateDto.setDuration(10);
    updateDto.setGroupBy("location");
    updateDto.setEmailTemplateId(null);
    updateDto.setPublished(false);
    updateDto.setCustomerId(customerId);

    // Mock readHelper to return existing template
    when(readHelper.fetchExistingTemplate(templateId, customerId)).thenReturn(existingDto);

    // Mock readHelper.equal for checking field changes
    when(readHelper.equal("Old Title", "Updated Title")).thenReturn(false);
    when(readHelper.equal("Old Rationale", "Old Rationale")).thenReturn(true);
    when(readHelper.equal(5, 5)).thenReturn(true);
    when(readHelper.equal(10, 10)).thenReturn(true);
    when(readHelper.equal("location", "location")).thenReturn(true);
    when(readHelper.equal(null, null)).thenReturn(true);
    when(readHelper.equal(false, false)).thenReturn(true);

    // Mock the database update query
    String updateQuery = "UPDATE event_pattern_template SET %s WHERE id = ? AND customer_id = ?";
    when(mc.getQuery(anyString())).thenReturn(updateQuery);
    when(dslContext.resultQuery(anyString(), any(Object[].class))).thenReturn(resultQuery);
    when(resultQuery.execute()).thenReturn(1);

    // Act
    Long result = repository.updateEventPatternTemplate(updateDto);

    // Assert
    assertNotNull(result);
    assertEquals(templateId, result);
    verify(readHelper).fetchExistingTemplate(templateId, customerId);

    // Verify update helpers were called for related entities
    verify(writeHelper).updateFleets(existingDto, updateDto);
    verify(writeHelper).updateStocks(existingDto, updateDto);
    verify(writeHelper).updateConsistNumbers(existingDto, updateDto);
    verify(writeHelper).updateStockGroups(existingDto, updateDto);
    verify(writeHelper).updateCategories(existingDto, updateDto);
    verify(writeHelper).updatePriorities(existingDto, updateDto);
    verify(writeHelper).updateEventTemplates(existingDto, updateDto);
    verify(writeHelper).updateLocations(existingDto, updateDto);
    verify(writeHelper).updateMileposts(existingDto, updateDto);
  }

  @Test
  void findEventPatternByGroup_Test() {
    EventPatternTemplateResponse response = new EventPatternTemplateResponse();
    String query = "test query";
    Integer customerId = 1;

    when(mc.getQuery(anyString())).thenReturn(query);
    // Fix: Use Object[] varargs matcher instead of specific parameter types
    when(dslContext.resultQuery(anyString(), any(Object[].class))).thenReturn(resultQuery);
    when(resultQuery.fetch(any(RecordMapper.class)))
        .thenReturn(List.of(response)); // Mock the expected response
    var results = repository.findEventPatternByGroup(customerId, "Location", null);
    assertNotNull(results);
    assertEquals(1, results.size());
  }

  @Test
  void unpublishEventPatternTemplate_Test() {
    String patternName = "TestName";
    Integer customerId = 1;

    UpdateSetFirstStep<Record1<Object>> mockUpdateStep = mock(UpdateSetFirstStep.class);
    UpdateSetMoreStep<Record1<Object>> mockSetMoreStep = mock(UpdateSetMoreStep.class);
    UpdateWhereStep<Record1<Object>> mockWhereStep = mock(UpdateWhereStep.class);
    UpdateConditionStep<Record1<Object>> mockConditionStep = mock(UpdateConditionStep.class);

    when(dslContext.update(any(Table.class))).thenReturn(mockUpdateStep);
    when(mockUpdateStep.set(any(Field.class), any(Object.class))).thenReturn(mockSetMoreStep);
    when(mockSetMoreStep.from(any(Table.class))).thenReturn(mockWhereStep);
    when(mockWhereStep.where(any(Condition.class))).thenReturn(mockConditionStep);
    when(mockConditionStep.execute()).thenReturn(1); // Simulate 1 row updated

    repository.unpublishEventPatternTemplate(customerId, patternName);
    verify(dslContext, times(1)).update(any());
  }

  @Test
  void unpublishEventPatternTemplate_Test_Neg() {
    String patternName = "TestName";
    Integer customerId = 1;

    UpdateSetFirstStep<Record1<Object>> mockUpdateStep = mock(UpdateSetFirstStep.class);
    UpdateSetMoreStep<Record1<Object>> mockSetMoreStep = mock(UpdateSetMoreStep.class);
    UpdateWhereStep<Record1<Object>> mockWhereStep = mock(UpdateWhereStep.class);
    UpdateConditionStep<Record1<Object>> mockConditionStep = mock(UpdateConditionStep.class);

    when(dslContext.update(any(Table.class))).thenReturn(mockUpdateStep);
    when(mockUpdateStep.set(any(Field.class), any(Object.class))).thenReturn(mockSetMoreStep);
    when(mockSetMoreStep.from(any(Table.class))).thenReturn(mockWhereStep);
    when(mockWhereStep.where(any(Condition.class))).thenReturn(mockConditionStep);
    when(mockConditionStep.execute()).thenReturn(0); // Simulate no row updated

    repository.unpublishEventPatternTemplate(customerId, patternName);
    verify(dslContext, times(1)).update(any());
  }

  @Test
  void insertEventPatternTemplate_ShouldReturnInsertedId() {
    // Arrange
    String insertQuery = "INSERT INTO event_pattern_template (...) RETURNING id";
    Long templateId = 1L;
    Integer customerId = 1;

    // Create DTO instead of RequestVM - this now comes from service layer after validation
    EventPatternTemplateDto dto = new EventPatternTemplateDto();
    dto.setTitle("New Template");
    dto.setRationale("Test Rationale");
    dto.setThreshold(5);
    dto.setDuration(10);
    dto.setGroupBy("location");
    dto.setEmailTemplateId(null);
    dto.setPublished(false);
    dto.setCustomerId(customerId);
    dto.setCreatedTime(Instant.now());
    dto.setLastUpdatedTime(Instant.now());

    when(mc.getQuery(anyString())).thenReturn(insertQuery);

    // Mock resultQuery with varargs using Object array matcher
    when(dslContext.resultQuery(anyString(), any(Object[].class))).thenReturn(resultQuery);
    when(resultQuery.fetchOneInto(Long.class)).thenReturn(templateId);

    // Act
    Long result = repository.insertEventPatternTemplate(dto);

    // Assert
    assertNotNull(result);
    assertEquals(templateId, result);
    // Verify the ID was set back into the DTO
    assertEquals(templateId, dto.getId());

    // Verify related entity insert helpers were called with the DTO
    verify(writeHelper).insertFleets(eq(templateId), eq(dto));
    verify(writeHelper).insertConsistNumbers(eq(templateId), eq(dto));
    verify(writeHelper).insertStockItems(eq(templateId), eq(dto));
    verify(writeHelper).insertStockGroups(eq(templateId), eq(dto));
    verify(writeHelper).insertCategories(eq(templateId), eq(dto));
    verify(writeHelper).insertPriorities(eq(templateId), eq(dto));
    verify(writeHelper).insertEventTemplates(eq(templateId), eq(dto));
    verify(writeHelper).insertLocations(eq(templateId), eq(dto));
    verify(writeHelper).insertMileposts(eq(templateId), eq(dto));
  }

  @Test
  void getEventPatternByName() {

    String query = "SELECT * FROM event_pattern_template WHERE name = ?";
    String templateIName = "EventPattern Test";
    EventPatternTemplateResponse response = new EventPatternTemplateResponse();
    response.setId(1L);
    response.setTitle(templateIName);

    EventPatternTemplateResponseVM responseVM = new EventPatternTemplateResponseVM();
    responseVM.setId(1L);
    responseVM.setTitle(templateIName);

    when(mc.getQuery(GET_TEMPLATE_BY_NAME_QUERY)).thenReturn(query);
    when(dslContext.resultQuery(query, templateIName, TEST_REALM)).thenReturn(resultQuery);
    when(resultQuery.fetchOptional(any(EventPatternTemplateRecordMapper.class)))
        .thenReturn(Optional.of(response));

    EventPatternTemplateResponse result =
        repository.getEventPatternByName(TEST_REALM, templateIName);

    assertNotNull(result);
    assertEquals(templateIName, result.getTitle());
  }
}
