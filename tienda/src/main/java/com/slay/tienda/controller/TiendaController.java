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
        Long usuarioId = Long.valueOf(body.get("usuarioId").toString());
        String cartaId = (String) body.get("cartaId");
        return ResponseEntity.ok(tiendaService.comprarCarta(usuarioId, cartaId));
    }
}
