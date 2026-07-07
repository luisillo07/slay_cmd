package com.slay.tienda.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "perfil", url = "http://perfil-service:8081/perfil")
public interface PerfilClient {

    @PostMapping("/{usuarioId}/oro/gastar")
    ResponseEntity<Map<String, Object>> gastarOro(@PathVariable("usuarioId") Long usuarioId,
                                                   @RequestBody Map<String, Integer> body);
}
