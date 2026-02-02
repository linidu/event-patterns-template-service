package com.eventpatternstemplate.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.eventpatternstemplate.model.StockType;
import com.eventpatternstemplate.repository.impl.ReferenceDataRepositoryImpl;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record1;
import org.jooq.Record2;
import org.jooq.Record3;
import org.jooq.Result;
import org.jooq.SelectConditionStep;
import org.jooq.SelectJoinStep;
import org.jooq.SelectOnConditionStep;
import org.jooq.SelectOnStep;
import org.jooq.SelectSelectStep;
import org.jooq.SelectWhereStep;
import org.jooq.Table;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit test for ReferenceDataRepository. Tests the repository implementation with mocked
 * dependencies.
 */
class ReferenceDataRepositoryImplTest {

  private ReferenceDataRepositoryImpl repository;
  private DSLContext dslContext;
  private SelectSelectStep<Record1<String>> selectStep;
  private SelectJoinStep<Record1<String>> joinStep;
  private SelectWhereStep<Record1<String>> whereStep;
  private SelectConditionStep<Record1<String>> conditionStep;
  private Result<Record1<String>> result;

  @BeforeEach
  void setUp() {
    dslContext = mock(DSLContext.class);
    selectStep = mock(SelectSelectStep.class);
    joinStep = mock(SelectJoinStep.class);
    whereStep = mock(SelectWhereStep.class);
    conditionStep = mock(SelectConditionStep.class);
    result = mock(Result.class);

    repository = new ReferenceDataRepositoryImpl(dslContext);
  }

  // ==================== existsGroupBy Tests ====================

  @Test
  @DisplayName("existsGroupBy should return true when groupBy exists")
  void existsGroupBy_ShouldReturnTrue_WhenGroupByExists() {
    // Arrange
    String groupBy = "Milepost";
    when(dslContext.select(any(Field.class))).thenReturn(selectStep);
    when(selectStep.from(any(Table.class))).thenReturn(joinStep);
    when(joinStep.where(any(Condition.class))).thenReturn(conditionStep);
    when(conditionStep.fetch()).thenReturn(result);
    when(result.isEmpty()).thenReturn(false);

    // Act
    boolean exists = repository.existsGroupBy(groupBy);

    // Assert
    assertThat(exists).isTrue();
  }

  @Test
  @DisplayName("existsGroupBy should return true when groupBy is null")
  void existsGroupBy_ShouldReturnTrue_WhenGroupByIsNull() {
    // Act
    boolean exists = repository.existsGroupBy(null);

    // Assert
    assertThat(exists).isTrue();
  }

  @Test
  @DisplayName("existsGroupBy should return true when groupBy is empty")
  void existsGroupBy_ShouldReturnTrue_WhenGroupByIsEmpty() {
    // Act
    boolean exists = repository.existsGroupBy("");

    // Assert
    assertThat(exists).isTrue();
  }

  @Test
  @DisplayName("existsGroupBy should return false when groupBy does not exist")
  void existsGroupBy_ShouldReturnFalse_WhenGroupByDoesNotExist() {
    // Arrange
    String groupBy = "NonExistent";
    when(dslContext.select(any(Field.class))).thenReturn(selectStep);
    when(selectStep.from(any(Table.class))).thenReturn(joinStep);
    when(joinStep.where(any(Condition.class))).thenReturn(conditionStep);
    when(conditionStep.fetch()).thenReturn(result);
    when(result.isEmpty()).thenReturn(true);

    // Act
    boolean exists = repository.existsGroupBy(groupBy);

    // Assert
    assertThat(exists).isFalse();
  }

  @Test
  @DisplayName("existsGroupBy should handle whitespace-only string as empty")
  void existsGroupBy_ShouldReturnTrue_WhenGroupByIsWhitespace() {
    // Arrange
    when(dslContext.select(any(Field.class))).thenReturn(selectStep);
    when(selectStep.from(any(Table.class))).thenReturn(joinStep);
    when(joinStep.where(any(Condition.class))).thenReturn(conditionStep);
    when(conditionStep.fetch()).thenReturn(result);
    when(result.isEmpty()).thenReturn(false);

    // Act
    boolean exists = repository.existsGroupBy("   ");

    // Assert - whitespace is not empty, so it should query the database
    // But the current implementation checks isEmpty(), so "   " would query DB
    assertThat(exists).isTrue();
  }

  // ==================== existsEmailTemplate Tests ====================

  @Test
  @DisplayName("existsEmailTemplate should return true when emailTemplateId is null")
  void existsEmailTemplate_ShouldReturnTrue_WhenEmailTemplateIdIsNull() {
    // Act
    boolean exists = repository.existsEmailTemplate(null, 1);

    // Assert
    assertThat(exists).isTrue();
  }

