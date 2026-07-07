package com.slay.combate.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "perfil", url = "http://perfil-service:8081/perfil")
public interface PerfilClient {

    @GetMapping("/{usuarioId}")
    ResponseEntity<Map<String, Object>> obtenerPerfil(@PathVariable("usuarioId") Long usuarioId);

    @PostMapping("/{usuarioId}/experiencia")
    ResponseEntity<Map<String, Object>> sumarExperiencia(@PathVariable("usuarioId") Long usuarioId,
                                                          @RequestBody Map<String, Integer> body);

    @PostMapping("/{usuarioId}/oro")
    ResponseEntity<Map<String, Object>> sumarOro(@PathVariable("usuarioId") Long usuarioId,
                                                  @RequestBody Map<String, Integer> body);
}
