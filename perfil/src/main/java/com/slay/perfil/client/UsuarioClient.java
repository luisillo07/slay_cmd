package com.slay.perfil.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@FeignClient(name = "login", url = "http://login-service:8080/login")
public interface UsuarioClient {

    @GetMapping("/{id}")
    ResponseEntity<?> obtenerId(@PathVariable("id") Long id);
}
