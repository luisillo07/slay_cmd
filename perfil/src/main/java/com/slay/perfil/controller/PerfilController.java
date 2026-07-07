package com.slay.perfil.controller;

import com.slay.perfil.model.Perfil;
import com.slay.perfil.service.PerfilService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/perfil")
public class PerfilController {

    @Autowired
    private PerfilService perfilService;

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Perfil p) {
        return perfilService.crear(p);
    }

    @GetMapping("/{usuarioId}")
    public ResponseEntity<?> obtenerId(@PathVariable Long usuarioId) {
        return perfilService.obtenerId(usuarioId);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Perfil p) {
        return perfilService.actualizar(id, p);
    }

    @PostMapping("/{usuarioId}/experiencia")
    public ResponseEntity<?> sumarExperiencia(@PathVariable Long usuarioId,
                                               @RequestBody Map<String, Integer> body) {
        int exp = body.getOrDefault("experiencia", 0);
        return perfilService.subirExperiencia(usuarioId, exp);
    }

    @PostMapping("/{usuarioId}/oro")
    public ResponseEntity<?> sumarOro(@PathVariable Long usuarioId,
                                       @RequestBody Map<String, Integer> body) {
        int oro = body.getOrDefault("oro", 0);
        return perfilService.sumarOro(usuarioId, oro);
    }

    @PostMapping("/{usuarioId}/oro/gastar")
    public ResponseEntity<?> gastarOro(@PathVariable Long usuarioId,
                                        @RequestBody Map<String, Integer> body) {
        int costo = body.getOrDefault("costo", 0);
        return perfilService.gastarOro(usuarioId, costo);
    }
}
