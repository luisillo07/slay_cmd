package com.slay.catalogo.repository;

import com.slay.catalogo.model.Carta;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CartaRepository extends MongoRepository<Carta, String> {

    List<Carta> findByTipo(String tipo);

    List<Carta> findByNombreContainingIgnoreCase(String nombre);

    List<Carta> findByRareza(String rareza);
}
