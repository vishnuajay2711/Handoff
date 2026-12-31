package com.handoff.handoff.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);

    @KafkaListener(topics = KafkaTopicConfig.INCIDENT_EVENTS)
    public void onMessage(String message) {
        log.info("NOTIFICATION: {}", message);
    }
}