package com.seguros.siniestroservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class SiniestroServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(SiniestroServiceApplication.class, args);
	}

}
