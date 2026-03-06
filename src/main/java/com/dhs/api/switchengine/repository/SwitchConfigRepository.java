package com.dhs.api.switchengine.repository;

import com.dhs.api.switchengine.entity.SwitchConfig;
import com.dhs.api.switchengine.entity.SwitchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SwitchConfigRepository extends JpaRepository<SwitchConfig, UUID> {

    Optional<SwitchConfig> findByUserId(UUID userId);

    /**
     * Find switches where the deadline has passed and status is ARMED.
     * These need a warning or trigger.
     */
    @Query("SELECT s FROM SwitchConfig s WHERE s.status = :status AND s.nextDeadline <= :now")
    List<SwitchConfig> findExpiredSwitches(
            @Param("status") SwitchStatus status,
            @Param("now") LocalDateTime now
    );

    /**
     * Find switches where the warning period has started.
     * nextDeadline - warningDaysBefore <= now AND status = ARMED
     */
    @Query("SELECT s FROM SwitchConfig s WHERE s.status = 'ARMED' " +
           "AND s.nextDeadline <= :warningThreshold")
    List<SwitchConfig> findSwitchesNeedingWarning(
            @Param("warningThreshold") LocalDateTime warningThreshold
    );

    /**
     * Find switches with PENDING_TRIGGER that have passed the 24h delay.
     */
    @Query("SELECT s FROM SwitchConfig s WHERE s.status = 'PENDING_TRIGGER' " +
           "AND s.triggeredAt <= :cutoff")
    List<SwitchConfig> findPendingTriggersReadyToFire(
            @Param("cutoff") LocalDateTime cutoff
    );
}
