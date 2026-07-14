package com.sii.trainingtracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TrainingTrackerApplication {
    public static void main(String[] args) {
        SpringApplication.run(TrainingTrackerApplication.class, args);
    }
}
