package com.dhs.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class DhsApplication {

    /**
     * Static initializer to set UTC timezone BEFORE anything else.
     * This ensures the JVM default timezone is UTC from the very start.
     */
    static {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        System.setProperty("user.timezone", "UTC");
    }

    public static void main(String[] args) {
        SpringApplication.run(DhsApplication.class, args);
    }
}
