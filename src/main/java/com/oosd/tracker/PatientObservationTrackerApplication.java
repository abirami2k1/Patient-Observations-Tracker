package com.oosd.tracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;

import com.oosd.tracker.config.TrackerSqliteLocation;

@SpringBootApplication
public class PatientObservationTrackerApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(PatientObservationTrackerApplication.class);
        application.addListeners((ApplicationListener<ApplicationEnvironmentPreparedEvent>) event ->
                TrackerSqliteLocation.applyResolvedSqliteUrl(event.getEnvironment()));
        application.run(args);
    }
}