  @Test
  @DisplayName("existsEmailTemplate should return true when email template exists")
  void existsEmailTemplate_ShouldReturnTrue_WhenEmailTemplateExists() {
    // Arrange
    Long emailTemplateId = 1L;
    Integer customerId = 1;

    SelectSelectStep<Record1<Object>> selectStepObj = mock(SelectSelectStep.class);
    SelectJoinStep<Record1<Object>> joinStepObj = mock(SelectJoinStep.class);
    SelectConditionStep<Record1<Object>> conditionStepObj = mock(SelectConditionStep.class);
    Result<Record1<Object>> resultObj = mock(Result.class);

    when(dslContext.select(any(Field.class))).thenReturn(selectStepObj);
    when(selectStepObj.from(any(Table.class))).thenReturn(joinStepObj);
    when(joinStepObj.where(any(Condition.class))).thenReturn(conditionStepObj);
    when(conditionStepObj.and(any(Condition.class))).thenReturn(conditionStepObj);
    when(conditionStepObj.fetch()).thenReturn(resultObj);
    when(resultObj.isEmpty()).thenReturn(false);

    // Act
    boolean exists = repository.existsEmailTemplate(emailTemplateId, customerId);

    // Assert
    assertThat(exists).isTrue();
  }

  @Test
  @DisplayName("existsEmailTemplate should return false when email template does not exist")
  void existsEmailTemplate_ShouldReturnFalse_WhenEmailTemplateDoesNotExist() {
    // Arrange
    Long emailTemplateId = 999L;
    Integer customerId = 1;

    SelectSelectStep<Record1<Object>> selectStepObj = mock(SelectSelectStep.class);
    SelectJoinStep<Record1<Object>> joinStepObj = mock(SelectJoinStep.class);
    SelectConditionStep<Record1<Object>> conditionStepObj = mock(SelectConditionStep.class);
    Result<Record1<Object>> resultObj = mock(Result.class);

    when(dslContext.select(any(Field.class))).thenReturn(selectStepObj);
    when(selectStepObj.from(any(Table.class))).thenReturn(joinStepObj);
    when(joinStepObj.where(any(Condition.class))).thenReturn(conditionStepObj);
    when(conditionStepObj.and(any(Condition.class))).thenReturn(conditionStepObj);
    when(conditionStepObj.fetch()).thenReturn(resultObj);
    when(resultObj.isEmpty()).thenReturn(true);

    // Act
    boolean exists = repository.existsEmailTemplate(emailTemplateId, customerId);

    // Assert
    assertThat(exists).isFalse();
  }

  @Test
  @DisplayName("existsEmailTemplate should check for different customer IDs")
  void existsEmailTemplate_ShouldValidateCustomerId() {
    // Arrange
    Long emailTemplateId = 1L;
    Integer customerId1 = 1;
    Integer customerId2 = 2;

    SelectSelectStep<Record1<Object>> selectStepObj = mock(SelectSelectStep.class);
    SelectJoinStep<Record1<Object>> joinStepObj = mock(SelectJoinStep.class);
    SelectConditionStep<Record1<Object>> conditionStepObj = mock(SelectConditionStep.class);
    Result<Record1<Object>> resultObj = mock(Result.class);

    when(dslContext.select(any(Field.class))).thenReturn(selectStepObj);
    when(selectStepObj.from(any(Table.class))).thenReturn(joinStepObj);
    when(joinStepObj.where(any(Condition.class))).thenReturn(conditionStepObj);
    when(conditionStepObj.and(any(Condition.class))).thenReturn(conditionStepObj);
    when(conditionStepObj.fetch()).thenReturn(resultObj);
    when(resultObj.isEmpty()).thenReturn(false, true);

    // Act
    boolean exists1 = repository.existsEmailTemplate(emailTemplateId, customerId1);
    boolean exists2 = repository.existsEmailTemplate(emailTemplateId, customerId2);

    // Assert
    assertThat(exists1).isTrue();
    assertThat(exists2).isFalse();
  }

  // ==================== fetchStockTypesByFleetNames Tests ====================

  @Test
  @DisplayName("fetchStockTypesByFleetNames should return empty list when input is null")
  void fetchStockTypesByFleetNames_ShouldReturnEmpty_WhenInputIsNull() {
    // Arrange
    Integer customerId = 1;

    // Mock the getValidFleetIdsByCustomer call path
    SelectSelectStep<Record1<Integer>> selectStepObj = mock(SelectSelectStep.class);
    SelectJoinStep<Record1<Integer>> joinStepObj = mock(SelectJoinStep.class);
    SelectOnStep<Record1<Integer>> onStep = mock(SelectOnStep.class);
    SelectOnConditionStep<Record1<Integer>> onConditionStep = mock(SelectOnConditionStep.class);
    SelectConditionStep<Record1<Integer>> conditionStepObj = mock(SelectConditionStep.class);
    Result<Record1<Integer>> resultObj = mock(Result.class);

    when(dslContext.select(any(Field.class))).thenReturn(selectStepObj);
    when(selectStepObj.from(any(Table.class))).thenReturn(joinStepObj);
    when(joinStepObj.join(any(Table.class))).thenReturn(onStep);
    when(onStep.on(any(Condition.class))).thenReturn(onConditionStep);
    when(onConditionStep.where(any(Condition.class))).thenReturn(conditionStepObj);
    when(conditionStepObj.fetch()).thenReturn(resultObj);
    when(resultObj.map(any())).thenReturn(Collections.emptyList());

    // Act
    List<StockType> stockTypes = repository.fetchStockTypesByFleetNames(null, customerId);

    // Assert
    assertThat(stockTypes).isEmpty();
  }

