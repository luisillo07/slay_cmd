package com.slay.login.controller;

import com.slay.login.model.Usuario;
import com.slay.login.repository.UsuarioRepository;
import com.slay.login.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/login")
public class UsuarioController {

    @Autowired
    private UsuarioService service;

    @Autowired
    private UsuarioRepository repo;

    @GetMapping
    public ResponseEntity<?> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        return service.obtenerId(id);
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Usuario u) {
        return service.crear(u);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Usuario u) {
        return service.actualizar(id, u);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        return service.eliminar(id);
    }

    //validar si existe el usuario
    @PostMapping("/entrar")
    public ResponseEntity<?> login(@RequestBody Usuario u) {
        // 1. Buscamos al usuario por su nombre
        Usuario usuarioDb = repo.findByNombre(u.getNombre()).orElse(null);
        
        // 2. Si existe y la contraseña coincide, devolvemos el usuario (con su ID)
        if (usuarioDb != null && usuarioDb.getContrasena().equals(u.getContrasena())) {
            return ResponseEntity.ok(usuarioDb);
        }
        
        // Si no coinciden, devolvemos un 401 Unauthorized
        return ResponseEntity.status(401).body("Credenciales incorrectas");
    }
}