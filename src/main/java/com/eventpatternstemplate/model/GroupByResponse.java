package com.eventpatternstemplate.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Represents a group by option response. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupByResponse {
  private Integer id;
  private String name;
}
