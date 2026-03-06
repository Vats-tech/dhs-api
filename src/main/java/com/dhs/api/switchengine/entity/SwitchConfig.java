package com.dhs.api.switchengine.entity;

import com.dhs.api.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "switch_config")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SwitchConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "inactivity_days", nullable = false)
    @Builder.Default
    private Integer inactivityDays = 30;

    @Column(name = "warning_days_before", nullable = false)
    @Builder.Default
    private Integer warningDaysBefore = 5;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SwitchStatus status = SwitchStatus.DISARMED;

    @Column(name = "next_deadline", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private LocalDateTime nextDeadline;

    @Column(name = "warning_sent_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private LocalDateTime warningSentAt;

    @Column(name = "triggered_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private LocalDateTime triggeredAt;
}
