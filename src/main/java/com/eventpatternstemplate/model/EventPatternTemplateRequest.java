package com.eventpatternstemplate.model;

import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventPatternTemplateRequest {
  private Long id;
  private String realm;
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

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Fleet {
    private String fleetName;
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class ConsistNumber {
    private String consistNumber;
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Stock {
    private String stockNumber;
    private Integer stockType;
  }

  public static class Unit extends Stock {
    public Unit() {
      super();
    }
  }

  public static class Vehicle extends Stock {
    public Vehicle() {
      super();
    }
  }

  public static class Loco extends Stock {
    public Loco() {
      super();
    }
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class StockGroup {
    private String stockGroup;
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Category {
    private String category;
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Priority {
    private String priority;
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class EventTemplate {
    private String templateName;
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Location {
    private String locationName;
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Milepost {
    private String milepostName;
  }
}
