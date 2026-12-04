package com.seguros.polizaservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class PolizaServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(PolizaServiceApplication.class, args);
	}

}