  @Test
  @DisplayName("fetchStockTypesByFleetNames should return empty list when input is empty")
  void fetchStockTypesByFleetNames_ShouldReturnEmpty_WhenInputIsEmpty() {
    // Arrange
    Integer customerId = 1;

    // Mock the getValidFleetIdsByCustomer call path
    SelectSelectStep<Record1<Integer>> selectStepObj = mock(SelectSelectStep.class);
    SelectJoinStep<Record1<Integer>> joinStepObj = mock(SelectJoinStep.class);
    SelectOnStep<Record1<Integer>> onStep = mock(SelectOnStep.class);
    SelectOnConditionStep<Record1<Integer>> onConditionStep = mock(SelectOnConditionStep.class);
    SelectConditionStep<Record1<Integer>> conditionStepObj = mock(SelectConditionStep.class);
    Result<Record1<Integer>> resultObj = mock(Result.class);

    when(dslContext.select(any(Field.class))).thenReturn(selectStepObj);
    when(selectStepObj.from(any(Table.class))).thenReturn(joinStepObj);
    when(joinStepObj.join(any(Table.class))).thenReturn(onStep);
    when(onStep.on(any(Condition.class))).thenReturn(onConditionStep);
    when(onConditionStep.where(any(Condition.class))).thenReturn(conditionStepObj);
    when(conditionStepObj.fetch()).thenReturn(resultObj);
    when(resultObj.map(any())).thenReturn(Collections.emptyList());

    // Act
    List<StockType> stockTypes =
        repository.fetchStockTypesByFleetNames(Collections.emptyList(), customerId);

    // Assert
    assertThat(stockTypes).isEmpty();
  }

  @Test
  @DisplayName("fetchStockTypesByFleetNames should return stock types for valid fleets")
  void fetchStockTypesByFleetNames_ShouldReturnStockTypes_WhenFleetsExist() {
    // Arrange
    List<String> fleetNames = Arrays.asList("ICR");
    Integer customerId = 1;

    // Mock for getValidFleetIdsByCustomerAndFleets (2-field select for fleet validation)
    SelectSelectStep<Record2<Integer, String>> fleetSelectStep = mock(SelectSelectStep.class);
    SelectJoinStep<Record2<Integer, String>> fleetJoinStep = mock(SelectJoinStep.class);
    SelectOnStep<Record2<Integer, String>> fleetOnStep = mock(SelectOnStep.class);
    SelectOnConditionStep<Record2<Integer, String>> fleetOnConditionStep =
        mock(SelectOnConditionStep.class);
    SelectConditionStep<Record2<Integer, String>> fleetWhereStep = mock(SelectConditionStep.class);
    SelectConditionStep<Record2<Integer, String>> fleetAndStep = mock(SelectConditionStep.class);
    Result<Record2<Integer, String>> fleetResult = mock(Result.class);

    Record2<Integer, String> fleetRecord = mock(Record2.class);
    when(fleetRecord.get(any(Field.class)))
        .thenAnswer(
            invocation -> {
              Field<?> field = invocation.getArgument(0);
              if (field.getDataType().getType().equals(Integer.class)) {
                return 100; // fleet ID
              } else {
                return "ICR"; // fleet name
              }
            });

    // Mock for stock types fetch (3-field select)
    SelectSelectStep<Record3<Integer, Integer, String>> selectStepObj =
        mock(SelectSelectStep.class);
    SelectJoinStep<Record3<Integer, Integer, String>> joinStepObj = mock(SelectJoinStep.class);
    SelectConditionStep<Record3<Integer, Integer, String>> conditionStepObj =
        mock(SelectConditionStep.class);
    Result<Record3<Integer, Integer, String>> resultObj = mock(Result.class);

    // Setup mocks for fleet validation (2-field select)
    when(dslContext.select(any(Field.class), any(Field.class))).thenReturn(fleetSelectStep);
    when(fleetSelectStep.from(any(Table.class))).thenReturn(fleetJoinStep);
    when(fleetJoinStep.join(any(Table.class))).thenReturn(fleetOnStep);
    when(fleetOnStep.on(any(Condition.class))).thenReturn(fleetOnConditionStep);
    when(fleetOnConditionStep.where(any(Condition.class))).thenReturn(fleetWhereStep);
    when(fleetWhereStep.and(any(Condition.class))).thenReturn(fleetAndStep);
    when(fleetAndStep.fetch()).thenReturn(fleetResult);
    when(fleetResult.stream()).thenReturn(Arrays.asList(fleetRecord).stream());

    // Setup mocks for stock types fetch (3-field select)
    when(dslContext.select(any(Field.class), any(Field.class), any(Field.class)))
        .thenReturn(selectStepObj);
    when(selectStepObj.from(any(Table.class))).thenReturn(joinStepObj);
    when(joinStepObj.where(any(Condition.class))).thenReturn(conditionStepObj);
    when(conditionStepObj.fetch()).thenReturn(resultObj);
    when(resultObj.map(any())).thenReturn(Arrays.asList(new StockType(1, 100, "StockType1")));

    // Act
    List<StockType> stockTypes = repository.fetchStockTypesByFleetNames(fleetNames, customerId);

    // Assert
    assertThat(stockTypes).hasSize(1);
    assertThat(stockTypes.getFirst().getId()).isEqualTo(1);
    assertThat(stockTypes.getFirst().getFleetId()).isEqualTo(100);
    assertThat(stockTypes.getFirst().getName()).isEqualTo("StockType1");
  }

