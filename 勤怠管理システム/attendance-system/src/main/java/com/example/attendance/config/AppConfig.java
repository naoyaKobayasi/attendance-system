package com.example.attendance.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {
    @Bean
    public Clock clock(@Value("${app.timezone:Asia/Tokyo}") String zone) {
        return Clock.system(ZoneId.of(zone));
    }
}
