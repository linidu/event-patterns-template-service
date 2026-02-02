package com.eventpatternstemplate.endpoint;

import com.core.http.BadRequestException;
import com.core.http.NotFoundException;
import com.domain.Constants;
import com.eventpatternstemplate.service.EventPatternsTemplateService;
import com.openapi.api.EventPatternTemplatesApi;
import com.openapi.model.EventPatternTemplateRequestVM;
import com.openapi.model.EventPatternTemplateResponseVM;
import com.openapi.model.EventPatternsSortByVM;
import com.openapi.model.PaginatedEventPatternTemplateResponseContentVM;
import com.openapi.model.PaginatedEventPatternTemplateResponseVM;
import com.openapi.model.SortOrderVM;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
public class EventPatternsTemplatesEndpoint implements EventPatternTemplatesApi {

  @NonNull private final EventPatternsTemplateService eventPatternsTemplatesService;

  @Override
  public ResponseEntity<String> createEventPatternTemplate(
      String realm, EventPatternTemplateRequestVM request) {
    Long id = eventPatternsTemplatesService.createEventPatternTemplate(realm, request);

    return ResponseEntity.status(HttpStatus.CREATED).body(String.valueOf(id));
  }

  @Override
  public ResponseEntity<String> updateEventPatternTemplate(
      String realm, Long id, EventPatternTemplateRequestVM request) {
    Long updatedId = eventPatternsTemplatesService.updateEventPatternTemplate(realm, id, request);

    return ResponseEntity.ok(String.valueOf(updatedId));
  }

  @Override
  public ResponseEntity<EventPatternTemplateResponseVM> getEventPatternTemplatesById(
      String realm, Long id) {
    EventPatternTemplateResponseVM response =
        eventPatternsTemplatesService.getTemplateById(realm, id);

    if (response == null) {
      throw new NotFoundException("Template not found for id=" + id);
    }

    return ResponseEntity.ok(response);
  }

  @Override
  public ResponseEntity<PaginatedEventPatternTemplateResponseVM> getAllEventPatternTemplates(
      String realm,
      String title,
      List<String> fleetName,
      List<String> groupBy,
      List<Boolean> published,
      Integer page,
      Integer pageSize,
      EventPatternsSortByVM sortBy,
      SortOrderVM sortOrder) {

    int pageNumber = (page != null && page > 0) ? page - 1 : Constants.DEFAULT_PAGE;
    int size = (pageSize != null && pageSize > 0) ? pageSize : Constants.DEFAULT_PAGE_SIZE;

    Sort sort = Sort.unsorted();
    if (sortBy != null && sortOrder != null) {
      String field = sortBy.getValue();
      sort = Sort.by(Sort.Direction.fromString(sortOrder.getValue().toUpperCase()), field);
    }

    Pageable pageable = PageRequest.of(pageNumber, size, sort);

    Page<EventPatternTemplateResponseVM> resultPage =
        eventPatternsTemplatesService.searchEventPatternTemplates(
            realm, title, fleetName, groupBy, published, pageable);

    PaginatedEventPatternTemplateResponseContentVM content =
        new PaginatedEventPatternTemplateResponseContentVM()
            .data(resultPage.getContent())
            .totalNumber((int) resultPage.getTotalElements())
            .totalPages(resultPage.getTotalPages())
            .size(resultPage.getSize())
            .page(resultPage.getNumber() + 1);

    if (resultPage.getSort().isSorted()) {
      Map<String, Object> sortMap = new HashMap<>();
      resultPage
          .getSort()
          .forEach(
              order -> {
                sortMap.put("field", order.getProperty());
                sortMap.put("direction", order.getDirection().name().toLowerCase());
              });
      content.setSort(sortMap);
    }

    PaginatedEventPatternTemplateResponseVM response =
        new PaginatedEventPatternTemplateResponseVM().content(content);

    return ResponseEntity.ok(response);
  }

  @Override
  public ResponseEntity<Object> getXMLRulesByGroup(
      String realm, String groupBy, List<String> fleets) {
    var result = eventPatternsTemplatesService.getXmlRulesByGroup(realm, groupBy, fleets);
    return ResponseEntity.ok(result);
  }

  @Override
  public ResponseEntity<Void> unpublishEventPatternTemplate(String realm, String eventPatternName) {
    if (StringUtils.isEmpty(eventPatternName)) {
      throw new BadRequestException("Wrong event pattern name provided");
    }
    eventPatternsTemplatesService.unpublishEventPatternTemplate(realm, eventPatternName);
    return ResponseEntity.noContent().build();
  }
}
