package com.eventpatternstemplate.repository;

import com.eventpatternstemplate.dto.EventPatternTemplateDto;
import com.eventpatternstemplate.model.EventPatternTemplateResponse;
import java.util.List;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EventPatternsTemplateRepository {

  Long insertEventPatternTemplate(EventPatternTemplateDto eptDto);

  Long updateEventPatternTemplate(EventPatternTemplateDto eptDto);

  EventPatternTemplateResponse findEventPatternById(Integer customerId, Long id);

  Page<EventPatternTemplateResponse> searchEventPatternTemplates(
      Integer customerId,
      String title,
      List<String> fleetNames,
      List<String> groupBy,
      List<Boolean> published,
      Pageable pageable);

  List<EventPatternTemplateResponse> findEventPatternByGroup(
      Integer customerId, String eventPatternGroup, List<String> fleets);

  void unpublishEventPatternTemplate(
      @NonNull Integer customerId, @NonNull String eventPatternTemplateName);

  EventPatternTemplateResponse getEventPatternByName(String realm, String name);
}
