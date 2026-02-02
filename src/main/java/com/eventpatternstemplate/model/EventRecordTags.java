package com.eventpatternstemplate.model;

public enum EventRecordTags {
  REALM("customerName"),
  FLEETNAME("fleetName"),
  EVENTTEMPLATENAME("eventTemplateName"),
  STOCKNAME("stockName"),
  CONSISTNAME("consistName"),
  CONSISTNUMBER("consistNumber"),
  STOCKGROUPS("stockGroups"),
  GPSLOCATIONCODE("gpsLocationCode"),
  GPSLOCATIONNAME("gpsLocationName"),
  GPSLATITUDE("gpsLatitude"),
  GPSLONGITUDE("gpsLongitude"),
  MILEPOSTNAME("milepostName"),

  CATEGORYNAME("eventCategory"),
  PRIORITYNAME("eventPriority");

  private String value;

  EventRecordTags(String value) {
    this.value = value;
  }

  public String getValue() {
    return value;
  }

  @Override
  public String toString() {
    return String.valueOf(value);
  }
}
