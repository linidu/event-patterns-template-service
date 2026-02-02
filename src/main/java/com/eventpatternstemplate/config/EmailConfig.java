package com.eventpatternstemplate.config;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("email")
@Getter
@Setter
@NoArgsConstructor
public class EmailConfig {

  private String host;
  private String user;
  private String password;
  private String from;
  private String senderName;
  private int port;
}