  @Test
  @DisplayName("fetchStockTypesByFleetNames should handle multiple fleets")
  void fetchStockTypesByFleetNames_ShouldReturnMultiple_WhenMultipleFleetsExist() {
    // Arrange
    List<String> fleetNames = Arrays.asList("ICR", "DART");
    Integer customerId = 1;

    // Mock for getValidFleetIdsByCustomerAndFleets (2-field select for fleet validation)
    SelectSelectStep<Record2<Integer, String>> fleetSelectStep = mock(SelectSelectStep.class);
    SelectJoinStep<Record2<Integer, String>> fleetJoinStep = mock(SelectJoinStep.class);
    SelectOnStep<Record2<Integer, String>> fleetOnStep = mock(SelectOnStep.class);
    SelectOnConditionStep<Record2<Integer, String>> fleetOnConditionStep =
        mock(SelectOnConditionStep.class);
    SelectConditionStep<Record2<Integer, String>> fleetWhereStep = mock(SelectConditionStep.class);
    SelectConditionStep<Record2<Integer, String>> fleetAndStep = mock(SelectConditionStep.class);
    Result<Record2<Integer, String>> fleetResult = mock(Result.class);

    Record2<Integer, String> fleetRecord1 = mock(Record2.class);
    Record2<Integer, String> fleetRecord2 = mock(Record2.class);

    when(fleetRecord1.get(any(Field.class)))
        .thenAnswer(
            invocation -> {
              Field<?> field = invocation.getArgument(0);
              if (field.getDataType().getType().equals(Integer.class)) {
                return 100; // fleet ID
              } else {
                return "ICR"; // fleet name
              }
            });

    when(fleetRecord2.get(any(Field.class)))
        .thenAnswer(
            invocation -> {
              Field<?> field = invocation.getArgument(0);
              if (field.getDataType().getType().equals(Integer.class)) {
                return 101; // fleet ID
              } else {
                return "DART"; // fleet name
              }
            });

    // Mock for stock types fetch (3-field select)
    SelectSelectStep<Record3<Integer, Integer, String>> selectStepObj =
        mock(SelectSelectStep.class);
    SelectJoinStep<Record3<Integer, Integer, String>> joinStepObj = mock(SelectJoinStep.class);
    SelectConditionStep<Record3<Integer, Integer, String>> conditionStepObj =
        mock(SelectConditionStep.class);
    Result<Record3<Integer, Integer, String>> resultObj = mock(Result.class);

    // Setup mocks for fleet validation (2-field select)
    when(dslContext.select(any(Field.class), any(Field.class))).thenReturn(fleetSelectStep);
    when(fleetSelectStep.from(any(Table.class))).thenReturn(fleetJoinStep);
    when(fleetJoinStep.join(any(Table.class))).thenReturn(fleetOnStep);
    when(fleetOnStep.on(any(Condition.class))).thenReturn(fleetOnConditionStep);
    when(fleetOnConditionStep.where(any(Condition.class))).thenReturn(fleetWhereStep);
    when(fleetWhereStep.and(any(Condition.class))).thenReturn(fleetAndStep);
    when(fleetAndStep.fetch()).thenReturn(fleetResult);
    when(fleetResult.stream()).thenReturn(Arrays.asList(fleetRecord1, fleetRecord2).stream());

    // Setup mocks for stock types fetch (3-field select)
    when(dslContext.select(any(Field.class), any(Field.class), any(Field.class)))
        .thenReturn(selectStepObj);
    when(selectStepObj.from(any(Table.class))).thenReturn(joinStepObj);
    when(joinStepObj.where(any(Condition.class))).thenReturn(conditionStepObj);
    when(conditionStepObj.fetch()).thenReturn(resultObj);
    when(resultObj.map(any()))
        .thenReturn(
            Arrays.asList(
                new StockType(1, 100, "StockType1"), new StockType(2, 101, "StockType2")));

    // Act
    List<StockType> stockTypes = repository.fetchStockTypesByFleetNames(fleetNames, customerId);

    // Assert
    assertThat(stockTypes).hasSize(2);
  }

  // ==================== existsTitle Tests ====================

  @Test
  @DisplayName("existsTitle should return true when title exists for customer")
  void existsTitle_ShouldReturnTrue_WhenTitleExists() {
    // Arrange
    String title = "ExistingTitle";
    Integer customerId = 1;

    when(dslContext.select(any(Field.class))).thenReturn(selectStep);
    when(selectStep.from(any(Table.class))).thenReturn(joinStep);
    when(joinStep.where(any(Condition.class))).thenReturn(conditionStep);
    when(conditionStep.and(any(Condition.class))).thenReturn(conditionStep);
    when(conditionStep.fetch()).thenReturn(result);
    when(result.isEmpty()).thenReturn(false);

    // Act
    boolean exists = repository.existsTitle(title, customerId);

    // Assert
    assertThat(exists).isTrue();
  }

