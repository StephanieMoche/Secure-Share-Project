package com.example.SecureShareSystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SecureShareSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(SecureShareSystemApplication.class, args);
	}
}
