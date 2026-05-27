package com.slay.login.service;

import com.slay.login.model.Usuario;
import com.slay.login.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository repo;

    public ResponseEntity<?> listar() {
        List<Usuario> lista = repo.findAll();
        return ResponseEntity.ok(lista);
    }

    public ResponseEntity<?> obtenerPorId(Long id) {
        Optional<Usuario> usuario = repo.findById(id);
        if (usuario.isPresent()) {
            return ResponseEntity.ok(usuario.get());
        }
        return ResponseEntity.status(404).body("Usuario no encontrado");
    }

    public ResponseEntity<?> crear(Usuario usuario) {

        if (usuario.getNombre() == null || usuario.getNombre().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("El nombre no puede estar vacio");
        }
        if (usuario.getContrasena() == null || usuario.getContrasena().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("La contraseña no puede estar vacia");
        }
        if (usuario.getContrasena().length() < 3) {
            return ResponseEntity.badRequest().body("La contraseña debe tener al menos 3 letras");
        }

        Usuario nuevoUsuario = repo.save(usuario);
        return ResponseEntity.ok(nuevoUsuario);
    }

    public ResponseEntity<?> actualizar(Long id, Usuario usuario) {

        if (usuario.getNombre() == null || usuario.getNombre().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("El nombre no puede estar vacio");
        }
        if (usuario.getContrasena() == null || usuario.getContrasena().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("La contraseña no puede estar vacia");
        }
        if (usuario.getContrasena().length() < 3) {
            return ResponseEntity.badRequest().body("La contraseña debe tener al menos 3 letras");
        }

        Usuario existe = repo.findById(id).orElse(null);

        if (existe != null) {
            existe.setNombre(usuario.getNombre());
            existe.setContrasena(usuario.getContrasena());
            Usuario actualizado = repo.save(existe);
            return ResponseEntity.ok(actualizado);
        }
            
        return ResponseEntity.status(404).body("Usuario no existe");
    } 

    public ResponseEntity<?> eliminar(Long id) {
        if (repo.existsById(id)) {
            repo.deleteById(id);
            return ResponseEntity.ok("Usuario eliminado");
        }
        return ResponseEntity.status(404).body("Usuario no existe");
    }
}
