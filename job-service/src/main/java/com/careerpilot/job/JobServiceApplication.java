package com.careerpilot.job;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * WHAT: Entry point of the job-service microservice.
 * WHY: Every Spring Boot service needs one main class; @SpringBootApplication
 *      enables auto-configuration and component scanning for this package.
 * HOW: Run this class (or `mvn -pl job-service spring-boot:run`) and the
 *      embedded Tomcat starts on the port from application.yml.
 */
@SpringBootApplication
public class JobServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(JobServiceApplication.class, args);
    }
}
