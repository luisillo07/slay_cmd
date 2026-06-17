package com.slay.catalogo.repository;

import com.slay.catalogo.model.Enemigo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnemigoRepository extends MongoRepository<Enemigo, String> {

    List<Enemigo> findByTipo(String tipo);

    List<Enemigo> findByNombreContainingIgnoreCase(String nombre);

    List<Enemigo> findByIaTipo(String iaTipo);
}
