package com.slay.mazmorra.config;

import com.slay.mazmorra.repository.MazmorraRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataCleaner implements CommandLineRunner {

    private final MazmorraRepository mazmorraRepo;

    public DataCleaner(MazmorraRepository mazmorraRepo) {
        this.mazmorraRepo = mazmorraRepo;
    }

    @Override
    public void run(String... args) {
        mazmorraRepo.deleteAll();
        System.out.println("Datos de mazmorra limpiados para empezar fresco.");
    }
}
