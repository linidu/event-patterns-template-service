package com.eventpatternstemplate.email.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Placeholders {

  private String eventPatternTitle;
  private String groupCriteria;
  private Integer eventCount;
  private String dateTime;
  private String aggregationKey;
}