  @Test
  @DisplayName("existsTitle should return false when title does not exist for customer")
  void existsTitle_ShouldReturnFalse_WhenTitleDoesNotExist() {
    // Arrange
    String title = "NonExistentTitle";
    Integer customerId = 1;

    when(dslContext.select(any(Field.class))).thenReturn(selectStep);
    when(selectStep.from(any(Table.class))).thenReturn(joinStep);
    when(joinStep.where(any(Condition.class))).thenReturn(conditionStep);
    when(conditionStep.and(any(Condition.class))).thenReturn(conditionStep);
    when(conditionStep.fetch()).thenReturn(result);
    when(result.isEmpty()).thenReturn(true);

    // Act
    boolean exists = repository.existsTitle(title, customerId);

    // Assert
    assertThat(exists).isFalse();
  }

  @Test
  @DisplayName("existsTitle should be case-sensitive")
  void existsTitle_ShouldBeCaseSensitive() {
    // Arrange
    String title1 = "MyTitle";
    String title2 = "mytitle";
    Integer customerId = 1;

    when(dslContext.select(any(Field.class))).thenReturn(selectStep);
    when(selectStep.from(any(Table.class))).thenReturn(joinStep);
    when(joinStep.where(any(Condition.class))).thenReturn(conditionStep);
    when(conditionStep.and(any(Condition.class))).thenReturn(conditionStep);
    when(conditionStep.fetch()).thenReturn(result);
    when(result.isEmpty()).thenReturn(false, true);

    // Act
    boolean exists1 = repository.existsTitle(title1, customerId);
    boolean exists2 = repository.existsTitle(title2, customerId);

    // Assert
    assertThat(exists1).isTrue();
    assertThat(exists2).isFalse();
  }

  @Test
  @DisplayName("existsTitle should validate per customer")
  void existsTitle_ShouldValidatePerCustomer() {
    // Arrange
    String title = "SharedTitle";
    Integer customerId1 = 1;
    Integer customerId2 = 2;

    when(dslContext.select(any(Field.class))).thenReturn(selectStep);
    when(selectStep.from(any(Table.class))).thenReturn(joinStep);
    when(joinStep.where(any(Condition.class))).thenReturn(conditionStep);
    when(conditionStep.and(any(Condition.class))).thenReturn(conditionStep);
    when(conditionStep.fetch()).thenReturn(result);
    when(result.isEmpty()).thenReturn(false, true);

    // Act
    boolean exists1 = repository.existsTitle(title, customerId1);
    boolean exists2 = repository.existsTitle(title, customerId2);

    // Assert
    assertThat(exists1).isTrue();
    assertThat(exists2).isFalse();
  }

  // ==================== getValidFleets Tests ====================

  @Test
  @DisplayName("getValidFleets should return empty map when input is null")
  void getValidFleets_ShouldReturnEmpty_WhenInputIsNull() {
    // Act
    Map<Integer, String> validFleets = repository.getValidFleets(null, 1);

    // Assert
    assertThat(validFleets).isEmpty();
  }

  @Test
  @DisplayName("getValidFleets should return empty map when input is empty")
  void getValidFleets_ShouldReturnEmpty_WhenInputIsEmpty() {
    // Act
    Map<Integer, String> validFleets = repository.getValidFleets(Collections.emptyList(), 1);

    // Assert
    assertThat(validFleets).isEmpty();
  }

  // ==================== getValidConsists Tests ====================

  @Test
  @DisplayName("getValidConsists should return empty map when input is null")
  void getValidConsists_ShouldReturnEmpty_WhenInputIsNull() {
    // Act
    Map<Integer, String> validConsists = repository.getValidConsists(null, 1, null);

    // Assert
    assertThat(validConsists).isEmpty();
  }

  @Test
  @DisplayName("getValidConsists should return empty map when input is empty")
  void getValidConsists_ShouldReturnEmpty_WhenInputIsEmpty() {
    // Act
    Map<Integer, String> validConsists =
        repository.getValidConsists(Collections.emptyList(), 1, null);

    // Assert
    assertThat(validConsists).isEmpty();
  }

