package com.slay.logros.controller;

import com.slay.logros.service.LogrosService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/logros")
public class LogrosController {

    @Autowired
    private LogrosService logrosService;

    @GetMapping
    public ResponseEntity<?> listarLogros() {
        return ResponseEntity.ok(logrosService.listarLogros());
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<?> obtenerLogrosUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(logrosService.obtenerLogrosUsuario(usuarioId));
    }

    @PostMapping("/verificar")
    public ResponseEntity<?> verificar(@RequestBody Map<String, Object> body) {
        Object uid = body.get("usuarioId");
        if (uid == null) {
            return ResponseEntity.badRequest().body("usuarioId es obligatorio");
        }
        Long usuarioId = Long.valueOf(uid.toString());

        int nivel = body.get("nivel") != null ? ((Number) body.get("nivel")).intValue() : 1;
        int cartasEnMazo = body.get("cartasEnMazo") != null
                ? ((Number) body.get("cartasEnMazo")).intValue() : 0;
        boolean tieneLegendaria = body.get("tieneLegendaria") != null
                && (boolean) body.get("tieneLegendaria");

        if (nivel < 1) nivel = 1;
        if (cartasEnMazo < 0) cartasEnMazo = 0;

        return ResponseEntity.ok(logrosService.verificarLogros(
                usuarioId, nivel, cartasEnMazo, tieneLegendaria));
    }
}
