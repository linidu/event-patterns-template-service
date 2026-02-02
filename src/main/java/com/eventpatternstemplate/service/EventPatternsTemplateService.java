package com.eventpatternstemplate.service;

import com.openapi.model.EventPatternTemplateRequestVM;
import com.openapi.model.EventPatternTemplateResponseVM;
import jakarta.validation.Valid;
import java.util.List;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EventPatternsTemplateService {

  Long createEventPatternTemplate(String realm, @Valid EventPatternTemplateRequestVM request);

  Long updateEventPatternTemplate(
      String realm, Long id, @Valid EventPatternTemplateRequestVM request);

  EventPatternTemplateResponseVM getTemplateById(String realm, Long id);

  Page<EventPatternTemplateResponseVM> searchEventPatternTemplates(
      String realm,
      String title,
      List<String> fleetNames,
      List<String> groupBy,
      List<Boolean> published,
      Pageable pageable);

  void unpublishEventPatternTemplate(@NonNull String realm, @NonNull String eventTemplateName);

  String getXmlRulesByGroup(
      @NonNull String realm, @NonNull String eventPatternGroup, List<String> fleetNames);
}
