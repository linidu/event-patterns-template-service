package com.eventpatternstemplate.listner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.EventPattern;
import com.eventpatternstemplate.email.EmailService;
import com.eventpatternstemplate.email.model.EmailTemplateDto;
import com.eventpatternstemplate.email.model.EmailTemplateRecord;
import com.eventpatternstemplate.email.model.Placeholders;
import com.eventpatternstemplate.listner.EventPatternNotificationProcessor;
import com.eventpatternstemplate.model.EventPatternTemplateResponse;
import com.eventpatternstemplate.repository.EmailTemplateRepository;
import com.eventpatternstemplate.repository.EventPatternsTemplateRepository;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EventPatternNotificationProcessorTest {

  @Mock private EventPatternsTemplateRepository eventPatternsTemplateRepository;

  @Mock private EmailTemplateRepository emailTemplateRepository;

  @Mock private EmailService emailService;

  @InjectMocks private EventPatternNotificationProcessor processor;

  private EventPattern eventPattern;
  private EventPatternTemplateResponse eventPatternTemplate;
  private EmailTemplateRecord emailRecord;

  @BeforeEach
  void setUp() {
    eventPattern = new EventPattern();
    eventPattern.setEventPatternTemplateName("EventPattern_Test");
    eventPattern.setCustomerName("Trimble");
    eventPattern.setCreateTime(Instant.now());
    eventPattern.setGroup("Milepost");
    eventPattern.setGroupName("MP-50");

    eventPatternTemplate = new EventPatternTemplateResponse();
    eventPatternTemplate.setEmailTemplateId(1L);
    eventPatternTemplate.setTitle("EventPattern Test");
    eventPatternTemplate.setThreshold(5);
    eventPatternTemplate.setRationale("Safety Violation");

    emailRecord = new EmailTemplateRecord();
    emailRecord.setId(1);
    emailRecord.setCustomerName("Trimble");
    emailRecord.setTemplateName("Alert Email");
    emailRecord.setSubject("Alert: {{eventPatternTitle}}");
    emailRecord.setBody("Details...");
    emailRecord.setRecipients("test@test.com,user@test.com");
    emailRecord.setCc("manager@test.com");
    emailRecord.setType("Safety");
  }

  @Test
  void processAndSendNotification() {
    eventPatternTemplate.setGroupBy("Vehicle");
    when(eventPatternsTemplateRepository.getEventPatternByName(anyString(), anyString()))
        .thenReturn(eventPatternTemplate);
    when(emailTemplateRepository.getEmailTemplateById(anyString(), any(Long.class)))
        .thenReturn(Optional.of(emailRecord));

    processor.processAndSendNotification(eventPattern);

    ArgumentCaptor<Placeholders> placeholderCaptor = ArgumentCaptor.forClass(Placeholders.class);
    ArgumentCaptor<EmailTemplateDto> dtoCaptor = ArgumentCaptor.forClass(EmailTemplateDto.class);

    verify(emailService, times(1)).sendEmail(placeholderCaptor.capture(), dtoCaptor.capture());

    Placeholders capturedPlaceholders = placeholderCaptor.getValue();
    assertThat(capturedPlaceholders.getEventPatternTitle())
        .isEqualTo(eventPattern.getEventPatternTemplateName());
    assertThat(capturedPlaceholders.getAggregationKey()).isEqualTo(eventPattern.getGroupName());

    // Verify logic inside buildEmailTemplate (Split logic)
    EmailTemplateDto capturedDto = dtoCaptor.getValue();
    assertThat(capturedDto.getRecipients()).hasSize(2).contains("test@test.com", "user@test.com");
    assertThat(capturedDto.getCc()).hasSize(1).contains("manager@test.com");
  }

  @Test
  void shouldNotProcess_WhenEventTemplateNotFound() {
    when(eventPatternsTemplateRepository.getEventPatternByName(anyString(), anyString()))
        .thenReturn(null);

    processor.processAndSendNotification(eventPattern);

    verify(emailTemplateRepository, never()).getEmailTemplateById(anyString(), any());
    verify(emailService, never()).sendEmail(any(), any());
  }

  @Test
  void shouldNotProcess_WhenEmailTemplateIdIsNull() {

    eventPatternTemplate.setEmailTemplateId(null);
    when(eventPatternsTemplateRepository.getEventPatternByName(anyString(), anyString()))
        .thenReturn(eventPatternTemplate);

    processor.processAndSendNotification(eventPattern);

    verify(emailTemplateRepository, never()).getEmailTemplateById(anyString(), any());
    verify(emailService, never()).sendEmail(any(), any());
  }

  @Test
  void shouldNotSendEmail_WhenEmailRecordNotFoundInDb() {

    when(eventPatternsTemplateRepository.getEventPatternByName(anyString(), anyString()))
        .thenReturn(eventPatternTemplate);
    when(emailTemplateRepository.getEmailTemplateById(anyString(), any(Long.class)))
        .thenReturn(Optional.empty());

    processor.processAndSendNotification(eventPattern);

    verify(emailService, never()).sendEmail(any(), any());
  }

  @Test
  void shouldHandleException_WhenEmailServiceFails() {

    eventPatternTemplate.setGroupBy("Vehicle");
    when(eventPatternsTemplateRepository.getEventPatternByName(anyString(), anyString()))
        .thenReturn(eventPatternTemplate);
    when(emailTemplateRepository.getEmailTemplateById(anyString(), any(Long.class)))
        .thenReturn(Optional.of(emailRecord));

    doThrow(new RuntimeException("Mail server down")).when(emailService).sendEmail(any(), any());

    processor.processAndSendNotification(eventPattern);

    verify(emailService, times(1)).sendEmail(any(), any());
  }

  @Test
  void shouldSetAggregationKeyCorrectly_ForMilepost() {

    eventPatternTemplate.setGroupBy("Milepost");
    when(eventPatternsTemplateRepository.getEventPatternByName(anyString(), anyString()))
        .thenReturn(eventPatternTemplate);
    when(emailTemplateRepository.getEmailTemplateById(anyString(), any(Long.class)))
        .thenReturn(Optional.of(emailRecord));

    processor.processAndSendNotification(eventPattern);

    ArgumentCaptor<Placeholders> captor = ArgumentCaptor.forClass(Placeholders.class);
    verify(emailService).sendEmail(captor.capture(), any());

    assertThat(captor.getValue().getAggregationKey()).isEqualTo("MP-50");
  }

  @Test
  void shouldSetAggregationKeyCorrectly_ForLocation() {

    eventPatternTemplate.setGroupBy("Location");
    when(eventPatternsTemplateRepository.getEventPatternByName(anyString(), anyString()))
        .thenReturn(eventPatternTemplate);
    when(emailTemplateRepository.getEmailTemplateById(anyString(), any(Long.class)))
        .thenReturn(Optional.of(emailRecord));

    eventPattern.setGroupName("Main Yard");
    processor.processAndSendNotification(eventPattern);

    ArgumentCaptor<Placeholders> captor = ArgumentCaptor.forClass(Placeholders.class);
    verify(emailService).sendEmail(captor.capture(), any());

    assertThat(captor.getValue().getAggregationKey()).isEqualTo("Main Yard");
  }
}