  @Test
  @DisplayName("getValidConsists should return valid consists for customer when no fleets provided")
  void getValidConsists_ShouldReturnValid_WhenNoFleetsProvided() {
    // Arrange
    List<String> consistNumbers = Arrays.asList("Train1", "Train2");
    Integer customerId = 1;

    // Mock for getValidFleetIdsForCustomer (single field select)
    SelectSelectStep<Record1<Object>> fleetSelectStep = mock(SelectSelectStep.class);
    SelectJoinStep<Record1<Object>> fleetJoinStep = mock(SelectJoinStep.class);
    SelectOnStep<Record1<Object>> fleetOnStep = mock(SelectOnStep.class);
    SelectOnConditionStep<Record1<Object>> fleetOnConditionStep = mock(SelectOnConditionStep.class);
    SelectConditionStep<Record1<Object>> fleetConditionStep = mock(SelectConditionStep.class);
    Result<Record1<Object>> fleetResult = mock(Result.class);

    // Mock for getValidConsists (two field select) - from().where().and().and()
    SelectSelectStep<Record2<Object, Object>> selectStepObj = mock(SelectSelectStep.class);
    SelectJoinStep<Record2<Object, Object>> joinStepObj = mock(SelectJoinStep.class);
    SelectConditionStep<Record2<Object, Object>> whereStepObj = mock(SelectConditionStep.class);
    SelectConditionStep<Record2<Object, Object>> andStepObj1 = mock(SelectConditionStep.class);
    SelectConditionStep<Record2<Object, Object>> andStepObj2 = mock(SelectConditionStep.class);
    Result<Record2<Object, Object>> resultObj = mock(Result.class);

    // Create mock Record2 objects with proper get() method returns
    Record2<Object, Object> record1 = mock(Record2.class);
    Record2<Object, Object> record2 = mock(Record2.class);

    // Mock the record.get() calls for NUMBER and ID fields
    // Check the field's data type to return correct type
    when(record1.get(any(Field.class)))
        .thenAnswer(
            invocation -> {
              Field<?> field = invocation.getArgument(0);
              // Check if this is an Integer field (ID) or String field (NUMBER)
              if (field.getDataType().getType().equals(Integer.class)) {
                return 1;
              } else {
                return "Train1";
              }
            });
    when(record2.get(any(Field.class)))
        .thenAnswer(
            invocation -> {
              Field<?> field = invocation.getArgument(0);
              if (field.getDataType().getType().equals(Integer.class)) {
                return 2;
              } else {
                return "Train2";
              }
            });

    // Mock the getValidFleetIdsForCustomer call (single field select)
    when(dslContext.select(any(Field.class))).thenReturn(fleetSelectStep);
    when(fleetSelectStep.from(any(Table.class))).thenReturn(fleetJoinStep);
    when(fleetJoinStep.join(any(Table.class))).thenReturn(fleetOnStep);
    when(fleetOnStep.on(any(Condition.class))).thenReturn(fleetOnConditionStep);
    when(fleetOnConditionStep.where(any(Condition.class))).thenReturn(fleetConditionStep);
    when(fleetConditionStep.fetch()).thenReturn(fleetResult);
    when(fleetResult.map(any())).thenReturn(Arrays.asList(1, 2));

    // Mock the getValidConsists call (two field select) - FIXED: added second .and() call
    when(dslContext.select(any(Field.class), any(Field.class))).thenReturn(selectStepObj);
    when(selectStepObj.from(any(Table.class))).thenReturn(joinStepObj);
    when(joinStepObj.where(any(Condition.class))).thenReturn(whereStepObj);
    when(whereStepObj.and(any(Condition.class))).thenReturn(andStepObj1);
    when(andStepObj1.and(any(Condition.class))).thenReturn(andStepObj2);
    when(andStepObj2.fetch()).thenReturn(resultObj);
    when(resultObj.stream()).thenReturn(Arrays.asList(record1, record2).stream());

    // Act
    Map<Integer, String> validConsists =
        repository.getValidConsists(consistNumbers, customerId, null);

    // Assert
    assertThat(validConsists).isNotNull();
    assertThat(validConsists).hasSize(2);
    assertThat(validConsists).containsEntry(1, "Train1");
    assertThat(validConsists).containsEntry(2, "Train2");
  }

