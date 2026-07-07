package com.slay.tienda.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

@FeignClient(name = "catalogo", url = "http://catalogo-service:8082/catalogo")
public interface CatalogoClient {

    @GetMapping("/cartas")
    ResponseEntity<List<Map<String, Object>>> listarCartas();
}
