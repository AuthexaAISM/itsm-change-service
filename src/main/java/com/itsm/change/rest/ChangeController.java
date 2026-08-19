package com.itsm.change.rest;

import com.itsm.change.domain.ChangeRecord;
import com.itsm.change.service.ChangeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/changes")
@RequiredArgsConstructor
public class ChangeController {

    private final ChangeService changeService;

    @PostMapping
    public ResponseEntity<ChangeRecord> createChange(
            @PathVariable String tenantId,
            @RequestBody ChangeRecord changeRecord) {
        return ResponseEntity.ok(changeService.createChange(tenantId, changeRecord));
    }

    @GetMapping
    public ResponseEntity<List<ChangeRecord>> getAllChanges(@PathVariable String tenantId) {
        return ResponseEntity.ok(changeService.getAllChanges(tenantId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChangeRecord> getChange(
            @PathVariable String tenantId,
            @PathVariable String id) {
        return changeService.getChange(id, tenantId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<ChangeRecord> submitChange(
            @PathVariable String tenantId,
            @PathVariable String id) {
        return ResponseEntity.ok(changeService.submitChange(id, tenantId));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ChangeRecord> approveChange(
            @PathVariable String tenantId,
            @PathVariable String id) {
        return ResponseEntity.ok(changeService.approveChange(id, tenantId));
    }
    
    @PostMapping("/{id}/reject")
    public ResponseEntity<ChangeRecord> rejectChange(
            @PathVariable String tenantId,
            @PathVariable String id) {
        return ResponseEntity.ok(changeService.rejectChange(id, tenantId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChangeRecord> updateChange(
            @PathVariable String tenantId,
            @PathVariable String id,
            @RequestBody ChangeRecord update) {
        return ResponseEntity.ok(changeService.updateChange(id, tenantId, update));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChange(
            @PathVariable String tenantId,
            @PathVariable String id) {
        changeService.deleteChange(id, tenantId);
        return ResponseEntity.noContent().build();
    }
}
