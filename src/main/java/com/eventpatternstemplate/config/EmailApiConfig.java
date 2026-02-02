package com.eventpatternstemplate.config;

import com.emailservice.client.EmailApi;
import com.emailservice.client.SendEmailRequestVM;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EmailApiConfig {

  /** This is a dummy implementation of the EmailApi interface. */
  @Bean
  public EmailApi emailApi() {
    return new EmailApi() {
      @Override
      public void sendEmail(SendEmailRequestVM sendEmailRequestVM) {
        super.sendEmail(sendEmailRequestVM);
      }
    };
  }
}
