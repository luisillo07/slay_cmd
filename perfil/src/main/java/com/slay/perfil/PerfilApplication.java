package com.slay.perfil;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients; //feign

@SpringBootApplication
@EnableFeignClients //feign
public class PerfilApplication {

	public static void main(String[] args) {
		SpringApplication.run(PerfilApplication.class, args);
	}

}
