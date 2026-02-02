package com.eventpatternstemplate.mapper;

import com.eventpatternstemplate.dto.EventPatternTemplateDto;
import com.openapi.model.EventPatternTemplateRequestVM;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Mapper class responsible for mapping EventPatternTemplateRequestVM to EventPatternTemplateDto.
 * This class handles the data transformation after validation has been performed.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventPatternTemplateDtoMapper {

  /**
   * Maps validated request data to DTO.
   *
   * @param request the validated request
   * @param customerId the customer ID
   * @param validatedFleetIds validated fleet IDs from validation
   * @param validatedConsistIds validated consist IDs from validation
   * @param validatedStockIds validated stock IDs from validation
   * @param validatedStockGroupIds validated stock group IDs from validation
   * @param validatedCategoryIds validated category IDs from validation
   * @param validatedPriorityIds validated priority IDs from validation
   * @param validatedEventTemplateIds validated event template IDs from validation
   * @param validatedLocationIds validated location IDs from validation
   * @param validatedMilepostIds validated milepost IDs from validation
   * @return the mapped DTO
   */
  public EventPatternTemplateDto mapToDto(
      EventPatternTemplateRequestVM request,
      Integer customerId,
      List<Integer> validatedFleetIds,
      List<Integer> validatedConsistIds,
      List<Integer> validatedStockIds,
      List<Integer> validatedStockGroupIds,
      List<Integer> validatedCategoryIds,
      List<Integer> validatedPriorityIds,
      List<Integer> validatedEventTemplateIds,
      List<Integer> validatedLocationIds,
      List<Integer> validatedMilepostIds) {

    Instant now = Instant.now();
    Instant created = request.getCreatedTime() != null ? request.getCreatedTime() : now;
    Instant updated = request.getLastUpdatedTime() != null ? request.getLastUpdatedTime() : now;

    EventPatternTemplateDto dto = new EventPatternTemplateDto();

    // Set ID and customer
    dto.setId(request.getId());
    dto.setCustomerId(customerId);

    // Set basic fields
    dto.setTitle(request.getTitle());
    dto.setRationale(request.getRationale());
    dto.setThreshold(request.getThreshold());
    dto.setDuration(request.getDuration());
    dto.setGroupBy(request.getGroupBy());
    dto.setEmailTemplateId(request.getEmailTemplateId());
    dto.setPublished(request.getPublished() != null ? request.getPublished() : false);

    // Set timestamps
    dto.setCreatedTime(created);
    dto.setLastUpdatedTime(updated);

    // Set validated entity IDs
    dto.setEpFleets(validatedFleetIds);
    dto.setEpConsists(validatedConsistIds);
    dto.setEpStocks(validatedStockIds);
    dto.setEpStockGroups(validatedStockGroupIds);
    dto.setEpCategories(validatedCategoryIds);
    dto.setEpPriorities(validatedPriorityIds);
    dto.setEpEventTemplates(validatedEventTemplateIds);
    dto.setEpLocations(validatedLocationIds);
    dto.setEpMileposts(validatedMilepostIds);

    return dto;
  }

  /**
   * Simple mapping method that uses a map of validated entity IDs.
   *
   * @param request the validated request
   * @param customerId the customer ID
   * @param validatedEntityIds map of entity type to validated IDs
   * @return the mapped DTO
   */
  public EventPatternTemplateDto mapToDto(
      EventPatternTemplateRequestVM request,
      Integer customerId,
      Map<String, List<Integer>> validatedEntityIds) {

    return mapToDto(
        request,
        customerId,
        validatedEntityIds.get("fleets"),
        validatedEntityIds.get("consists"),
        validatedEntityIds.get("stocks"),
        validatedEntityIds.get("stockGroups"),
        validatedEntityIds.get("categories"),
        validatedEntityIds.get("priorities"),
        validatedEntityIds.get("eventTemplates"),
        validatedEntityIds.get("locations"),
        validatedEntityIds.get("mileposts"));
  }
}
