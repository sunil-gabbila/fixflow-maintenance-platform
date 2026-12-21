package com.fixflow.identity;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
public class IdentityServiceApplication {

	public static void main(String[] args) {
		log.info("Starting Identity Service");
		SpringApplication.run(IdentityServiceApplication.class, args);
		log.info("Identity Service started successfully");
	}

}
