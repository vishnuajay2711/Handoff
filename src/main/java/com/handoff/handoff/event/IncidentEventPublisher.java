package com.handoff.handoff.event;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class IncidentEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public IncidentEventPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onIncidentEvent(IncidentEvent event) {
        kafkaTemplate.send(KafkaTopicConfig.INCIDENT_EVENTS,
                String.valueOf(event.incidentId()), event.toJson());
    }
}