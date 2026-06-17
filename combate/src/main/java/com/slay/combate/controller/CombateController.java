package com.slay.combate.controller;

import com.slay.combate.service.CombateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/combate")
public class CombateController {

    @Autowired
    private CombateService combateService;

    @PostMapping("/iniciar")
    public ResponseEntity<?> iniciar(@RequestBody Map<String, Object> body) {
        Long usuarioId = Long.valueOf(body.get("usuarioId").toString());
        String enemigoId = (String) body.get("enemigoId");
        return ResponseEntity.ok(combateService.iniciarBatalla(usuarioId, enemigoId));
    }

    @PostMapping("/turno")
    public ResponseEntity<?> turno(@RequestBody Map<String, String> body) {
        String batallaId = body.get("batallaId");
        String cartaId = body.get("cartaId");
        return ResponseEntity.ok(combateService.jugarTurno(batallaId, cartaId));
    }

    @GetMapping("/batalla/{id}")
    public ResponseEntity<?> obtenerBatalla(@PathVariable String id) {
        return ResponseEntity.ok(combateService.obtenerBatalla(id));
    }

    @PostMapping("/rendirse")
    public ResponseEntity<?> rendirse(@RequestBody Map<String, String> body) {
        String batallaId = body.get("batallaId");
        return ResponseEntity.ok(combateService.rendirse(batallaId));
    }
}
