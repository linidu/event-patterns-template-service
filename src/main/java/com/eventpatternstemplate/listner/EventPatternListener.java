package com.eventpatternstemplate.listner;

import com.EventPattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventPatternListener {
  private final EventPatternNotificationProcessor eventNotificationProcessor;

  @KafkaListener(
      topics = "rule_event_patterns",
      groupId = "rule-event-patterns-01",
      concurrency = "${kafka.listener.consumers}",
      properties = {"enable.auto.commit:false", "auto.offset.reset:latest"})
  public void listen(EventPattern eventPattern, Acknowledgment ack) {
    if (eventPattern == null || eventPattern.getEventPatternTemplateName() == null) {
      log.warn(
          "Received null or incomplete EventPattern record, skipping processing and committing offset.");
      ack.acknowledge();
      return;
    }

    try {
      eventNotificationProcessor.processAndSendNotification(eventPattern);

      ack.acknowledge();
    } catch (Exception e) {
      log.error(
          "Failed to process event pattern and send notification for Itemplate: {}. Holding offset.",
          eventPattern.getEventPatternTemplateName(),
          e);
    }
  }
}
