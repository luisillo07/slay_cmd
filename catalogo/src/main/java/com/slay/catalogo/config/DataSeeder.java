package com.slay.catalogo.config;

import com.slay.catalogo.model.Carta;
import com.slay.catalogo.model.Enemigo;
import com.slay.catalogo.repository.CartaRepository;
import com.slay.catalogo.repository.EnemigoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final CartaRepository cartaRepo;
    private final EnemigoRepository enemigoRepo;

    public DataSeeder(CartaRepository cartaRepo, EnemigoRepository enemigoRepo) {
        this.cartaRepo = cartaRepo;
        this.enemigoRepo = enemigoRepo;
    }

    @Override
    public void run(String... args) {
        // Limpiar datos viejos sin los campos nuevos
        cartaRepo.deleteAll();
        enemigoRepo.deleteAll();

        cartaRepo.save(crearCarta("Espada oxidada", 1, 8, "COMUN"));
        cartaRepo.save(crearCarta("Bola de fuego", 2, 15, "COMUN"));
        cartaRepo.save(crearCarta("Flecha certera", 1, 10, "COMUN"));
        cartaRepo.save(crearCarta("Daga veloz", 1, 6, "COMUN"));
        cartaRepo.save(crearCarta("Martillo de guerra", 3, 20, "RARA"));
        cartaRepo.save(crearCarta("Rayo de hielo", 2, 12, "RARA"));
        cartaRepo.save(crearCarta("Veneno letal", 2, 11, "COMUN"));
        cartaRepo.save(crearCarta("Estocada sombría", 3, 18, "RARA"));
        cartaRepo.save(crearCarta("Llamarada divina", 4, 25, "EPICA"));
        cartaRepo.save(crearCarta("Espada legendaria", 4, 28, "LEGENDARIA"));
        System.out.println("10 cartas insertadas en el catalogo.");

        enemigoRepo.save(crearEnemigo("Goblin", 40, 8, "AGRESIVO"));
        enemigoRepo.save(crearEnemigo("Esqueleto blindado", 60, 10, "DEFENSIVO"));
        enemigoRepo.save(crearEnemigo("Bandido veloz", 35, 12, "AGRESIVO"));
        enemigoRepo.save(crearEnemigo("Dragon anciano", 150, 25, "JEFE"));
        enemigoRepo.save(crearEnemigo("Lobo salvaje", 50, 7, "BASICO"));
        System.out.println("5 enemigos insertados en el catalogo.");
    }

    private Carta crearCarta(String nombre, int coste, int danio, String rareza) {
        Carta c = new Carta();
        c.setNombre(nombre);
        c.setCoste(coste);
        c.setDanio(danio);
        c.setRareza(rareza);
        return c;
    }

    private Enemigo crearEnemigo(String nombre, int vida, int ataque, String iaTipo) {
        Enemigo e = new Enemigo();
        e.setNombre(nombre);
        e.setVida(vida);
        e.setAtaque(ataque);
        e.setIaTipo(iaTipo);
        return e;
    }
}
