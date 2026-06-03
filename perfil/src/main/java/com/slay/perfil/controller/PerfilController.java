package com.slay.perfil.controller;

import com.slay.perfil.model.Perfil;
import com.slay.perfil.service.PerfilService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
}
