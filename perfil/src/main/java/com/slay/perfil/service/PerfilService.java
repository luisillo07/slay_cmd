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

    public ResponseEntity<?> crearPerfil(Perfil perfil) {
        if (perfil.getUsuarioId() == null) {
            return ResponseEntity.badRequest().body("Error: El usuarioId es obligatorio");
        }

        try {
            cliente.obtenerId(perfil.getUsuarioId());
        } catch (FeignException.NotFound e) {
            return ResponseEntity.status(404).body("Error: El usuario con ID " + perfil.getUsuarioId() + " no existe en el sistema.");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: No se pudo conectar con el servicio de Autenticación.");
        }

        if (perfil.getNivel() <= 0) perfil.setNivel(1);
        Perfil nuevoPerfil = repo.save(perfil);
        return ResponseEntity.ok(nuevoPerfil);
    }

    public ResponseEntity<?> crear(Perfil p) {
        if (p.getUsuarioId() == null) {
            return ResponseEntity.badRequest().body("Error: El usuarioId es obligatorio");
        }
        if (p.getNivel() <= 0) p.setNivel(1);
        
        Perfil nuevoPerfil = repo.save(p);
        return ResponseEntity.ok(nuevoPerfil);
    }

    public ResponseEntity<?> obtenerId(Long usuarioId) {
        Perfil perfil = repo.findByUsuarioId(usuarioId);
        if (perfil != null) {
            return ResponseEntity.ok(perfil);
        }
        return ResponseEntity.status(404).body("Perfil no encontrado para este usuario");
    }

    public ResponseEntity<?> actualizar(Long id, Perfil p) {
        if (p.getNivel() <= 0) {
            return ResponseEntity.badRequest().body("El nivel debe ser mayor a 0");
        }
        Perfil perfilExiste = repo.findById(id).orElse(null);

        if (perfilExiste != null) {
            perfilExiste.setNivel(p.getNivel());
            perfilExiste.setExperiencia(p.getExperiencia());

            Perfil actualizado = repo.save(perfilExiste);
            return ResponseEntity.ok(actualizado);
        }
        return ResponseEntity.status(404).body("Perfil no existe");
    }
}