package com.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class EcommerceModularMonolithApplication {

	public static void main(String[] args) {
		SpringApplication.run(EcommerceModularMonolithApplication.class, args);
	}

}
