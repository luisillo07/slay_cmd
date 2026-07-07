package com.slay.mazmorra.repository;

import com.slay.mazmorra.model.Mazmorra;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MazmorraRepository extends MongoRepository<Mazmorra, String> {

    Optional<Mazmorra> findFirstByUsuarioIdAndEstadoOrderByCreatedAtDesc(Long usuarioId, String estado);
}
