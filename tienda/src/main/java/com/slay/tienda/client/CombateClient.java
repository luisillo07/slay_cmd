package com.slay.tienda.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "combate", url = "http://combate-service:8083/combate")
public interface CombateClient {

    @PostMapping("/mazo/{usuarioId}/agregar")
    ResponseEntity<Map<String, Object>> agregarCarta(@PathVariable("usuarioId") Long usuarioId,
                                                      @RequestBody Map<String, String> body);
}
