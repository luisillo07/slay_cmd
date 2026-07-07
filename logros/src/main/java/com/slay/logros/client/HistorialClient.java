package com.slay.logros.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "historial", url = "http://historial-service:8086/historial")
public interface HistorialClient {

    @GetMapping("/usuario/{usuarioId}/stats")
    ResponseEntity<Map<String, Object>> obtenerStats(@PathVariable("usuarioId") Long usuarioId);
}
