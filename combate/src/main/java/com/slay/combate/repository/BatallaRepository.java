package com.slay.combate.repository;

import com.slay.combate.model.Batalla;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BatallaRepository extends MongoRepository<Batalla, String> {
}
