package com.slay.combate.config;

import com.slay.combate.repository.BatallaRepository;
import com.slay.combate.repository.MazoRepository;
import com.slay.combate.repository.RecompensaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataCleaner implements CommandLineRunner {

    private final MazoRepository mazoRepo;
    private final BatallaRepository batallaRepo;
    private final RecompensaRepository recompensaRepo;

    public DataCleaner(MazoRepository mazoRepo, BatallaRepository batallaRepo,
                       RecompensaRepository recompensaRepo) {
        this.mazoRepo = mazoRepo;
        this.batallaRepo = batallaRepo;
        this.recompensaRepo = recompensaRepo;
    }

    @Override
    public void run(String... args) {
        mazoRepo.deleteAll();
        batallaRepo.deleteAll();
        recompensaRepo.deleteAll();
        System.out.println("Datos de combate limpiados para empezar fresco.");
    }
}
