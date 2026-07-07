package com.slay.historial.repository;

import com.slay.historial.model.Partida;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PartidaRepository extends MongoRepository<Partida, String> {

    List<Partida> findByUsuarioIdOrderByCreatedAtDesc(Long usuarioId);

    List<Partida> findByUsuarioIdAndResultado(Long usuarioId, String resultado);

    long countByUsuarioIdAndResultado(Long usuarioId, String resultado);

    long countByUsuarioId(Long usuarioId);
}
