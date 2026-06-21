package com.slay.combate.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

@FeignClient(name = "catalogo", url = "http://catalogo-service:8082/catalogo")
public interface CatalogoClient {

    @GetMapping("/enemigos/{id}")
    ResponseEntity<Map<String, Object>> obtenerEnemigo(@PathVariable("id") String id);

    @GetMapping("/cartas/{id}")
    ResponseEntity<Map<String, Object>> obtenerCarta(@PathVariable("id") String id);

    @GetMapping("/cartas")
    ResponseEntity<List<Map<String, Object>>> listarCartas();
}
