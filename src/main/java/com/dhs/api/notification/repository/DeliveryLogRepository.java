package com.dhs.api.notification.repository;

import com.dhs.api.notification.entity.DeliveryLog;
import com.dhs.api.notification.entity.DeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DeliveryLogRepository extends JpaRepository<DeliveryLog, UUID> {

    List<DeliveryLog> findAllByMessageId(UUID messageId);

    List<DeliveryLog> findAllByStatus(DeliveryStatus status);
}
