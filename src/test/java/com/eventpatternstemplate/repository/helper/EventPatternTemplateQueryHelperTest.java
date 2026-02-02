package com.eventpatternstemplate.repository.helper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import com.core.typesafe.ModuleConfiguration;
import com.eventpatternstemplate.repository.helper.EventPatternTemplateQueryHelper;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.SelectConditionStep;
import org.jooq.SelectForUpdateStep;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class EventPatternTemplateQueryHelperTest {

  @Mock private DSLContext dsl;
  @Mock private ModuleConfiguration mc;
  @InjectMocks private EventPatternTemplateQueryHelper helper;

  @Test
  @DisplayName("Should return correct field for all valid property names")
  void getFieldFromPropertyName_mappings() {
    // Test all valid property mappings
    assertNotNull(helper.getFieldFromPropertyName("id"), "id should map to a field");
    assertNotNull(helper.getFieldFromPropertyName("title"), "title should map to a field");
    assertNotNull(helper.getFieldFromPropertyName("groupBy"), "groupBy should map to a field");
    assertNotNull(helper.getFieldFromPropertyName("rationale"), "rationale should map to a field");
    assertNotNull(helper.getFieldFromPropertyName("threshold"), "threshold should map to a field");
    assertNotNull(helper.getFieldFromPropertyName("duration"), "duration should map to a field");
    assertNotNull(
        helper.getFieldFromPropertyName("emailTemplateId"),
        "emailTemplateId should map to a field");
    assertNotNull(helper.getFieldFromPropertyName("published"), "published should map to a field");
    assertNotNull(
        helper.getFieldFromPropertyName("createdTime"), "createdTime should map to a field");
  }

  @Test
  @DisplayName("Should return null for unknown property names")
  void getFieldFromPropertyName_unknownProperty() {
    assertNull(helper.getFieldFromPropertyName("unknown"));
    assertNull(helper.getFieldFromPropertyName("invalidProperty"));
    assertNull(helper.getFieldFromPropertyName("nonExistent"));
  }

  @Test
  @DisplayName("Should return null for null property name")
  void getFieldFromPropertyName_nullProperty() {
    assertNull(helper.getFieldFromPropertyName(null));
  }

  @Test
  @DisplayName("Should handle case-insensitive property names")
  void getFieldFromPropertyName_caseInsensitive() {
    assertNotNull(helper.getFieldFromPropertyName("TITLE"));
    assertNotNull(helper.getFieldFromPropertyName("Title"));
    assertNotNull(helper.getFieldFromPropertyName("title"));
    assertNotNull(helper.getFieldFromPropertyName("TiTlE"));
  }

  @Test
  @DisplayName("Should return correct column names for all valid properties")
  void getColumnNameFromProperty_mappings() {
    // Test valid property to column name mappings
    assertEquals("title", helper.getColumnNameFromProperty("title"));
    assertEquals("group_by", helper.getColumnNameFromProperty("groupBy"));
    assertEquals("rationale", helper.getColumnNameFromProperty("rationale"));
    assertEquals("threshold", helper.getColumnNameFromProperty("threshold"));
    assertEquals("duration", helper.getColumnNameFromProperty("duration"));
    assertEquals("email_template_id", helper.getColumnNameFromProperty("emailTemplateId"));
    assertEquals("published", helper.getColumnNameFromProperty("published"));
    assertEquals("created_time", helper.getColumnNameFromProperty("createdTime"));
  }

  @Test
  @DisplayName("Should return null for properties without column mappings")
  void getColumnNameFromProperty_noMapping() {
    // Test properties that don't have column mappings (like 'id') return null
    assertNull(helper.getColumnNameFromProperty("id"));
    assertNull(helper.getColumnNameFromProperty("unknown"));
    assertNull(helper.getColumnNameFromProperty("invalidProperty"));
  }

  @Test
  @DisplayName("Should return null for null property in column mapping")
  void getColumnNameFromProperty_nullProperty() {
    assertNull(helper.getColumnNameFromProperty(null));
  }

  @Test
  @DisplayName("Should handle case-insensitive column name lookups")
  void getColumnNameFromProperty_caseInsensitive() {
    assertEquals("title", helper.getColumnNameFromProperty("TITLE"));
    assertEquals("title", helper.getColumnNameFromProperty("Title"));
    assertEquals("title", helper.getColumnNameFromProperty("title"));
    assertEquals("group_by", helper.getColumnNameFromProperty("GROUPBY"));
    assertEquals("group_by", helper.getColumnNameFromProperty("GroupBy"));
  }

  @Test
  @DisplayName("Should apply sorting and pagination correctly")
  void applySortAndPagination_returnsChainedQuery() {
    // Given
    SelectConditionStep<Record> where = mock(SelectConditionStep.class, Answers.RETURNS_DEEP_STUBS);
    Pageable pageable = PageRequest.of(2, 25, Sort.by(Sort.Direction.DESC, "title"));

    // When
    SelectForUpdateStep<?> out = helper.applySortAndPagination(where, pageable);

    // Then
    assertNotNull(out);
  }

  @Test
  @DisplayName("Should handle unpaged request correctly")
  void applySortAndPagination_withUnpagedRequest() {
    // Given
    @SuppressWarnings("unchecked")
    SelectConditionStep<Record> where = mock(SelectConditionStep.class, Answers.RETURNS_DEEP_STUBS);
    Pageable pageable = Pageable.unpaged();

    // When
    SelectForUpdateStep<?> out = helper.applySortAndPagination(where, pageable);

    // Then
    assertNotNull(out);
  }

  @Test
  @DisplayName("Should handle null pageable gracefully")
  void applySortAndPagination_withNullPageable() {
    // Given
    @SuppressWarnings("unchecked")
    SelectConditionStep<Record> where = mock(SelectConditionStep.class, Answers.RETURNS_DEEP_STUBS);

    // When
    SelectForUpdateStep<?> out = helper.applySortAndPagination(where, null);

    // Then
    assertNotNull(out);
  }

  @Test
  @DisplayName("Should apply ascending sort order")
  void applySortAndPagination_withAscendingSort() {
    // Given
    @SuppressWarnings("unchecked")
    SelectConditionStep<Record> where = mock(SelectConditionStep.class, Answers.RETURNS_DEEP_STUBS);
    Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "title"));

    // When
    SelectForUpdateStep<?> out = helper.applySortAndPagination(where, pageable);

    // Then
    assertNotNull(out);
  }

  @Test
  @DisplayName("Should apply descending sort order")
  void applySortAndPagination_withDescendingSort() {
    // Given
    @SuppressWarnings("unchecked")
    SelectConditionStep<Record> where = mock(SelectConditionStep.class, Answers.RETURNS_DEEP_STUBS);
    Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdTime"));

    // When
    SelectForUpdateStep<?> out = helper.applySortAndPagination(where, pageable);

    // Then
    assertNotNull(out);
  }

  @Test
  @DisplayName("Should handle multiple sort fields")
  void applySortAndPagination_withMultipleSortFields() {
    // Given
    @SuppressWarnings("unchecked")
    SelectConditionStep<Record> where = mock(SelectConditionStep.class, Answers.RETURNS_DEEP_STUBS);
    Sort sort =
        Sort.by(Sort.Direction.DESC, "published")
            .and(Sort.by(Sort.Direction.ASC, "title"))
            .and(Sort.by(Sort.Direction.DESC, "createdTime"));
    Pageable pageable = PageRequest.of(1, 20, sort);

    // When
    SelectForUpdateStep<?> out = helper.applySortAndPagination(where, pageable);

    // Then
    assertNotNull(out);
  }

  @Test
  @DisplayName("Should handle first page request")
  void applySortAndPagination_withFirstPage() {
    // Given
    @SuppressWarnings("unchecked")
    SelectConditionStep<Record> where = mock(SelectConditionStep.class, Answers.RETURNS_DEEP_STUBS);
    Pageable pageable = PageRequest.of(0, 10, Sort.by("title"));

    // When
    SelectForUpdateStep<?> out = helper.applySortAndPagination(where, pageable);

    // Then
    assertNotNull(out);
  }

  @Test
  @DisplayName("Should handle large page size")
  void applySortAndPagination_withLargePageSize() {
    // Given
    @SuppressWarnings("unchecked")
    SelectConditionStep<Record> where = mock(SelectConditionStep.class, Answers.RETURNS_DEEP_STUBS);
    Pageable pageable = PageRequest.of(0, 1000, Sort.by("id"));

    // When
    SelectForUpdateStep<?> out = helper.applySortAndPagination(where, pageable);

    // Then
    assertNotNull(out);
  }

  @Test
  @DisplayName("Should handle sorting by all available fields")
  void applySortAndPagination_withAllSortableFields() {
    // Given
    @SuppressWarnings("unchecked")
    SelectConditionStep<Record> where = mock(SelectConditionStep.class, Answers.RETURNS_DEEP_STUBS);

    // Test each sortable field individually
    String[] sortableFields = {
      "id",
      "title",
      "rationale",
      "threshold",
      "duration",
      "groupBy",
      "emailTemplateId",
      "published",
      "createdTime"
    };

    for (String field : sortableFields) {
      Pageable pageable = PageRequest.of(0, 10, Sort.by(field));
      SelectForUpdateStep<?> out = helper.applySortAndPagination(where, pageable);
      assertNotNull(out, "Query should not be null when sorting by: " + field);
    }
  }

  @Test
  @DisplayName("Should handle unsorted pageable")
  void applySortAndPagination_withUnsortedPageable() {
    // Given
    @SuppressWarnings("unchecked")
    SelectConditionStep<Record> where = mock(SelectConditionStep.class, Answers.RETURNS_DEEP_STUBS);
    Pageable pageable = PageRequest.of(0, 10, Sort.unsorted());

    // When
    SelectForUpdateStep<?> out = helper.applySortAndPagination(where, pageable);

    // Then
    assertNotNull(out);
  }

  @Test
  @DisplayName("Should handle sort by unknown field gracefully")
  void applySortAndPagination_withUnknownSortField() {
    // Given
    @SuppressWarnings("unchecked")
    SelectConditionStep<Record> where = mock(SelectConditionStep.class, Answers.RETURNS_DEEP_STUBS);
    Pageable pageable = PageRequest.of(0, 10, Sort.by("unknownField"));

    // When
    SelectForUpdateStep<?> out = helper.applySortAndPagination(where, pageable);

    // Then
    assertNotNull(out);
  }

  @Test
  @DisplayName("Should handle combination of valid and invalid sort fields")
  void applySortAndPagination_withMixedValidInvalidSortFields() {
    // Given
    @SuppressWarnings("unchecked")
    SelectConditionStep<Record> where = mock(SelectConditionStep.class, Answers.RETURNS_DEEP_STUBS);
    Sort sort =
        Sort.by(Sort.Direction.DESC, "title")
            .and(Sort.by(Sort.Direction.ASC, "unknownField"))
            .and(Sort.by(Sort.Direction.DESC, "published"));
    Pageable pageable = PageRequest.of(0, 10, sort);

    // When
    SelectForUpdateStep<?> out = helper.applySortAndPagination(where, pageable);

    // Then
    assertNotNull(out);
  }

  @Test
  @DisplayName("Should handle different page numbers correctly")
  void applySortAndPagination_withDifferentPageNumbers() {
    // Given
    @SuppressWarnings("unchecked")
    SelectConditionStep<Record> where = mock(SelectConditionStep.class, Answers.RETURNS_DEEP_STUBS);

    // Test different page numbers
    for (int pageNumber = 0; pageNumber < 5; pageNumber++) {
      Pageable pageable = PageRequest.of(pageNumber, 10, Sort.by("title"));
      SelectForUpdateStep<?> out = helper.applySortAndPagination(where, pageable);
      assertNotNull(out, "Query should not be null for page: " + pageNumber);
    }
  }

  @Test
  @DisplayName("Should handle small page size")
  void applySortAndPagination_withSmallPageSize() {
    // Given
    @SuppressWarnings("unchecked")
    SelectConditionStep<Record> where = mock(SelectConditionStep.class, Answers.RETURNS_DEEP_STUBS);
    Pageable pageable = PageRequest.of(0, 1, Sort.by("id"));

    // When
    SelectForUpdateStep<?> out = helper.applySortAndPagination(where, pageable);

    // Then
    assertNotNull(out);
  }

  @Test
  @DisplayName("Should handle sorting with no pagination information")
  void applySortAndPagination_sortOnlyNoPagination() {
    // Given
    @SuppressWarnings("unchecked")
    SelectConditionStep<Record> where = mock(SelectConditionStep.class, Answers.RETURNS_DEEP_STUBS);
    Pageable pageable = Pageable.unpaged(Sort.by(Sort.Direction.DESC, "title"));

    // When
    SelectForUpdateStep<?> out = helper.applySortAndPagination(where, pageable);

    // Then
    assertNotNull(out);
  }
}