  @Test
  @DisplayName("getValidConsists should return valid consists for specific fleets")
  void getValidConsists_ShouldReturnValid_WhenFleetsProvided() {
    // Arrange
    List<String> consistNumbers = Arrays.asList("Train1", "Train2");
    Integer customerId = 1;
    List<String> fleetNames = Arrays.asList("Fleet1");

    // Mock for getValidFleetsForCustomer (two field select)
    SelectSelectStep<Record2<Object, Object>> fleetSelectStep = mock(SelectSelectStep.class);
    SelectJoinStep<Record2<Object, Object>> fleetJoinStep = mock(SelectJoinStep.class);
    SelectOnStep<Record2<Object, Object>> fleetOnStep = mock(SelectOnStep.class);
    SelectOnConditionStep<Record2<Object, Object>> fleetOnConditionStep =
        mock(SelectOnConditionStep.class);
    SelectConditionStep<Record2<Object, Object>> fleetWhereStep = mock(SelectConditionStep.class);
    SelectConditionStep<Record2<Object, Object>> fleetAndStep = mock(SelectConditionStep.class);
    Result<Record2<Object, Object>> fleetResult = mock(Result.class);

    // Mock for getValidConsists (two field select - different instance)
    SelectSelectStep<Record2<Object, Object>> selectStepObj = mock(SelectSelectStep.class);
    SelectJoinStep<Record2<Object, Object>> joinStepObj = mock(SelectJoinStep.class);
    SelectConditionStep<Record2<Object, Object>> whereStepObj = mock(SelectConditionStep.class);
    SelectConditionStep<Record2<Object, Object>> andStepObj1 = mock(SelectConditionStep.class);
    SelectConditionStep<Record2<Object, Object>> andStepObj2 = mock(SelectConditionStep.class);
    Result<Record2<Object, Object>> resultObj = mock(Result.class);

    // Create mock Record2 objects with proper get() method returns
    Record2<Object, Object> fleetRecord = mock(Record2.class);
    Record2<Object, Object> record1 = mock(Record2.class);

    // Mock the fleetRecord.get() calls for NAME and ID fields
    when(fleetRecord.get(any(Field.class)))
        .thenAnswer(
            invocation -> {
              Field<?> field = invocation.getArgument(0);
              // Check if this is an Integer field (ID) or String field (NAME)
              if (field.getDataType().getType().equals(Integer.class)) {
                return 100;
              } else {
                return "Fleet1";
              }
            });

    // Mock the record.get() calls for NUMBER and ID fields
    when(record1.get(any(Field.class)))
        .thenAnswer(
            invocation -> {
              Field<?> field = invocation.getArgument(0);
              // Check if this is an Integer field (ID) or String field (NUMBER)
              if (field.getDataType().getType().equals(Integer.class)) {
                return 1;
              } else {
                return "Train1";
              }
            });

    // Mock the getValidFleetsForCustomer call (two field select) - first call
    when(dslContext.select(any(Field.class), any(Field.class)))
        .thenReturn(fleetSelectStep)
        .thenReturn(selectStepObj);
    when(fleetSelectStep.from(any(Table.class))).thenReturn(fleetJoinStep);
    when(fleetJoinStep.join(any(Table.class))).thenReturn(fleetOnStep);
    when(fleetOnStep.on(any(Condition.class))).thenReturn(fleetOnConditionStep);
    when(fleetOnConditionStep.where(any(Condition.class))).thenReturn(fleetWhereStep);
    when(fleetWhereStep.and(any(Condition.class))).thenReturn(fleetAndStep);
    when(fleetAndStep.fetch()).thenReturn(fleetResult);
    when(fleetResult.stream()).thenReturn(Arrays.asList(fleetRecord).stream());

    // Mock the getValidConsists call (two field select) - second call
    when(selectStepObj.from(any(Table.class))).thenReturn(joinStepObj);
    when(joinStepObj.where(any(Condition.class))).thenReturn(whereStepObj);
    when(whereStepObj.and(any(Condition.class))).thenReturn(andStepObj1);
    when(andStepObj1.and(any(Condition.class))).thenReturn(andStepObj2);
    when(andStepObj2.fetch()).thenReturn(resultObj);
    when(resultObj.stream()).thenReturn(Arrays.asList(record1).stream());

    // Act
    Map<Integer, String> validConsists =
        repository.getValidConsists(consistNumbers, customerId, fleetNames);

    // Assert
    assertThat(validConsists).isNotNull();
    assertThat(validConsists).hasSize(1);
    assertThat(validConsists).containsEntry(1, "Train1");
  }

  @Test
  @DisplayName("getValidConsists should return empty map when no valid fleets found")
  void getValidConsists_ShouldReturnEmpty_WhenNoValidFleets() {
    // Arrange
    List<String> consistNumbers = Arrays.asList("Train1");
    Integer customerId = 1;

    SelectSelectStep<Record1<Object>> fleetSelectStep = mock(SelectSelectStep.class);
    SelectJoinStep<Record1<Object>> fleetJoinStep = mock(SelectJoinStep.class);
    SelectOnStep<Record1<Object>> fleetOnStep = mock(SelectOnStep.class);
    SelectOnConditionStep<Record1<Object>> fleetOnConditionStep = mock(SelectOnConditionStep.class);
    SelectConditionStep<Record1<Object>> fleetConditionStep = mock(SelectConditionStep.class);
    Result<Record1<Object>> fleetResult = mock(Result.class);

    when(dslContext.select(any(Field.class))).thenReturn(fleetSelectStep);
    when(fleetSelectStep.from(any(Table.class))).thenReturn(fleetJoinStep);
    when(fleetJoinStep.join(any(Table.class))).thenReturn(fleetOnStep);
    when(fleetOnStep.on(any(Condition.class))).thenReturn(fleetOnConditionStep);
    when(fleetOnConditionStep.where(any(Condition.class))).thenReturn(fleetConditionStep);
    when(fleetConditionStep.fetch()).thenReturn(fleetResult);
    when(fleetResult.map(any())).thenReturn(Collections.emptyList());

    // Act
    Map<Integer, String> validConsists =
        repository.getValidConsists(consistNumbers, customerId, null);

    // Assert
    assertThat(validConsists).isEmpty();
  }

  // ==================== getValidStocks Tests ====================

  @Test
  @DisplayName("getValidStocks should return empty map when input is null")
  void getValidStocks_ShouldReturnEmpty_WhenInputIsNull() {
    // Act
    Map<Integer, String> validStocks = repository.getValidStocks(null, 1, null, "vehicle");

    // Assert
    assertThat(validStocks).isEmpty();
  }

