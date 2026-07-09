package com.slay.tienda.controller;

import com.slay.tienda.service.TiendaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/tienda")
public class TiendaController {

    @Autowired
    private TiendaService tiendaService;

    @GetMapping("/cartas")
    public ResponseEntity<?> listarCartas() {
        return ResponseEntity.ok(tiendaService.listarCartasTienda());
    }

    @PostMapping("/comprar")
    public ResponseEntity<?> comprar(@RequestBody Map<String, Object> body) {
        Object uid = body.get("usuarioId");
        if (uid == null) {
            return ResponseEntity.badRequest().body("usuarioId es obligatorio");
        }
        Long usuarioId = Long.valueOf(uid.toString());

        String cartaId = (String) body.get("cartaId");
        if (cartaId == null || cartaId.isEmpty()) {
            return ResponseEntity.badRequest().body("cartaId es obligatorio");
        }

        return ResponseEntity.ok(tiendaService.comprarCarta(usuarioId, cartaId));
    }
}
