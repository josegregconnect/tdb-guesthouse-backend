package com.example.guesthouse;

import java.time.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class GuesthouseApplication {
    @Bean
    Clock clock(@Value("${app.zone:Asia/Kolkata}") String zone) {
        return Clock.system(ZoneId.of(zone));
    }

    public static void main(String[] args) {
        SpringApplication.run(GuesthouseApplication.class, args);
    }
}
