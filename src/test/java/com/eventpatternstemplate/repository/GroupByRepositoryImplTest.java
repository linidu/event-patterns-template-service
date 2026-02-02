package com.eventpatternstemplate.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.core.typesafe.ModuleConfiguration;
import com.eventpatternstemplate.config.constants.ColumnNames;
import com.eventpatternstemplate.exceptions.EventPatternTemplateException;
import com.eventpatternstemplate.model.GroupByResponse;
import com.eventpatternstemplate.repository.impl.GroupByRepositoryImpl;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.Result;
import org.jooq.ResultQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessException;

/**
 * Unit test for GroupByRepository. Tests the repository implementation with mocked dependencies.
 */
class GroupByRepositoryImplTest {

  private static final String TEST_REALM = "irishrail";
  private static final String TEST_QUERY = "SELECT * FROM group_by";

  private GroupByRepositoryImpl repository;
  private ModuleConfiguration mc;
  private DSLContext dslContext;
  private ResultQuery<Record> resultQuery;
  private Result<Record> result;
  private Record record;

  @BeforeEach
  void setUp() {
    mc = mock(ModuleConfiguration.class);
    dslContext = mock(DSLContext.class);
    resultQuery = mock(ResultQuery.class);
    result = mock(Result.class);
    record = mock(Record.class);

    repository = new GroupByRepositoryImpl(mc, dslContext);
  }

  @Test
  @DisplayName("Should return all group by options when database query succeeds")
  void findAllGroupByOptions_ShouldReturnAllOptions_WhenQuerySucceeds() {
    // Arrange
    when(mc.getQuery(anyString())).thenReturn(TEST_QUERY);
    when(dslContext.resultQuery(TEST_QUERY)).thenReturn(resultQuery);
    when(resultQuery.fetch()).thenReturn(result);

    Record record1 = mock(Record.class);
    Record record2 = mock(Record.class);
    Record record3 = mock(Record.class);

    when(record1.get(ColumnNames.ID, Integer.class)).thenReturn(1);
    when(record1.get(ColumnNames.NAME, String.class)).thenReturn("Milepost");
    when(record2.get(ColumnNames.ID, Integer.class)).thenReturn(2);
    when(record2.get(ColumnNames.NAME, String.class)).thenReturn("Location");
    when(record3.get(ColumnNames.ID, Integer.class)).thenReturn(3);
    when(record3.get(ColumnNames.NAME, String.class)).thenReturn("Vehicle");

    when(result.map(any()))
        .thenAnswer(
            invocation -> {
              var mapper = invocation.getArgument(0);
              return List.of(
                  GroupByResponse.builder().id(1).name("Milepost").build(),
                  GroupByResponse.builder().id(2).name("Location").build(),
                  GroupByResponse.builder().id(3).name("Vehicle").build());
            });

    // Act
    List<GroupByResponse> resultList = repository.findAllGroupByOptions(TEST_REALM);

    // Assert
    assertThat(resultList).isNotNull().hasSize(3);
    assertThat(resultList)
        .extracting(GroupByResponse::getName)
        .containsExactly("Milepost", "Location", "Vehicle");
    assertThat(resultList).extracting(GroupByResponse::getId).containsExactly(1, 2, 3);

    verify(mc).getQuery(anyString());
    verify(dslContext).resultQuery(TEST_QUERY);
  }

  @Test
  @DisplayName("Should return empty list when no group by options exist")
  void findAllGroupByOptions_ShouldReturnEmptyList_WhenNoOptionsExist() {
    // Arrange
    when(mc.getQuery(anyString())).thenReturn(TEST_QUERY);
    when(dslContext.resultQuery(TEST_QUERY)).thenReturn(resultQuery);
    when(resultQuery.fetch()).thenReturn(result);
    when(result.map(any())).thenReturn(List.of());

    // Act
    List<GroupByResponse> resultList = repository.findAllGroupByOptions(TEST_REALM);

    // Assert
    assertThat(resultList).isNotNull().isEmpty();
  }

  @Test
  @DisplayName("Should throw EventPatternTemplateException when database error occurs")
  void findAllGroupByOptions_ShouldThrowException_WhenDatabaseErrorOccurs() {
    // Arrange
    when(mc.getQuery(anyString())).thenReturn(TEST_QUERY);
    when(dslContext.resultQuery(TEST_QUERY)).thenReturn(resultQuery);
    when(resultQuery.fetch()).thenThrow(new DataAccessException("Database connection failed") {});

    // Act & Assert
    assertThatThrownBy(() -> repository.findAllGroupByOptions(TEST_REALM))
        .isInstanceOf(EventPatternTemplateException.class)
        .hasMessageContaining("Error while fetching group by options");
  }

