package com.eventpatternstemplate.dto;

import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventPatternTemplateDto {
  private Long id;
  private Integer customerId;
  private String title;
  private String rationale;
  private String groupBy;
  private Integer threshold;
  private Integer duration;
  private Long emailTemplateId;
  private String emailTemplateName;
  private Boolean published;
  private Instant createdTime;
  private Instant lastUpdatedTime;

  private List<Integer> epFleets;
  private List<Integer> epConsists;
  private List<Integer> epStocks;
  private List<Integer> epStockGroups;
  private List<Integer> epCategories;
  private List<Integer> epPriorities;
  private List<Integer> epEventTemplates;
  private List<Integer> epLocations;
  private List<Integer> epMileposts;
}
