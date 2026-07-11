package com.itsm.change.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChangeEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    private static final String AUDIT_TOPIC = "audit-events";

    public void publishAuditEvent(String entityId, String tenantId, String action, String performedBy, Object details) {
        try {
            Map<String, Object> event = Map.of(
                    "eventId",     UUID.randomUUID().toString(),
                    "entityId",    entityId,
                    "entityType",  "CHANGE_RECORD",
                    "tenantId",    tenantId,
                    "action",      action,
                    "performedBy", performedBy,
                    "timestamp",   Instant.now().toString(),
                    "details",     details != null ? details : Map.of()
            );
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(AUDIT_TOPIC, tenantId + ":" + entityId, json);
            log.debug("[Audit] Published audit event: action={} entityId={}", action, entityId);
        } catch (Exception e) {
            log.error("[Audit] Failed to publish audit event for action={}: {}", action, e.getMessage());
        }
    }
}