  @Test
  @DisplayName("Should return group by option when searching by existing name")
  void findGroupByByName_ShouldReturnOption_WhenNameExists() {
    // Arrange
    String existingName = "Milepost";
    when(mc.getQuery(anyString())).thenReturn(TEST_QUERY);
    when(dslContext.resultQuery(TEST_QUERY, existingName)).thenReturn(resultQuery);
    when(record.get(ColumnNames.ID, Integer.class)).thenReturn(1);
    when(record.get(ColumnNames.NAME, String.class)).thenReturn(existingName);

    when(resultQuery.fetchOptional())
        .thenAnswer(
            invocation -> {
              return Optional.of(record);
            });

    // Act
    Optional<GroupByResponse> result = repository.findGroupByByName(TEST_REALM, existingName);

    // Assert
    assertThat(result).isPresent();
    assertThat(result.get().getName()).isEqualTo(existingName);
    assertThat(result.get().getId()).isEqualTo(1);

    verify(dslContext).resultQuery(TEST_QUERY, existingName);
  }

  @Test
  @DisplayName("Should return group by option for Location")
  void findGroupByByName_ShouldReturnLocation_WhenSearchingForLocation() {
    // Arrange
    String locationName = "Location";
    when(mc.getQuery(anyString())).thenReturn(TEST_QUERY);
    when(dslContext.resultQuery(TEST_QUERY, locationName)).thenReturn(resultQuery);
    when(record.get(ColumnNames.ID, Integer.class)).thenReturn(2);
    when(record.get(ColumnNames.NAME, String.class)).thenReturn(locationName);

    when(resultQuery.fetchOptional())
        .thenAnswer(
            invocation -> {
              return Optional.of(record);
            });

    // Act
    Optional<GroupByResponse> result = repository.findGroupByByName(TEST_REALM, locationName);

    // Assert
    assertThat(result).isPresent();
    assertThat(result.get().getName()).isEqualTo(locationName);
    assertThat(result.get().getId()).isEqualTo(2);
  }

  @Test
  @DisplayName("Should return group by option for Vehicle")
  void findGroupByByName_ShouldReturnVehicle_WhenSearchingForVehicle() {
    // Arrange
    String vehicleName = "Vehicle";
    when(mc.getQuery(anyString())).thenReturn(TEST_QUERY);
    when(dslContext.resultQuery(TEST_QUERY, vehicleName)).thenReturn(resultQuery);
    when(record.get(ColumnNames.ID, Integer.class)).thenReturn(3);
    when(record.get(ColumnNames.NAME, String.class)).thenReturn(vehicleName);

    when(resultQuery.fetchOptional())
        .thenAnswer(
            invocation -> {
              return Optional.of(record);
            });

    // Act
    Optional<GroupByResponse> result = repository.findGroupByByName(TEST_REALM, vehicleName);

    // Assert
    assertThat(result).isPresent();
    assertThat(result.get().getName()).isEqualTo(vehicleName);
    assertThat(result.get().getId()).isEqualTo(3);
  }

  @Test
  @DisplayName("Should return empty optional when searching by non-existent name")
  void findGroupByByName_ShouldReturnEmpty_WhenNameDoesNotExist() {
    // Arrange
    String nonExistentName = "NonExistentGroupBy";
    when(mc.getQuery(anyString())).thenReturn(TEST_QUERY);
    when(dslContext.resultQuery(TEST_QUERY, nonExistentName)).thenReturn(resultQuery);
    when(resultQuery.fetchOptional()).thenReturn(Optional.empty());

    // Act
    Optional<GroupByResponse> result = repository.findGroupByByName(TEST_REALM, nonExistentName);

    // Assert
    assertThat(result).isEmpty();
  }

  @Test
  @DisplayName(
      "Should throw EventPatternTemplateException when database error occurs during search")
  void findGroupByByName_ShouldThrowException_WhenDatabaseErrorOccurs() {
    // Arrange
    String searchName = "Milepost";
    when(mc.getQuery(anyString())).thenReturn(TEST_QUERY);
    when(dslContext.resultQuery(TEST_QUERY, searchName)).thenReturn(resultQuery);
    when(resultQuery.fetchOptional()).thenThrow(new DataAccessException("Connection timeout") {});

    // Act & Assert
    assertThatThrownBy(() -> repository.findGroupByByName(TEST_REALM, searchName))
        .isInstanceOf(EventPatternTemplateException.class)
        .hasMessageContaining("Error while finding group by");
  }

  @Test
  @DisplayName("Should handle unexpected exception gracefully")
  void findGroupByByName_ShouldThrowException_WhenUnexpectedErrorOccurs() {
    // Arrange
    String searchName = "Location";
    when(mc.getQuery(anyString())).thenReturn(TEST_QUERY);
    when(dslContext.resultQuery(TEST_QUERY, searchName)).thenReturn(resultQuery);
    when(resultQuery.fetchOptional()).thenThrow(new RuntimeException("Unexpected error"));

    // Act & Assert
    assertThatThrownBy(() -> repository.findGroupByByName(TEST_REALM, searchName))
        .isInstanceOf(EventPatternTemplateException.class)
        .hasMessageContaining("Error while finding group by");
  }
}
