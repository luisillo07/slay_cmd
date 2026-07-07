package com.slay.logros.repository;

import com.slay.logros.model.LogroDefinicion;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LogroDefinicionRepository extends MongoRepository<LogroDefinicion, String> {
}
