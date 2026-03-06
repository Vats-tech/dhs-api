package com.dhs.api.config;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.TimeZone;

/**
 * Ensures the entire application uses UTC timezone.
 * This component sets the JVM default timezone to UTC on application startup.
 * 
 * All timestamps stored in PostgreSQL use TIMESTAMP WITH TIME ZONE,
 * and the application interprets them as UTC via this configuration.
 */
@Component
public class TimeZoneConfig {

    /**
     * Set the default JVM timezone to UTC as early as possible.
     * This ensures:
     * 1. LocalDateTime.now() returns UTC time
     * 2. Date serialization uses UTC
     * 3. All temporal calculations are in UTC
     */
    @PostConstruct
    public void setTimeZone() {
        TimeZone utctz = TimeZone.getTimeZone("UTC");
        TimeZone.setDefault(utctz);
        System.setProperty("user.timezone", "UTC");
        
        // Log to verify
        System.out.println("✓ JVM Timezone set to: " + TimeZone.getDefault().getID());
    }
}
