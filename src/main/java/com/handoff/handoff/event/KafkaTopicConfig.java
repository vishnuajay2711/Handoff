package com.handoff.handoff.event;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String INCIDENT_EVENTS = "incident-events";

    @Bean
    public NewTopic incidentEventsTopic() {
        return TopicBuilder.name(INCIDENT_EVENTS)
                .partitions(1)
                .replicas(1)
                .build();
    }
}