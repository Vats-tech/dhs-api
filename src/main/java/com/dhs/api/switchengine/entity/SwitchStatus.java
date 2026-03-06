package com.dhs.api.switchengine.entity;

public enum SwitchStatus {
    ARMED,              // Switch is active, timer running
    DISARMED,           // Switch is off, no timer
    WARNING_SENT,       // Warning email sent to user, deadline approaching
    PENDING_TRIGGER,    // Manual trigger initiated, 24h delay active
    TRIGGERED           // Messages have been delivered
}
