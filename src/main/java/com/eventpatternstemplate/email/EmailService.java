package com.eventpatternstemplate.email;

import com.eventpatternstemplate.email.model.EmailTemplateDto;
import com.eventpatternstemplate.email.model.Placeholders;

public interface EmailService {
  void sendEmail(Placeholders placeholders, EmailTemplateDto emailTemplate);
}
