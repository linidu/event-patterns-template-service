package com.eventpatternstemplate.email.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Data
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class EmailTemplateRecord {
  private Integer id;
  private String templateName;
  private String subject;
  private String body;
  private String recipients;
  private String cc;
  private String type;
  private String customerName;
  private Integer customerId;
  private String applicability;
}
