package com.slay.catalogo.service;

import com.slay.catalogo.model.Carta;
import com.slay.catalogo.model.Enemigo;
import com.slay.catalogo.repository.CartaRepository;
import com.slay.catalogo.repository.EnemigoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogoService {

    @Autowired
    private EnemigoRepository enemigoRepo;

    @Autowired
    private CartaRepository cartaRepo;

    //enemigos

    public ResponseEntity<?> listarEnemigos() {
        List<Enemigo> lista = enemigoRepo.findAll();
        return ResponseEntity.ok(lista);
    }

    public ResponseEntity<?> obtenerEnemigo(String id) {
        return enemigoRepo.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(404).body("Enemigo no encontrado"));
    }

    public ResponseEntity<?> crearEnemigo(Enemigo e) {
        Enemigo nuevo = enemigoRepo.save(e);
        return ResponseEntity.ok(nuevo);
    }

    public ResponseEntity<?> actualizarEnemigo(String id, Enemigo e) {
        return enemigoRepo.findById(id).<ResponseEntity<?>>map(existente -> {
            existente.setNombre(e.getNombre());
            existente.setVida(e.getVida());
            existente.setAtaque(e.getAtaque());
            existente.setTipo(e.getTipo());
            existente.setDescripcion(e.getDescripcion());
            existente.setIaTipo(e.getIaTipo());
            Enemigo actualizado = enemigoRepo.save(existente);
            return ResponseEntity.ok(actualizado);
        }).orElse(ResponseEntity.status(404).body("Enemigo no encontrado"));
    }

    public ResponseEntity<?> eliminarEnemigo(String id) {
        if (enemigoRepo.existsById(id)) {
            enemigoRepo.deleteById(id);
            return ResponseEntity.ok("Enemigo eliminado");
        }
        return ResponseEntity.status(404).body("Enemigo no encontrado");
    }

    public ResponseEntity<?> buscarEnemigosPorTipo(String tipo) {
        return ResponseEntity.ok(enemigoRepo.findByTipo(tipo));
    }

    //cartas

    public ResponseEntity<?> listarCartas() {
        List<Carta> lista = cartaRepo.findAll();
        return ResponseEntity.ok(lista);
    }

    public ResponseEntity<?> obtenerCarta(String id) {
        return cartaRepo.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(404).body("Carta no encontrada"));
    }

    public ResponseEntity<?> crearCarta(Carta c) {
        Carta nueva = cartaRepo.save(c);
        return ResponseEntity.ok(nueva);
    }

    public ResponseEntity<?> actualizarCarta(String id, Carta c) {
        return cartaRepo.findById(id).<ResponseEntity<?>>map(existente -> {
            existente.setNombre(c.getNombre());
            existente.setCoste(c.getCoste());
            existente.setEfecto(c.getEfecto());
            existente.setTipo(c.getTipo());
            existente.setDescripcion(c.getDescripcion());
            existente.setDanio(c.getDanio());
            existente.setRareza(c.getRareza());
            Carta actualizada = cartaRepo.save(existente);
            return ResponseEntity.ok(actualizada);
        }).orElse(ResponseEntity.status(404).body("Carta no encontrada"));
    }

    public ResponseEntity<?> eliminarCarta(String id) {
        if (cartaRepo.existsById(id)) {
            cartaRepo.deleteById(id);
            return ResponseEntity.ok("Carta eliminada");
        }
        return ResponseEntity.status(404).body("Carta no encontrada");
    }

    public ResponseEntity<?> buscarCartasPorTipo(String tipo) {
        return ResponseEntity.ok(cartaRepo.findByTipo(tipo));
    }

    public ResponseEntity<?> buscarCartasPorRareza(String rareza) {
        return ResponseEntity.ok(cartaRepo.findByRareza(rareza));
    }

    public ResponseEntity<?> buscarEnemigosPorIaTipo(String iaTipo) {
        return ResponseEntity.ok(enemigoRepo.findByIaTipo(iaTipo));
    }
}
