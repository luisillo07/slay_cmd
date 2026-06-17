package com.slay.combate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class CombateApplication {

	public static void main(String[] args) {
		SpringApplication.run(CombateApplication.class, args);
	}

}
