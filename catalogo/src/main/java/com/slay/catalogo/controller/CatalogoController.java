package com.slay.catalogo.controller;

import com.slay.catalogo.model.Carta;
import com.slay.catalogo.model.Enemigo;
import com.slay.catalogo.service.CatalogoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/catalogo")
public class CatalogoController {

    @Autowired
    private CatalogoService service;

    //enemigos

    @GetMapping("/enemigos")
    public ResponseEntity<?> listarEnemigos() {
        return service.listarEnemigos();
    }

    @GetMapping("/enemigos/{id}")
    public ResponseEntity<?> obtenerEnemigo(@PathVariable String id) {
        return service.obtenerEnemigo(id);
    }

    @PostMapping("/enemigos")
    public ResponseEntity<?> crearEnemigo(@Valid @RequestBody Enemigo e) {
        return service.crearEnemigo(e);
    }

    @PutMapping("/enemigos/{id}")
    public ResponseEntity<?> actualizarEnemigo(@PathVariable String id, @Valid @RequestBody Enemigo e) {
        return service.actualizarEnemigo(id, e);
    }

    @DeleteMapping("/enemigos/{id}")
    public ResponseEntity<?> eliminarEnemigo(@PathVariable String id) {
        return service.eliminarEnemigo(id);
    }

    @GetMapping("/enemigos/tipo/{tipo}")
    public ResponseEntity<?> buscarEnemigosPorTipo(@PathVariable String tipo) {
        return service.buscarEnemigosPorTipo(tipo);
    }

    @GetMapping("/enemigos/ia/{iaTipo}")
    public ResponseEntity<?> buscarEnemigosPorIaTipo(@PathVariable String iaTipo) {
        return service.buscarEnemigosPorIaTipo(iaTipo);
    }

    //cartas

    @GetMapping("/cartas")
    public ResponseEntity<?> listarCartas() {
        return service.listarCartas();
    }

    @GetMapping("/cartas/{id}")
    public ResponseEntity<?> obtenerCarta(@PathVariable String id) {
        return service.obtenerCarta(id);
    }

    @PostMapping("/cartas")
    public ResponseEntity<?> crearCarta(@Valid @RequestBody Carta c) {
        return service.crearCarta(c);
    }

    @PutMapping("/cartas/{id}")
    public ResponseEntity<?> actualizarCarta(@PathVariable String id, @Valid @RequestBody Carta c) {
        return service.actualizarCarta(id, c);
    }

    @DeleteMapping("/cartas/{id}")
    public ResponseEntity<?> eliminarCarta(@PathVariable String id) {
        return service.eliminarCarta(id);
    }

    @GetMapping("/cartas/tipo/{tipo}")
    public ResponseEntity<?> buscarCartasPorTipo(@PathVariable String tipo) {
        return service.buscarCartasPorTipo(tipo);
    }

    @GetMapping("/cartas/rareza/{rareza}")
    public ResponseEntity<?> buscarCartasPorRareza(@PathVariable String rareza) {
        return service.buscarCartasPorRareza(rareza);
    }
}
