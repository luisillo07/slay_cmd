package com.slay.combate.controller;

import com.slay.combate.service.CombateService;
import com.slay.combate.service.MazoService;
import com.slay.combate.service.RecompensaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/combate")
public class CombateController {

    @Autowired
    private CombateService combateService;

    @Autowired
    private RecompensaService recompensaService;

    @Autowired
    private MazoService mazoService;

    @PostMapping("/iniciar")
    public ResponseEntity<?> iniciar(@RequestBody Map<String, Object> body) {
        Object uid = body.get("usuarioId");
        if (uid == null) {
            return ResponseEntity.badRequest().body("usuarioId es obligatorio");
        }
        Long usuarioId = Long.valueOf(uid.toString());
        String enemigoId = (String) body.get("enemigoId");
        if (enemigoId == null || enemigoId.isEmpty()) {
            return ResponseEntity.badRequest().body("enemigoId es obligatorio");
        }
        return ResponseEntity.ok(combateService.iniciarBatalla(usuarioId, enemigoId));
    }

    @PostMapping("/turno")
    public ResponseEntity<?> turno(@RequestBody Map<String, String> body) {
        String batallaId = body.get("batallaId");
        String cartaId = body.get("cartaId");
        if (batallaId == null || batallaId.isEmpty() || cartaId == null || cartaId.isEmpty()) {
            return ResponseEntity.badRequest().body("batallaId y cartaId son obligatorios");
        }
        return ResponseEntity.ok(combateService.jugarTurno(batallaId, cartaId));
    }

    @GetMapping("/batalla/{id}")
    public ResponseEntity<?> obtenerBatalla(@PathVariable String id) {
        return ResponseEntity.ok(combateService.obtenerBatalla(id));
    }

    @PostMapping("/rendirse")
    public ResponseEntity<?> rendirse(@RequestBody Map<String, String> body) {
        String batallaId = body.get("batallaId");
        if (batallaId == null || batallaId.isEmpty()) {
            return ResponseEntity.badRequest().body("batallaId es obligatorio");
        }
        return ResponseEntity.ok(combateService.rendirse(batallaId));
    }

    @GetMapping("/recompensas/{batallaId}")
    public ResponseEntity<?> verRecompensas(@PathVariable String batallaId) {
        return ResponseEntity.ok(recompensaService.generarRecompensas(batallaId));
    }

    @PostMapping("/elegir-recompensa")
    public ResponseEntity<?> elegirRecompensa(@RequestBody Map<String, String> body) {
        String batallaId = body.get("batallaId");
        String cartaId = body.get("cartaId");
        if (batallaId == null || batallaId.isEmpty() || cartaId == null || cartaId.isEmpty()) {
            return ResponseEntity.badRequest().body("batallaId y cartaId son obligatorios");
        }
        return ResponseEntity.ok(recompensaService.elegirRecompensa(batallaId, cartaId));
    }

    @GetMapping("/mazo/{usuarioId}")
    public ResponseEntity<?> verMazo(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(mazoService.obtenerMazo(usuarioId));
    }

    @PostMapping("/mazo/{usuarioId}/agregar")
    public ResponseEntity<?> agregarCarta(@PathVariable Long usuarioId,
                                           @RequestBody Map<String, String> body) {
        String cartaId = body.get("cartaId");
        if (cartaId == null || cartaId.isEmpty()) {
            return ResponseEntity.badRequest().body("cartaId es obligatorio");
        }
        mazoService.agregarCarta(usuarioId, cartaId);
        return ResponseEntity.ok(Map.of("mensaje", "Carta agregada al mazo"));
    }
}
