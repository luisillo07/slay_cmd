package com.slay.combate.repository;

import com.slay.combate.model.Recompensa;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RecompensaRepository extends MongoRepository<Recompensa, String> {
    Recompensa findByBatallaId(String batallaId);
}
