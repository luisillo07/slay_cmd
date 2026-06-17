package com.slay.combate.repository;

import com.slay.combate.model.Mazo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MazoRepository extends MongoRepository<Mazo, String> {
    Optional<Mazo> findByUsuarioId(Long usuarioId);
}
