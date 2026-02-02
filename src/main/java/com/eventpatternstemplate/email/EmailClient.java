package com.eventpatternstemplate.email;

import com.emailservice.client.SendEmailRequestVM;

public interface EmailClient {
  void sendEmail(SendEmailRequestVM sendEmailRequestVM);
}
