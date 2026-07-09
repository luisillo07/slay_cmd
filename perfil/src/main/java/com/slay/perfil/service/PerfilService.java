package com.slay.perfil.service;

import com.slay.perfil.client.UsuarioClient;
import feign.FeignException;

import com.slay.perfil.model.Perfil;
import com.slay.perfil.repository.PerfilRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class PerfilService {

    @Autowired
    private PerfilRepository repo;

    @Autowired
    private UsuarioClient cliente;

    public ResponseEntity<?> crear(Perfil p) {
        if (p.getUsuarioId() == null || p.getUsuarioId() <= 0) {
            return ResponseEntity.badRequest().body("El usuarioId es obligatorio y debe ser positivo");
        }

        try {
            cliente.obtenerId(p.getUsuarioId());
        } catch (FeignException.NotFound e) {
            return ResponseEntity.status(404).body("El usuario con ID " + p.getUsuarioId() + " no existe en el sistema.");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("No se pudo conectar con el servicio de Autenticación.");
        }

        if (p.getNivel() <= 0) p.setNivel(1);
        if (p.getOro() < 0) p.setOro(0);
        if (p.getExperiencia() < 0) p.setExperiencia(0);
        Perfil nuevoPerfil = repo.save(p);
        return ResponseEntity.ok(nuevoPerfil);
    }

    public ResponseEntity<?> obtenerId(Long usuarioId) {
        Perfil perfil = repo.findByUsuarioId(usuarioId);
        if (perfil != null) {
            return ResponseEntity.ok(perfil);
        }
        return ResponseEntity.status(404).body("Perfil no existe");
    }

    public ResponseEntity<?> subirExperiencia(Long usuarioId, int expGanada) {
        if (expGanada < 0) {
            return ResponseEntity.badRequest().body("La experiencia no puede ser negativa");
        }
        Perfil p = repo.findByUsuarioId(usuarioId);
        if (p == null) {
            p = new Perfil();
            p.setUsuarioId(usuarioId);
            p.setNivel(1);
            p.setExperiencia(0);
            p.setOro(0);
        }
        p.setExperiencia(p.getExperiencia() + expGanada);
        if (p.getExperiencia() < 0) p.setExperiencia(0);
        int nuevoNivel = p.getExperiencia() / 100;
        if (nuevoNivel < 1) nuevoNivel = 1;
        p.setNivel(nuevoNivel);
        Perfil actualizado = repo.save(p);
        return ResponseEntity.ok(actualizado);
    }

    public ResponseEntity<?> sumarOro(Long usuarioId, int oroGanado) {
        if (oroGanado < 0) {
            return ResponseEntity.badRequest().body("El oro no puede ser negativo");
        }
        Perfil p = repo.findByUsuarioId(usuarioId);
        if (p == null) {
            p = new Perfil();
            p.setUsuarioId(usuarioId);
            p.setNivel(1);
            p.setExperiencia(0);
            p.setOro(0);
        }
        p.setOro(p.getOro() + oroGanado);
        Perfil actualizado = repo.save(p);
        return ResponseEntity.ok(actualizado);
    }

    public ResponseEntity<?> gastarOro(Long usuarioId, int costo) {
        if (costo <= 0) {
            return ResponseEntity.badRequest().body("El costo debe ser mayor a 0");
        }
        Perfil p = repo.findByUsuarioId(usuarioId);
        if (p == null) {
            return ResponseEntity.status(404).body("Perfil no encontrado");
        }
        if (p.getOro() < costo) {
            return ResponseEntity.badRequest().body("Oro insuficiente. Tienes " + p.getOro() + ", necesitas " + costo);
        }
        p.setOro(p.getOro() - costo);
        Perfil actualizado = repo.save(p);
        return ResponseEntity.ok(actualizado);
    }

    public int calcularHpMaximo(Long usuarioId) {
        Perfil p = repo.findByUsuarioId(usuarioId);
        if (p == null) return 100;
        int hp = 80 + (p.getNivel() * 20);
        if (hp < 1) hp = 100;
        return hp;
    }

    public ResponseEntity<?> actualizar(Long id, Perfil p) {
        if (p.getNivel() <= 0) {
            return ResponseEntity.badRequest().body("El nivel debe ser mayor a 0");
        }
        if (p.getExperiencia() < 0) {
            return ResponseEntity.badRequest().body("La experiencia no puede ser negativa");
        }
        Perfil perfilExiste = repo.findById(id).orElse(null);

        if (perfilExiste != null) {
            perfilExiste.setNivel(p.getNivel());
            perfilExiste.setExperiencia(p.getExperiencia());
            if (p.getOro() >= 0) perfilExiste.setOro(p.getOro());

            Perfil actualizado = repo.save(perfilExiste);
            return ResponseEntity.ok(actualizado);
        }
        return ResponseEntity.status(404).body("Perfil no existe");
    }
}
