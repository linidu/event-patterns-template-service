package com.eventpatternstemplate.email;

import com.emailservice.client.SendEmailRequestVM;
import com.eventpatternstemplate.config.EmailConfig;
import com.eventpatternstemplate.email.model.EmailTemplateDto;
import com.eventpatternstemplate.email.model.Placeholders;
import com.eventpatternstemplate.email.processor.EmailEntityProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailServiceImpl implements EmailService {
  private final EmailClient emailClient;
  private final EmailEntityProcessor emailEntityProcessor;
  private final String from;
  private final String senderName;

  public EmailServiceImpl(
      EmailConfig config, EmailClient emailClient, EmailEntityProcessor emailEntityProcessor) {
    this.emailClient = emailClient;
    this.emailEntityProcessor = emailEntityProcessor;
    this.from = config.getFrom();
    this.senderName = config.getSenderName();
  }

  @Override
  public void sendEmail(Placeholders placeholders, EmailTemplateDto emailTemplate) {
    log.debug("Sending Email for event: {}", placeholders.getEventPatternTitle());

    String formattedBody =
        emailEntityProcessor.injectPlaceholders(emailTemplate.getBody(), placeholders);
    String formattedSubject =
        emailEntityProcessor.injectPlaceholders(emailTemplate.getSubject(), placeholders);

    SendEmailRequestVM sendEmailRequest = new SendEmailRequestVM();
    sendEmailRequest.setFrom(from);
    sendEmailRequest.setSenderName(senderName);
    sendEmailRequest.setTo(emailTemplate.getRecipients());
    sendEmailRequest.setCc(emailTemplate.getCc());
    sendEmailRequest.setSubject(formattedSubject);
    sendEmailRequest.setMessage(formattedBody);

    emailClient.sendEmail(sendEmailRequest);
  }
}
