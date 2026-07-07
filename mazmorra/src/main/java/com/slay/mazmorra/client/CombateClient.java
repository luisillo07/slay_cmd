package com.slay.mazmorra.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "combate", url = "http://combate-service:8083/combate")
public interface CombateClient {

    @PostMapping("/iniciar")
    ResponseEntity<Map<String, Object>> iniciarBatalla(@RequestBody Map<String, Object> body);
}
