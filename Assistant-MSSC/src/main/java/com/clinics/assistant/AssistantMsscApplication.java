package com.clinics.assistant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;

@EnableEurekaClient
@SpringBootApplication
public class AssistantMsscApplication {

    public static void main(String[] args) {
        SpringApplication.run(AssistantMsscApplication.class, args);
    }

}
