package com.slay.mazmorra.service;

import com.slay.mazmorra.client.CatalogoClient;
import com.slay.mazmorra.client.CombateClient;
import com.slay.mazmorra.model.Mazmorra;
import com.slay.mazmorra.model.Sala;
import com.slay.mazmorra.repository.MazmorraRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class MazmorraService {

    @Autowired
    private MazmorraRepository mazmorraRepo;

    @Autowired
    private CatalogoClient catalogoClient;

    @Autowired
    private CombateClient combateClient;

    private static final int TOTAL_SALAS = 5;
    private static final int SALAS_COMBATE = 4;

    public Map<String, Object> iniciarMazmorra(Long usuarioId) {
        Optional<Mazmorra> existente = mazmorraRepo
                .findFirstByUsuarioIdAndEstadoOrderByCreatedAtDesc(usuarioId, "EN_CURSO");

        if (existente.isPresent()) {
            return buildResponse(existente.get());
        }

        List<Map<String, Object>> todosEnemigos = new ArrayList<>();
        try {
            var resp = catalogoClient.listarEnemigos();
            if (resp.getBody() != null) {
                todosEnemigos = resp.getBody();
            }
        } catch (Exception e) {
            throw new RuntimeException("No se pudo conectar con el catálogo de enemigos");
        }

        if (todosEnemigos.isEmpty()) {
            throw new RuntimeException("No hay enemigos en el catálogo");
        }

        List<Map<String, Object>> enemigosCombate = new ArrayList<>();
        List<Map<String, Object>> enemigosJefe = new ArrayList<>();

        for (Map<String, Object> e : todosEnemigos) {
            String ia = (String) e.getOrDefault("iaTipo", "BASICO");
            if ("JEFE".equalsIgnoreCase(ia)) {
                enemigosJefe.add(e);
            } else {
                enemigosCombate.add(e);
            }
        }

        if (enemigosCombate.isEmpty()) {
            enemigosCombate = todosEnemigos;
        }
        if (enemigosJefe.isEmpty()) {
            enemigosJefe = todosEnemigos;
        }

        Collections.shuffle(enemigosCombate);
        Collections.shuffle(enemigosJefe);

        Mazmorra m = new Mazmorra();
        m.setUsuarioId(usuarioId);
        m.setSalas(new ArrayList<>());
        m.setSalaActual(0);
        m.setEstado("EN_CURSO");
        m.setCreatedAt(LocalDateTime.now());

        for (int i = 0; i < TOTAL_SALAS; i++) {
            Sala sala = new Sala();
            sala.setNumeroSala(i + 1);
            sala.setEstadoSala("PENDIENTE");

            Map<String, Object> enemigoElegido;
            if (i < SALAS_COMBATE) {
                enemigoElegido = enemigosCombate.get(i % enemigosCombate.size());
                sala.setTipo("COMBATE");
            } else {
                enemigoElegido = enemigosJefe.get(0);
                sala.setTipo("JEFE");
            }

            sala.setEnemigoId((String) enemigoElegido.get("id"));
            sala.setNombreEnemigo((String) enemigoElegido.getOrDefault("nombre", "Enemigo"));
            m.getSalas().add(sala);
        }

        mazmorraRepo.save(m);
        return buildResponse(m);
    }

    public Map<String, Object> entrarSala(String mazmorraId, int numeroSala) {
        Mazmorra m = mazmorraRepo.findById(mazmorraId)
                .orElseThrow(() -> new RuntimeException("Mazmorra no encontrada"));

        if (!"EN_CURSO".equals(m.getEstado())) {
            throw new RuntimeException("La mazmorra ya ha terminado");
        }

        if (numeroSala < 1 || numeroSala > TOTAL_SALAS) {
            throw new RuntimeException("Número de sala inválido (1-" + TOTAL_SALAS + ")");
        }

        Sala sala = m.getSalas().get(numeroSala - 1);

        if (numeroSala != m.getSalaActual() + 1) {
            throw new RuntimeException("Debes completar las salas en orden. Sala actual: " + (m.getSalaActual() + 1));
        }

        if (!"PENDIENTE".equals(sala.getEstadoSala())
                && !"EN_CURSO".equals(sala.getEstadoSala())) {
            throw new RuntimeException("Esta sala ya fue " + sala.getEstadoSala().toLowerCase());
        }

        if ("EN_CURSO".equals(sala.getEstadoSala())) {
            sala.setBatallaId(null);
            sala.setEstadoSala("PENDIENTE");
        }

        Map<String, Object> body = new HashMap<>();
        body.put("usuarioId", m.getUsuarioId());
        body.put("enemigoId", sala.getEnemigoId());

        ResponseEntity<Map<String, Object>> respCombate;
        try {
            respCombate = combateClient.iniciarBatalla(body);
        } catch (Exception e) {
            throw new RuntimeException("No se pudo iniciar la batalla: " + e.getMessage());
        }

        Map<String, Object> batallaData = respCombate.getBody();
        if (batallaData != null) {
            sala.setBatallaId((String) batallaData.get("batallaId"));
        }

        sala.setEstadoSala("EN_CURSO");
        mazmorraRepo.save(m);

        Map<String, Object> respuesta = buildResponse(m);
        respuesta.put("batalla", batallaData);
        return respuesta;
    }

    public Map<String, Object> completarSala(String mazmorraId, int numeroSala) {
        Mazmorra m = mazmorraRepo.findById(mazmorraId)
                .orElseThrow(() -> new RuntimeException("Mazmorra no encontrada"));

        if (!"EN_CURSO".equals(m.getEstado())) {
            throw new RuntimeException("La mazmorra ya ha terminado");
        }

        if (numeroSala < 1 || numeroSala > TOTAL_SALAS) {
            throw new RuntimeException("Número de sala inválido");
        }

        Sala sala = m.getSalas().get(numeroSala - 1);

        if (numeroSala != m.getSalaActual() + 1) {
            throw new RuntimeException("Debes completar las salas en orden. Sala actual: " + (m.getSalaActual() + 1));
        }

        if (!"EN_CURSO".equals(sala.getEstadoSala())) {
            throw new RuntimeException("Esta sala no está en curso. Estado: " + sala.getEstadoSala());
        }

        sala.setEstadoSala("COMPLETADA");
        m.setSalaActual(numeroSala);

        if (numeroSala == TOTAL_SALAS) {
            m.setEstado("COMPLETADA");
            m.setFinishedAt(LocalDateTime.now());
        }

        mazmorraRepo.save(m);

        Map<String, Object> respuesta = buildResponse(m);
        if ("COMPLETADA".equals(m.getEstado())) {
            respuesta.put("mensaje", "¡Has completado la mazmorra! Victoria total.");
        } else {
            respuesta.put("mensaje", "Sala " + numeroSala + " completada. Avanzas a la sala " + (numeroSala + 1) + ".");
        }
        return respuesta;
    }

    public Map<String, Object> obtenerMazmorra(String mazmorraId) {
        Mazmorra m = mazmorraRepo.findById(mazmorraId)
                .orElseThrow(() -> new RuntimeException("Mazmorra no encontrada"));
        return buildResponse(m);
    }

    public Map<String, Object> obtenerMazmorraActiva(Long usuarioId) {
        Optional<Mazmorra> opt = mazmorraRepo
                .findFirstByUsuarioIdAndEstadoOrderByCreatedAtDesc(usuarioId, "EN_CURSO");
        if (opt.isEmpty()) {
            throw new RuntimeException("No tienes ninguna mazmorra activa. Usa POST /mazmorra/iniciar para crear una.");
        }
        return buildResponse(opt.get());
    }

    public Map<String, Object> abandonarMazmorra(String mazmorraId) {
        Mazmorra m = mazmorraRepo.findById(mazmorraId)
                .orElseThrow(() -> new RuntimeException("Mazmorra no encontrada"));
        m.setEstado("ABANDONADA");
        m.setFinishedAt(LocalDateTime.now());
        mazmorraRepo.save(m);
        return buildResponse(m);
    }

    private Map<String, Object> buildResponse(Mazmorra m) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("mazmorraId", m.getId());
        resp.put("usuarioId", m.getUsuarioId());
        resp.put("estado", m.getEstado());
        resp.put("salaActual", m.getSalaActual());
        resp.put("totalSalas", TOTAL_SALAS);
        resp.put("createdAt", m.getCreatedAt() != null ? m.getCreatedAt().toString() : null);
        resp.put("finishedAt", m.getFinishedAt() != null ? m.getFinishedAt().toString() : null);

        List<Map<String, Object>> salasResp = new ArrayList<>();
        for (Sala s : m.getSalas()) {
            Map<String, Object> salaMap = new HashMap<>();
            salaMap.put("numeroSala", s.getNumeroSala());
            salaMap.put("enemigoId", s.getEnemigoId());
            salaMap.put("nombreEnemigo", s.getNombreEnemigo());
            salaMap.put("tipo", s.getTipo());
            salaMap.put("estadoSala", s.getEstadoSala());
            salaMap.put("batallaId", s.getBatallaId());
            salasResp.add(salaMap);
        }
        resp.put("salas", salasResp);

        return resp;
    }
}
