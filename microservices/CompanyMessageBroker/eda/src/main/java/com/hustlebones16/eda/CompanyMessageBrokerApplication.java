package com.hustlebones16.eda;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CompanyMessageBrokerApplication {

	public static void main(String[] args) {
		SpringApplication.run(CompanyMessageBrokerApplication.class, args);
	}

}
