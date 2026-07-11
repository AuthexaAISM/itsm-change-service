package com.itsm.change.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChangeRepository extends JpaRepository<ChangeRecord, String> {

    List<ChangeRecord> findByTenantId(String tenantId);

    Optional<ChangeRecord> findByIdAndTenantId(String id, String tenantId);
}
