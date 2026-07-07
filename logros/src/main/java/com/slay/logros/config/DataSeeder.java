package com.slay.logros.config;

import com.slay.logros.model.LogroDefinicion;
import com.slay.logros.model.LogroUsuario;
import com.slay.logros.repository.LogroDefinicionRepository;
import com.slay.logros.repository.LogroUsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final LogroDefinicionRepository defRepo;
    private final LogroUsuarioRepository userRepo;

    public DataSeeder(LogroDefinicionRepository defRepo, LogroUsuarioRepository userRepo) {
        this.defRepo = defRepo;
        this.userRepo = userRepo;
    }

    @Override
    public void run(String... args) {
        userRepo.deleteAll();
        if (defRepo.count() > 0) {
            System.out.println("Logros ya definidos, no se reinsertan.");
            return;
        }

        defRepo.save(crearLogro("Primera sangre", "Gana tu primera batalla", "BATALLAS", 1));
        defRepo.save(crearLogro("Cazador experto", "Gana 10 batallas", "BATALLAS", 10));
        defRepo.save(crearLogro("Aventurero", "Completa una mazmorra", "MAZMORRAS", 1));
        defRepo.save(crearLogro("Veterano", "Completa 3 mazmorras", "MAZMORRAS", 3));
        defRepo.save(crearLogro("Aprendiz", "Alcanza nivel 5", "NIVEL", 5));
        defRepo.save(crearLogro("Maestro", "Alcanza nivel 10", "NIVEL", 10));
        defRepo.save(crearLogro("Coleccionista", "Consigue 10 cartas", "CARTAS", 10));
        defRepo.save(crearLogro("Leyenda", "Consigue una carta legendaria", "CARTAS_LEGENDARIA", 1));
        defRepo.save(crearLogro("Invencible", "Gana 3 mazmorras seguidas", "RACHA", 3));
        System.out.println("9 logros definidos.");
    }

    private LogroDefinicion crearLogro(String nombre, String descripcion, String tipo, int umbral) {
        LogroDefinicion l = new LogroDefinicion();
        l.setNombre(nombre);
        l.setDescripcion(descripcion);
        l.setTipo(tipo);
        l.setUmbral(umbral);
        return l;
    }
}
