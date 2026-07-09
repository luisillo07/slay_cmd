package com.slay.historial.controller;

import com.slay.historial.service.HistorialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/historial")
public class HistorialController {

    @Autowired
    private HistorialService historialService;

    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(@RequestBody Map<String, Object> body) {
        Object uid = body.get("usuarioId");
        if (uid == null) {
            return ResponseEntity.badRequest().body("usuarioId es obligatorio");
        }
        Long usuarioId = Long.valueOf(uid.toString());

        String resultado = (String) body.get("resultado");
        if (resultado == null || resultado.isEmpty()
            || (!"GANADA".equals(resultado) && !"PERDIDA".equals(resultado))) {
            return ResponseEntity.badRequest().body("resultado debe ser GANADA o PERDIDA");
        }

        int salasCompletadas = body.get("salasCompletadas") != null
                ? ((Number) body.get("salasCompletadas")).intValue() : 0;
        int nivelFinal = body.get("nivelFinal") != null
                ? ((Number) body.get("nivelFinal")).intValue() : 1;
        int cartasEnMazo = body.get("cartasEnMazo") != null
                ? ((Number) body.get("cartasEnMazo")).intValue() : 0;

        if (salasCompletadas < 0) {
            return ResponseEntity.badRequest().body("salasCompletadas no puede ser negativo");
        }
        if (nivelFinal < 1) {
            return ResponseEntity.badRequest().body("nivelFinal debe ser mayor a 0");
        }
        if (cartasEnMazo < 0) {
            return ResponseEntity.badRequest().body("cartasEnMazo no puede ser negativo");
        }

        return ResponseEntity.ok(historialService.registrarPartida(
                usuarioId, resultado, salasCompletadas, nivelFinal, cartasEnMazo));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<?> obtenerPartidas(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(historialService.obtenerPartidas(usuarioId));
    }

    @GetMapping("/usuario/{usuarioId}/stats")
    public ResponseEntity<?> obtenerStats(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(historialService.obtenerStats(usuarioId));
    }
}
