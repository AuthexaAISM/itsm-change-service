package com.itsm.change.service;

import com.itsm.change.domain.ChangeRecord;
import com.itsm.change.domain.ChangeRepository;
import com.itsm.change.domain.ChangeStatus;
import com.itsm.change.messaging.ChangeEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChangeService {

    private final ChangeRepository changeRepository;
    private final RiskScoringService riskScoringService;
    private final ChangeEventPublisher eventPublisher;

    @Transactional
    public ChangeRecord createChange(String tenantId, ChangeRecord changeRecord) {
        changeRecord.setTenantId(tenantId);
        changeRecord.setStatus(ChangeStatus.DRAFT);
        
        // Calculate initial AI risk score
        changeRecord.setRiskScore(riskScoringService.calculateRiskScore(changeRecord));
        
        log.info("[Change] Creating new change record for tenant={}", tenantId);
        ChangeRecord saved = changeRepository.save(changeRecord);
        
        eventPublisher.publishAuditEvent(saved.getId(), tenantId, "CHANGE_CREATED", "user", 
            Map.of("title", saved.getTitle(), "type", saved.getType()));
            
        return saved;
    }

    public List<ChangeRecord> getAllChanges(String tenantId) {
        return changeRepository.findByTenantId(tenantId);
    }

    public Optional<ChangeRecord> getChange(String id, String tenantId) {
        return changeRepository.findByIdAndTenantId(id, tenantId);
    }

    @Transactional
    public ChangeRecord submitChange(String id, String tenantId) {
        ChangeRecord record = getChange(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Change not found"));
        record.setStatus(ChangeStatus.SUBMITTED);
        log.info("[Change] Submitted change record id={} tenant={}", id, tenantId);
        ChangeRecord saved = changeRepository.save(record);
        eventPublisher.publishAuditEvent(id, tenantId, "CHANGE_SUBMITTED", "user", Map.of("status", "SUBMITTED"));
        return saved;
    }

    @Transactional
    public ChangeRecord approveChange(String id, String tenantId) {
        ChangeRecord record = getChange(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Change not found"));
        record.setStatus(ChangeStatus.APPROVED);
        log.info("[Change] Approved change record id={} tenant={}", id, tenantId);
        ChangeRecord saved = changeRepository.save(record);
        eventPublisher.publishAuditEvent(id, tenantId, "CHANGE_APPROVED", "cab_approver", Map.of("status", "APPROVED"));
        return saved;
    }
    
    @Transactional
    public ChangeRecord rejectChange(String id, String tenantId) {
        ChangeRecord record = getChange(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Change not found"));
        record.setStatus(ChangeStatus.CANCELLED);
        log.info("[Change] Rejected change record id={} tenant={}", id, tenantId);
        ChangeRecord saved = changeRepository.save(record);
        eventPublisher.publishAuditEvent(id, tenantId, "CHANGE_REJECTED", "cab_approver", Map.of("status", "CANCELLED"));
        return saved;
    }
}
