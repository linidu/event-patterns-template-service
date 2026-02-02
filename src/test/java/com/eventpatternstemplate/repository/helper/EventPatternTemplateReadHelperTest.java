package com.eventpatternstemplate.repository.helper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.core.typesafe.ModuleConfiguration;
import com.eventpatternstemplate.config.constants.ColumnNames;
import com.eventpatternstemplate.config.constants.Constants;
import com.eventpatternstemplate.dto.EventPatternTemplateDto;
import com.eventpatternstemplate.model.EventPatternTemplateRequest;
import com.eventpatternstemplate.repository.helper.EventPatternTemplateReadHelper;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.Result;
import org.jooq.ResultQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EventPatternTemplateReadHelperTest {

  @Mock(answer = Answers.RETURNS_DEEP_STUBS)
  private DSLContext dsl;

  @Mock private ModuleConfiguration mc;

  private EventPatternTemplateReadHelper helper;

  @BeforeEach
  void setUp() {
    helper = new EventPatternTemplateReadHelper(dsl, mc);
  }

  @Test
  @DisplayName("Should return true when both objects are null")
  void equal_bothNull() {
    // When/Then
    assertTrue(helper.equal(null, null));
  }

  @Test
  @DisplayName("Should return false when first object is null and second is not")
  void equal_firstNullSecondNotNull() {
    // When/Then
    assertFalse(helper.equal(null, "a"));
  }

  @Test
  @DisplayName("Should return false when second object is null and first is not")
  void equal_firstNotNullSecondNull() {
    // When/Then
    assertFalse(helper.equal("a", null));
  }

  @Test
  @DisplayName("Should return true when both objects are equal")
  void equal_bothObjectsEqual() {
    // When/Then
    assertTrue(helper.equal("a", "a"));
    assertTrue(helper.equal(123, 123));
    assertTrue(helper.equal(true, true));
  }

  @Test
  @DisplayName("Should return false when objects are not equal")
  void equal_objectsNotEqual() {
    // When/Then
    assertFalse(helper.equal("a", "b"));
    assertFalse(helper.equal(123, 456));
    assertFalse(helper.equal(true, false));
  }

  @Test
  @DisplayName("Should return true when comparing same object instance")
  void equal_sameObjectInstance() {
    // Given
    String obj = "test";

    // When/Then
    assertTrue(helper.equal(obj, obj));
  }

  @Test
  @DisplayName("Should filter stocks by type correctly")
  void filterStocksByType_filtersCorrectly() {
    // Given
    EventPatternTemplateRequest.Stock s1 = new EventPatternTemplateRequest.Stock();
    s1.setStockType(1);
    s1.setStockNumber("101");

    EventPatternTemplateRequest.Stock s2 = new EventPatternTemplateRequest.Stock();
    s2.setStockType(2);
    s2.setStockNumber("102");

    EventPatternTemplateRequest.Stock s3 = new EventPatternTemplateRequest.Stock();
    s3.setStockType(1);
    s3.setStockNumber("103");

    // When
    var out = helper.filterStocksByType(List.of(s1, s2, s3), 1);

    // Then
    assertEquals(2, out.size());
    assertTrue(out.contains(s1));
    assertTrue(out.contains(s3));
    assertFalse(out.contains(s2));
  }

  @Test
  @DisplayName("Should return empty list when stocks list is null")
  void filterStocksByType_handlesNullStocks() {
    // When
    var out = helper.filterStocksByType(null, 1);

    // Then
    assertNotNull(out);
    assertEquals(0, out.size());
  }

  @Test
  @DisplayName("Should exclude stocks with null stock type")
  void filterStocksByType_handlesNullStockType() {
    // Given
    EventPatternTemplateRequest.Stock s1 = new EventPatternTemplateRequest.Stock();
    s1.setStockType(null);
    s1.setStockNumber("101");

    EventPatternTemplateRequest.Stock s2 = new EventPatternTemplateRequest.Stock();
    s2.setStockType(1);
    s2.setStockNumber("102");

    // When
    var out = helper.filterStocksByType(List.of(s1, s2), 1);

    // Then
    assertEquals(1, out.size());
    assertTrue(out.contains(s2));
  }

  @Test
  @DisplayName("Should exclude null stock entries from list")
  void filterStocksByType_handlesNullStockEntry() {
    // Given
    EventPatternTemplateRequest.Stock s1 = new EventPatternTemplateRequest.Stock();
    s1.setStockType(1);
    s1.setStockNumber("101");

    List<EventPatternTemplateRequest.Stock> stocks = new java.util.ArrayList<>();
    stocks.add(s1);
    stocks.add(null);

    // When
    var out = helper.filterStocksByType(stocks, 1);

    // Then
    assertEquals(1, out.size());
    assertTrue(out.contains(s1));
  }

  @Test
  @DisplayName("Should return empty list when no stocks match the type")
  void filterStocksByType_noMatchingStocks() {
    // Given
    EventPatternTemplateRequest.Stock s1 = new EventPatternTemplateRequest.Stock();
    s1.setStockType(1);

    EventPatternTemplateRequest.Stock s2 = new EventPatternTemplateRequest.Stock();
    s2.setStockType(2);

    // When
    var out = helper.filterStocksByType(List.of(s1, s2), 3);

    // Then
    assertNotNull(out);
    assertEquals(0, out.size());
  }

  @Test
  @DisplayName("Should return empty list when filtering empty stock list")
  void filterStocksByType_emptyStockList() {
    // When
    var out = helper.filterStocksByType(Collections.emptyList(), 1);

    // Then
    assertNotNull(out);
    assertEquals(0, out.size());
  }

  @Test
  @DisplayName("Should filter all stocks when all match the type")
  void filterStocksByType_allStocksMatch() {
    // Given
    EventPatternTemplateRequest.Stock s1 = new EventPatternTemplateRequest.Stock();
    s1.setStockType(1);

    EventPatternTemplateRequest.Stock s2 = new EventPatternTemplateRequest.Stock();
    s2.setStockType(1);

    EventPatternTemplateRequest.Stock s3 = new EventPatternTemplateRequest.Stock();
    s3.setStockType(1);

    // When
    var out = helper.filterStocksByType(List.of(s1, s2, s3), 1);

    // Then
    assertEquals(3, out.size());
  }

  @Test
  @DisplayName("Should return existing template DTO when template is found")
  void fetchExistingTemplate_returnsDto() {
    // Given
    Long templateId = 42L;
    Integer customerId = 1;
    String sql = "SELECT * FROM event_pattern_template WHERE id = ? AND customer_id = ?";

    EventPatternTemplateDto expectedDto = new EventPatternTemplateDto();
    expectedDto.setId(templateId);
    expectedDto.setTitle("Test Template");
    expectedDto.setRationale("Test Rationale");

    when(mc.getQuery(Constants.GET_TEMPLATE_DTO_BY_ID_QUERY)).thenReturn(sql);
    when(dsl.resultQuery(sql, templateId, customerId).fetchOneInto(EventPatternTemplateDto.class))
        .thenReturn(expectedDto);

    // When
    EventPatternTemplateDto result = helper.fetchExistingTemplate(templateId, customerId);

    // Then
    assertNotNull(result);
    assertEquals(templateId, result.getId());
    assertEquals("Test Template", result.getTitle());
    assertEquals("Test Rationale", result.getRationale());
    verify(mc).getQuery(Constants.GET_TEMPLATE_DTO_BY_ID_QUERY);
  }

  @Test
  @DisplayName("Should return null when template is not found")
  void fetchExistingTemplate_returnsNullWhenNotFound() {
    // Given
    Long templateId = 42L;
    Integer customerId = 1;
    String sql = "SELECT * FROM event_pattern_template WHERE id = ? AND customer_id = ?";

    when(mc.getQuery(Constants.GET_TEMPLATE_DTO_BY_ID_QUERY)).thenReturn(sql);
    when(dsl.resultQuery(sql, templateId, customerId).fetchOneInto(EventPatternTemplateDto.class))
        .thenReturn(null);

    // When
    EventPatternTemplateDto result = helper.fetchExistingTemplate(templateId, customerId);

    // Then
    assertNull(result);
  }

  @Test
  @DisplayName("Should fetch template for different customer IDs")
  void fetchExistingTemplate_differentCustomerIds() {
    // Given
    Long templateId = 42L;
    Integer customerId1 = 1;
    Integer customerId2 = 2;
    String sql = "SELECT * FROM event_pattern_template WHERE id = ? AND customer_id = ?";

    EventPatternTemplateDto dto1 = new EventPatternTemplateDto();
    dto1.setId(templateId);
    dto1.setTitle("Customer 1 Template");

    EventPatternTemplateDto dto2 = new EventPatternTemplateDto();
    dto2.setId(templateId);
    dto2.setTitle("Customer 2 Template");

    when(mc.getQuery(Constants.GET_TEMPLATE_DTO_BY_ID_QUERY)).thenReturn(sql);
    when(dsl.resultQuery(sql, templateId, customerId1).fetchOneInto(EventPatternTemplateDto.class))
        .thenReturn(dto1);
    when(dsl.resultQuery(sql, templateId, customerId2).fetchOneInto(EventPatternTemplateDto.class))
        .thenReturn(dto2);

    // When
    EventPatternTemplateDto result1 = helper.fetchExistingTemplate(templateId, customerId1);
    EventPatternTemplateDto result2 = helper.fetchExistingTemplate(templateId, customerId2);

    // Then
    assertNotNull(result1);
    assertNotNull(result2);
    assertEquals("Customer 1 Template", result1.getTitle());
    assertEquals("Customer 2 Template", result2.getTitle());
  }

  @Test
  @DisplayName("Should return stock info map when stock IDs are provided")
  void getStockInfoById_returnsStockInfo() {
    // Given
    List<Integer> stockIds = List.of(101, 102, 103);
    String queryTemplate = "SELECT stock_id, stock_type_id FROM stock WHERE stock_id IN (%s)";
    String formattedQuery = "SELECT stock_id, stock_type_id FROM stock WHERE stock_id IN (?, ?, ?)";

    Record record1 = mock(Record.class);
    Record record2 = mock(Record.class);
    Record record3 = mock(Record.class);

    when(record1.get(ColumnNames.STOCK_ID, Integer.class)).thenReturn(101);
    when(record1.get(ColumnNames.STOCK_TYPE_ID, Integer.class)).thenReturn(1);
    when(record2.get(ColumnNames.STOCK_ID, Integer.class)).thenReturn(102);
    when(record2.get(ColumnNames.STOCK_TYPE_ID, Integer.class)).thenReturn(2);
    when(record3.get(ColumnNames.STOCK_ID, Integer.class)).thenReturn(103);
    when(record3.get(ColumnNames.STOCK_TYPE_ID, Integer.class)).thenReturn(1);

    Result<Record> result = mock(Result.class);
    when(result.stream()).thenReturn(List.of(record1, record2, record3).stream());

    when(mc.getQuery(Constants.GET_STOCK_INFO_BY_ID_QUERY)).thenReturn(queryTemplate);
    when(dsl.resultQuery(eq(formattedQuery), any(Object[].class)))
        .thenReturn(mock(ResultQuery.class));
    when(dsl.resultQuery(eq(formattedQuery), any(Object[].class)).fetch()).thenReturn(result);

    // When
    Map<Integer, Integer> stockInfo = helper.getStockInfoById(stockIds);

    // Then
    assertNotNull(stockInfo);
    assertEquals(3, stockInfo.size());
    assertEquals(1, stockInfo.get(101));
    assertEquals(2, stockInfo.get(102));
    assertEquals(1, stockInfo.get(103));
  }

  @Test
  @DisplayName("Should return empty map when stock IDs list is null")
  void getStockInfoById_nullStockIds() {
    // When
    Map<Integer, Integer> stockInfo = helper.getStockInfoById(null);

    // Then
    assertNotNull(stockInfo);
    assertTrue(stockInfo.isEmpty());
    verifyNoInteractions(mc);
    verifyNoInteractions(dsl);
  }

  @Test
  @DisplayName("Should return empty map when stock IDs list is empty")
  void getStockInfoById_emptyStockIds() {
    // When
    Map<Integer, Integer> stockInfo = helper.getStockInfoById(Collections.emptyList());

    // Then
    assertNotNull(stockInfo);
    assertTrue(stockInfo.isEmpty());
    verifyNoInteractions(mc);
    verifyNoInteractions(dsl);
  }

  @Test
  @DisplayName("Should handle single stock ID correctly")
  void getStockInfoById_singleStockId() {
    // Given
    List<Integer> stockIds = List.of(101);
    String queryTemplate = "SELECT stock_id, stock_type_id FROM stock WHERE stock_id IN (%s)";
    String formattedQuery = "SELECT stock_id, stock_type_id FROM stock WHERE stock_id IN (?)";

    Record record = mock(Record.class);
    when(record.get(ColumnNames.STOCK_ID, Integer.class)).thenReturn(101);
    when(record.get(ColumnNames.STOCK_TYPE_ID, Integer.class)).thenReturn(1);

    Result<Record> result = mock(Result.class);
    when(result.stream()).thenReturn(List.of(record).stream());

    when(mc.getQuery(Constants.GET_STOCK_INFO_BY_ID_QUERY)).thenReturn(queryTemplate);
    when(dsl.resultQuery(eq(formattedQuery), any(Object[].class)))
        .thenReturn(mock(ResultQuery.class));
    when(dsl.resultQuery(eq(formattedQuery), any(Object[].class)).fetch()).thenReturn(result);

    // When
    Map<Integer, Integer> stockInfo = helper.getStockInfoById(stockIds);

    // Then
    assertNotNull(stockInfo);
    assertEquals(1, stockInfo.size());
    assertEquals(1, stockInfo.get(101));
  }

  @Test
  @DisplayName("Should return email template name when template exists")
  void getEmailTemplateNameById_returnsTemplateName() {
    // Given
    Long templateId = 123L;
    String sql = "SELECT email_template_name FROM email_template WHERE id = ?";
    String expectedName = "Welcome Email Template";

    Record record = mock(Record.class);
    when(record.get(ColumnNames.EMAIL_TEMPLATE_NAME, String.class)).thenReturn(expectedName);

    when(mc.getQuery(Constants.GET_EMAIL_TEMPLATE_NAME_BY_ID_QUERY)).thenReturn(sql);
    when(dsl.resultQuery(sql, templateId).fetchOptional()).thenReturn(Optional.of(record));

    // When
    String result = helper.getEmailTemplateNameById(templateId);

    // Then
    assertNotNull(result);
    assertEquals(expectedName, result);
    verify(mc).getQuery(Constants.GET_EMAIL_TEMPLATE_NAME_BY_ID_QUERY);
  }

  @Test
  @DisplayName("Should return null when email template is not found")
  void getEmailTemplateNameById_returnsNullWhenNotFound() {
    // Given
    Long templateId = 999L;
    String sql = "SELECT email_template_name FROM email_template WHERE id = ?";

    when(mc.getQuery(Constants.GET_EMAIL_TEMPLATE_NAME_BY_ID_QUERY)).thenReturn(sql);
    when(dsl.resultQuery(sql, templateId).fetchOptional()).thenReturn(Optional.empty());

    // When
    String result = helper.getEmailTemplateNameById(templateId);

    // Then
    assertNull(result);
  }

  @Test
  @DisplayName("Should fetch different email templates by different IDs")
  void getEmailTemplateNameById_differentTemplateIds() {
    // Given
    Long templateId1 = 1L;
    Long templateId2 = 2L;
    String sql = "SELECT email_template_name FROM email_template WHERE id = ?";

    Record record1 = mock(Record.class);
    Record record2 = mock(Record.class);
    when(record1.get(ColumnNames.EMAIL_TEMPLATE_NAME, String.class)).thenReturn("Template 1");
    when(record2.get(ColumnNames.EMAIL_TEMPLATE_NAME, String.class)).thenReturn("Template 2");

    when(mc.getQuery(Constants.GET_EMAIL_TEMPLATE_NAME_BY_ID_QUERY)).thenReturn(sql);
    when(dsl.resultQuery(sql, templateId1).fetchOptional()).thenReturn(Optional.of(record1));
    when(dsl.resultQuery(sql, templateId2).fetchOptional()).thenReturn(Optional.of(record2));

    // When
    String result1 = helper.getEmailTemplateNameById(templateId1);
    String result2 = helper.getEmailTemplateNameById(templateId2);

    // Then
    assertEquals("Template 1", result1);
    assertEquals("Template 2", result2);
  }
}
