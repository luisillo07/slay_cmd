package com.slay.mazmorra;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class MazmorraApplication {

    public static void main(String[] args) {
        SpringApplication.run(MazmorraApplication.class, args);
    }

}
