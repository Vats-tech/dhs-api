package com.dhs.api.common.repository;

import com.dhs.api.common.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, UUID> {

    List<ActivityLog> findTop20ByUserIdOrderByCreatedAtDesc(UUID userId);
}
