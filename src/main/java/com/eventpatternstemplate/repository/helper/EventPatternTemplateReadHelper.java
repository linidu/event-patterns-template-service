package com.eventpatternstemplate.repository.helper;

import com.core.typesafe.ModuleConfiguration;
import com.eventpatternstemplate.config.constants.ColumnNames;
import com.eventpatternstemplate.config.constants.Constants;
import com.eventpatternstemplate.dto.EventPatternTemplateDto;
import com.eventpatternstemplate.model.EventPatternTemplateRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jooq.DSLContext;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

/**
 * Helper class for read operations related to EventPatternsTemplate repository. Contains all the
 * methods for fetching and filtering event pattern template entities.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventPatternTemplateReadHelper {

  private final DSLContext dslContext;
  private final ModuleConfiguration mc;

  /**
   * Filter stocks by stock type.
   *
   * @param stocks the list of stocks
   * @param stockType the stock type to filter by
   * @return filtered list of stocks
   */
  public List<EventPatternTemplateRequest.Stock> filterStocksByType(
      List<EventPatternTemplateRequest.Stock> stocks, int stockType) {
    if (stocks == null) {
      return new ArrayList<>();
    }

    List<EventPatternTemplateRequest.Stock> filteredStocks =
        stocks.stream()
            .filter(
                s -> {
                  if (s == null) {
                    log.debug("Encountered null stock entry while filtering");
                    return false;
                  }
                  if (s.getStockType() == null) {
                    log.debug("Stock with ID {} has null type", s.getStockNumber());
                    return false;
                  }
                  return s.getStockType() == stockType;
                })
            .toList();

    log.debug(
        "Filtered {} stocks of type {} from total {} stocks",
        filteredStocks.size(),
        stockType,
        stocks.size());
    return filteredStocks;
  }

  /**
   * Check if two objects are equal, handling null values.
   *
   * @param obj1 first object
   * @param obj2 second object
   * @return true if objects are equal or both null
   */
  public boolean equal(Object obj1, Object obj2) {
    if (obj1 == null && obj2 == null) {
      return true;
    }
    if (obj1 == null || obj2 == null) {
      return false;
    }
    return obj1.equals(obj2);
  }

  /**
   * Fetch an existing template by ID using a single optimized query.
   *
   * @param templateId the template ID
   * @param customerId the customer ID
   * @return the existing template as DTO
   */
  public EventPatternTemplateDto fetchExistingTemplate(Long templateId, Integer customerId) {
    String sql = mc.getQuery(Constants.GET_TEMPLATE_DTO_BY_ID_QUERY);

    return dslContext
        .resultQuery(sql, templateId, customerId)
        .fetchOneInto(EventPatternTemplateDto.class);
  }

  /**
   * Helper method to get stock type IDs by stock IDs. Fetches all stocks in a single database call
   * for better performance.
   *
   * @param stockIds List of stock IDs to query
   * @return Map containing stock ID to stock type ID, or empty map if not found
   */
  public Map<Integer, Integer> getStockInfoById(List<Integer> stockIds) {
    if (CollectionUtils.isEmpty(stockIds)) {
      return Collections.emptyMap();
    }

    // Build dynamic IN clause with placeholders
    String placeholders = stockIds.stream().map(id -> "?").collect(Collectors.joining(", "));

    // Get query from configuration and format with placeholders
    String queryTemplate = mc.getQuery(Constants.GET_STOCK_INFO_BY_ID_QUERY);
    String query = String.format(queryTemplate, placeholders);

    // Pass stock IDs as separate parameters
    Object[] params = stockIds.toArray();

    return dslContext.resultQuery(query, params).fetch().stream()
        .collect(
            Collectors.toMap(
                record -> record.get(ColumnNames.STOCK_ID, Integer.class),
                record -> record.get(ColumnNames.STOCK_TYPE_ID, Integer.class)));
  }

  /**
   * Fetch the email template name by its ID.
   *
   * @param templateId the email template ID
   * @return the email template name, or null if not found
   */
  public String getEmailTemplateNameById(Long templateId) {
    String sql = mc.getQuery(Constants.GET_EMAIL_TEMPLATE_NAME_BY_ID_QUERY);
    return dslContext
        .resultQuery(sql, templateId)
        .fetchOptional()
        .map(record -> record.get(ColumnNames.EMAIL_TEMPLATE_NAME, String.class))
        .orElse(null);
  }
}