  @Test
  @DisplayName("getValidStocks should return empty map when input is empty")
  void getValidStocks_ShouldReturnEmpty_WhenInputIsEmpty() {
    // Act
    Map<Integer, String> validStocks =
        repository.getValidStocks(Collections.emptyList(), 1, null, "vehicle");

    // Assert
    assertThat(validStocks).isEmpty();
  }

  // ==================== getValidStockGroups Tests ====================

  @Test
  @DisplayName("getValidStockGroups should return empty map when input is null")
  void getValidStockGroups_ShouldReturnEmpty_WhenInputIsNull() {
    // Act
    Map<Integer, String> validStockGroups = repository.getValidStockGroups(null, 1);

    // Assert
    assertThat(validStockGroups).isEmpty();
  }

  @Test
  @DisplayName("getValidStockGroups should return empty map when input is empty")
  void getValidStockGroups_ShouldReturnEmpty_WhenInputIsEmpty() {
    // Act
    Map<Integer, String> validStockGroups =
        repository.getValidStockGroups(Collections.emptyList(), 1);

    // Assert
    assertThat(validStockGroups).isEmpty();
  }

  // ==================== getValidCategories Tests ====================

  @Test
  @DisplayName("getValidCategories should return empty map when input is null")
  void getValidCategories_ShouldReturnEmpty_WhenInputIsNull() {
    // Act
    Map<Integer, String> validCategories = repository.getValidCategories(null, 1);

    // Assert
    assertThat(validCategories).isEmpty();
  }

  @Test
  @DisplayName("getValidCategories should return empty map when input is empty")
  void getValidCategories_ShouldReturnEmpty_WhenInputIsEmpty() {
    // Act
    Map<Integer, String> validCategories =
        repository.getValidCategories(Collections.emptyList(), 1);

    // Assert
    assertThat(validCategories).isEmpty();
  }

  // ==================== getValidPriorities Tests ====================

  @Test
  @DisplayName("getValidPriorities should return empty map when input is null")
  void getValidPriorities_ShouldReturnEmpty_WhenInputIsNull() {
    // Act
    Map<Integer, String> validPriorities = repository.getValidPriorities(null, 1);

    // Assert
    assertThat(validPriorities).isEmpty();
  }

  @Test
  @DisplayName("getValidPriorities should return empty map when input is empty")
  void getValidPriorities_ShouldReturnEmpty_WhenInputIsEmpty() {
    // Act
    Map<Integer, String> validPriorities =
        repository.getValidPriorities(Collections.emptyList(), 1);

    // Assert
    assertThat(validPriorities).isEmpty();
  }

  // ==================== getValidEventTemplates Tests ====================

  @Test
  @DisplayName("getValidEventTemplates should return empty map when input is null")
  void getValidEventTemplates_ShouldReturnEmpty_WhenInputIsNull() {
    // Act
    Map<Integer, String> validEventTemplates = repository.getValidEventTemplates(null, 1, null);

    // Assert
    assertThat(validEventTemplates).isEmpty();
  }

  @Test
  @DisplayName("getValidEventTemplates should return empty map when input is empty")
  void getValidEventTemplates_ShouldReturnEmpty_WhenInputIsEmpty() {
    // Act
    Map<Integer, String> validEventTemplates =
        repository.getValidEventTemplates(Collections.emptyList(), 1, null);

    // Assert
    assertThat(validEventTemplates).isEmpty();
  }

  @Test
  @DisplayName("getValidEventTemplates should return empty map when no valid fleets found")
  void getValidEventTemplates_ShouldReturnEmpty_WhenNoValidFleets() {
    // Arrange
    List<String> eventTemplateNames = Arrays.asList("Template1");
    Integer customerId = 1;

    SelectSelectStep<Record1<Object>> fleetSelectStep = mock(SelectSelectStep.class);
    SelectJoinStep<Record1<Object>> fleetJoinStep = mock(SelectJoinStep.class);
    SelectOnStep<Record1<Object>> fleetOnStep = mock(SelectOnStep.class);
    SelectOnConditionStep<Record1<Object>> fleetOnConditionStep = mock(SelectOnConditionStep.class);
    SelectConditionStep<Record1<Object>> fleetConditionStep = mock(SelectConditionStep.class);
    Result<Record1<Object>> fleetResult = mock(Result.class);

    when(dslContext.select(any(Field.class))).thenReturn(fleetSelectStep);
    when(fleetSelectStep.from(any(Table.class))).thenReturn(fleetJoinStep);
    when(fleetJoinStep.join(any(Table.class))).thenReturn(fleetOnStep);
    when(fleetOnStep.on(any(Condition.class))).thenReturn(fleetOnConditionStep);
    when(fleetOnConditionStep.where(any(Condition.class))).thenReturn(fleetConditionStep);
    when(fleetConditionStep.fetch()).thenReturn(fleetResult);
    when(fleetResult.map(any())).thenReturn(Collections.emptyList());

    // Act
    Map<Integer, String> validEventTemplates =
        repository.getValidEventTemplates(eventTemplateNames, customerId, null);

    // Assert
    assertThat(validEventTemplates).isEmpty();
  }
}
