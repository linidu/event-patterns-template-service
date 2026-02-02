package com.eventpatternstemplate.listner;

import static java.time.ZoneOffset.UTC;
import static java.util.Objects.nonNull;
import static org.apache.commons.lang3.ObjectUtils.defaultIfNull;

import com.EventPattern;
import com.eventpatternstemplate.email.EmailService;
import com.eventpatternstemplate.email.model.EmailTemplateDto;
import com.eventpatternstemplate.email.model.EmailTemplateRecord;
import com.eventpatternstemplate.email.model.Placeholders;
import com.eventpatternstemplate.email.processor.EmailDateFormatter;
import com.eventpatternstemplate.model.EventPatternTemplateResponse;
import com.eventpatternstemplate.repository.EmailTemplateRepository;
import com.eventpatternstemplate.repository.EventPatternsTemplateRepository;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventPatternNotificationProcessor {

  private final EventPatternsTemplateRepository eventPatternsTemplateRepository;
  private final EmailTemplateRepository emailTemplateRepository;
  private final EmailService emailService;

  /**
   * Processes the incoming EventPattern record, retrieves the associated templates, and triggers
   * the notification flow.
   *
   * @param eventPattern The incoming Avro record containing event details.
   */
  public void processAndSendNotification(EventPattern eventPattern) {

    String templateName = eventPattern.getEventPatternTemplateName();
    EventPatternTemplateResponse eventPatternTemplate =
        eventPatternsTemplateRepository.getEventPatternByName(
            eventPattern.getCustomerName(), templateName);

    if (eventPatternTemplate == null || eventPatternTemplate.getEmailTemplateId() == null) {
      log.info(
          "No event pattern template or email template ID found for template: {}",
          eventPattern.getEventPatternTemplateName());
      return;
    }

    Optional<EmailTemplateRecord> emailTemplateOptional =
        emailTemplateRepository.getEmailTemplateById(
            eventPattern.getCustomerName(), eventPatternTemplate.getEmailTemplateId());

    emailTemplateOptional.ifPresent(
        emailTemplateDto ->
            sendEmailNotification(eventPattern, eventPatternTemplate, emailTemplateDto));
  }

  /**
   * Constructs the email template DTO and sends the notification via the EmailService.
   *
   * @param eventPatternRecord The record containing specific event pattern data.
   * @param eventPatternTemplate The template that create the event pattern.
   * @param emailTemplate The record containing the email subject, body, and recipients.
   */
  private void sendEmailNotification(
      EventPattern eventPatternRecord,
      EventPatternTemplateResponse eventPatternTemplate,
      EmailTemplateRecord emailTemplate) {
    log.debug(
        "Email template found for event pattern template={}, preparing placeholders...",
        eventPatternTemplate.getTitle());

    Placeholders placeholders = buildPlaceholders(eventPatternRecord, eventPatternTemplate);

    EmailTemplateDto emailTemplateDto = buildEmailTemplate(emailTemplate);
    try {
      emailService.sendEmail(placeholders, emailTemplateDto);
      log.info(
          "Sending email based on email template={} for event template={}",
          emailTemplate.getTemplateName(),
          eventPatternRecord.getEventPatternTemplateName());
    } catch (Exception e) {
      log.error("Failed to send email based on email template={}", emailTemplate, e);
    }
  }

  /**
   * Builds the placeholder map used to dynamically populate the email template body and subject.
   *
   * @param eventPatternRecord The record containing specific event pattern data.
   * @param eventPatternTemplate The template that create the event pattern.
   * @return A Placeholders object populated with required values.
   */
  private Placeholders buildPlaceholders(
      EventPattern eventPatternRecord, EventPatternTemplateResponse eventPatternTemplate) {

    Placeholders placeholders = new Placeholders();
    placeholders.setEventPatternTitle(eventPatternRecord.getEventPatternTemplateName());
    placeholders.setGroupCriteria(eventPatternTemplate.getGroupBy());
    placeholders.setAggregationKey(eventPatternRecord.getGroupName());
    placeholders.setEventCount(eventPatternTemplate.getThreshold());
    placeholders.setDateTime(
        EmailDateFormatter.format(
            defaultIfNull(eventPatternRecord.getCreateTime(), Instant.now()), UTC));
    return placeholders;
  }

  /**
   * Transforms the EmailTemplateRecord database entity into a transmittable EmailTemplateDto.
   *
   * @param emailTemplateRecord The database record containing email details.
   * @return The DTO ready for the email service.
   */
  private EmailTemplateDto buildEmailTemplate(EmailTemplateRecord emailTemplateRecord) {

    return EmailTemplateDto.builder()
        .id(emailTemplateRecord.getId())
        .clientName(emailTemplateRecord.getCustomerName())
        .templateName(emailTemplateRecord.getTemplateName())
        .subject(emailTemplateRecord.getSubject())
        .body(emailTemplateRecord.getBody())
        .recipients(
            nonNull(emailTemplateRecord.getRecipients())
                ? Arrays.stream(emailTemplateRecord.getRecipients().split(",")).toList()
                : List.of())
        .cc(
            nonNull(emailTemplateRecord.getCc())
                ? Arrays.stream(emailTemplateRecord.getCc().split(",")).toList()
                : List.of())
        .type(emailTemplateRecord.getType())
        .build();
  }
}
