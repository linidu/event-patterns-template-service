package com.eventpatternstemplate.model;

import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class EventPatternTemplateResponse {
  private Long id;
  private String title;
  private String rationale;
  private String groupBy;
  private Integer threshold;
  private Integer duration;
  private Boolean published;
  private Long emailTemplateId;
  private String emailTemplateName;
  private Instant createdTime;
  private Instant lastUpdatedTime;

  private List<Fleet> eventPatternFleets;
  private List<ConsistNumber> eventPatternConsistNumbers;
  private List<Stock> eventPatternStocks;
  private List<Unit> eventPatternUnitNumbers;
  private List<Vehicle> eventPatternVehicleNumbers;
  private List<Loco> eventPatternLocoNumbers;
  private List<StockGroup> eventPatternStockGroups;
  private List<Category> eventPatternCategories;
  private List<Priority> eventPatternPriorities;
  private List<EventTemplate> eventPatternEventTemplates;
  private List<Location> eventPatternLocations;
  private List<Milepost> eventPatternMileposts;

  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Fleet {
    private String fleetName;
  }

  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  public static class ConsistNumber {
    private String consistNumber;
  }

  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Stock {
    private String stockNumber;
    private String stockType;
  }

  @Getter
  @Setter
  @NoArgsConstructor
  public static class Unit extends Stock {}

  @Getter
  @Setter
  @NoArgsConstructor
  public static class Vehicle extends Stock {}

  @Getter
  @Setter
  @NoArgsConstructor
  public static class Loco extends Stock {}

  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  public static class StockGroup {
    private String stockGroup;
  }

  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Category {
    private String category;
  }

  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Priority {
    private String priority;
  }

  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  public static class EventTemplate {
    private String templateName;
  }

  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Location {
    private String locationName;
  }

  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Milepost {
    private String milepostName;
  }
}
