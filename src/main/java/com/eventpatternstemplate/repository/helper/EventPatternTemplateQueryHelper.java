package com.eventpatternstemplate.repository.helper;

import com.eventpatternstemplate.config.constants.ColumnNames;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jooq.Field;
import org.jooq.SelectConditionStep;
import org.jooq.SelectForUpdateStep;
import org.jooq.SortField;
import org.jooq.impl.DSL;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

/**
 * Helper class for building and executing queries related to event pattern templates. Contains
 * methods for sorting, mapping, and loading related entities.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventPatternTemplateQueryHelper {

  /**
   * Applies sorting and pagination to a query.
   *
   * @param query The query to which sorting and pagination should be applied
   * @param pageable The pagination and sorting information (0-based from Spring)
   * @return The query with sorting and pagination applied
   */
  public SelectForUpdateStep<?> applySortAndPagination(
      SelectConditionStep<?> query, Pageable pageable) {
    // Build the query step by step to avoid type casting issues
    List<SortField<?>> orderFields = new ArrayList<>();

    if (pageable != null && pageable.getSort().isSorted()) {
      for (Sort.Order order : pageable.getSort()) {
        String propertyName = order.getProperty();
        // Use qualified field names with "ept" table alias
        String columnName = getColumnNameFromProperty(propertyName);
        if (columnName != null) {
          Field<?> field = DSL.field(DSL.name("ept", columnName));
          orderFields.add(order.isAscending() ? field.asc() : field.desc());
        } else {
          log.warn("Unknown property for sorting: {}, skipping", propertyName);
        }
      }
    }

    // Default sorting if none provided or no valid sort fields - use qualified field name with
    // alias
    if (orderFields.isEmpty()) {
      orderFields.add(DSL.field(DSL.name("ept", ColumnNames.ID)).asc());
    }

    // If pageSize not provided (unpaged) or invalid (<= 0), load all records.
    if (pageable == null || pageable.isUnpaged() || pageable.getPageSize() <= 0) {
      return query.orderBy(orderFields).limit(Integer.MAX_VALUE).offset(0);
    }

    // Return the query with sorting and pagination applied
    return query
        .orderBy(orderFields)
        .limit(pageable.getPageSize())
        .offset((int) pageable.getOffset());
  }

  /** Maps a property name from the API to a JOOQ Field object. */
  public Field<?> getFieldFromPropertyName(String propertyName) {
    if (propertyName == null) {
      return null;
    }
    return FieldMapping.getField(propertyName.toLowerCase(Locale.ROOT));
  }

  /** Maps an API property name to its underlying database column name used in the queries. */
  public String getColumnNameFromProperty(String propertyName) {
    if (propertyName == null) {
      return null;
    }
    return FieldMapping.getColumnName(propertyName.toLowerCase(Locale.ROOT));
  }

  @Getter
  public static class StockTypeLookup {
    Set<Integer> unitTypeIds = new HashSet<>();
    Set<Integer> vehicleTypeIds = new HashSet<>();
    Set<Integer> locoTypeIds = new HashSet<>();
    Set<Integer> allowedTypeIds = new HashSet<>();
  }
}
