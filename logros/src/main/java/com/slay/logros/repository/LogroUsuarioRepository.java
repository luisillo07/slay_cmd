package com.slay.logros.repository;

import com.slay.logros.model.LogroUsuario;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LogroUsuarioRepository extends MongoRepository<LogroUsuario, String> {

    List<LogroUsuario> findByUsuarioId(Long usuarioId);

    LogroUsuario findByUsuarioIdAndLogroId(Long usuarioId, String logroId);
}
