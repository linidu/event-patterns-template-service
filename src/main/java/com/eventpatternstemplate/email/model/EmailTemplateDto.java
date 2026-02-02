package com.eventpatternstemplate.email.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmailTemplateDto {
  @JsonProperty private Integer id;
  @JsonProperty private String clientName;
  @JsonProperty private String templateName;
  @JsonProperty private String subject;
  @JsonProperty private String body;
  @JsonProperty private List<String> recipients;
  @JsonProperty private List<String> cc;
  @JsonProperty private String type;
}
