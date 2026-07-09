package com.slay.mazmorra.controller;

import com.slay.mazmorra.service.MazmorraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/mazmorra")
public class MazmorraController {

    @Autowired
    private MazmorraService mazmorraService;

    @PostMapping("/iniciar")
    public ResponseEntity<?> iniciar(@RequestBody Map<String, Object> body) {
        Object uid = body.get("usuarioId");
        if (uid == null) {
            return ResponseEntity.badRequest().body("usuarioId es obligatorio");
        }
        Long usuarioId = Long.valueOf(uid.toString());
        return ResponseEntity.ok(mazmorraService.iniciarMazmorra(usuarioId));
    }

    @PostMapping("/{id}/sala/{numeroSala}/entrar")
    public ResponseEntity<?> entrarSala(@PathVariable String id,
                                        @PathVariable int numeroSala) {
        return ResponseEntity.ok(mazmorraService.entrarSala(id, numeroSala));
    }

    @PostMapping("/{id}/sala/{numeroSala}/completar")
    public ResponseEntity<?> completarSala(@PathVariable String id,
                                           @PathVariable int numeroSala) {
        return ResponseEntity.ok(mazmorraService.completarSala(id, numeroSala));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable String id) {
        return ResponseEntity.ok(mazmorraService.obtenerMazmorra(id));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<?> obtenerActiva(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(mazmorraService.obtenerMazmorraActiva(usuarioId));
    }

    @PostMapping("/{id}/abandonar")
    public ResponseEntity<?> abandonar(@PathVariable String id) {
        return ResponseEntity.ok(mazmorraService.abandonarMazmorra(id));
    }
}
