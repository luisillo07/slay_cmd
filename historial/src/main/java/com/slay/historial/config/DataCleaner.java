package com.slay.historial.config;

import com.slay.historial.repository.PartidaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataCleaner implements CommandLineRunner {

    private final PartidaRepository partidaRepo;

    public DataCleaner(PartidaRepository partidaRepo) {
        this.partidaRepo = partidaRepo;
    }

    @Override
    public void run(String... args) {
        partidaRepo.deleteAll();
        System.out.println("Datos de historial limpiados para empezar fresco.");
    }
}
