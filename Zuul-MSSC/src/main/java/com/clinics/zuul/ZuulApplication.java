package com.clinics.zuul;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.netflix.zuul.EnableZuulProxy;

//https://dzone.com/articles/quick-guide-to-microservices-with-spring-boot-20-e
//@EnableSwagger2 //todo <--- show all endpoints
@EnableZuulProxy
@EnableEurekaClient
@SpringBootApplication
@Slf4j
public class ZuulApplication {
	public static void main(String[] args) {
        log.info("Starting API GATEWAY ");
		SpringApplication.run(ZuulApplication.class, args);
	}
}
