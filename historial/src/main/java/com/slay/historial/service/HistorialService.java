package com.slay.historial.service;

import com.slay.historial.model.Partida;
import com.slay.historial.repository.PartidaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class HistorialService {

    @Autowired
    private PartidaRepository partidaRepo;

    public Map<String, Object> registrarPartida(Long usuarioId, String resultado,
                                                 int salasCompletadas, int nivelFinal, int cartasEnMazo) {
        Partida p = new Partida();
        p.setUsuarioId(usuarioId);
        p.setResultado(resultado);
        p.setSalasCompletadas(salasCompletadas);
        p.setNivelFinal(nivelFinal);
        p.setCartasEnMazo(cartasEnMazo);
        p.setCreatedAt(LocalDateTime.now());
        partidaRepo.save(p);

        Map<String, Object> resp = new HashMap<>();
        resp.put("mensaje", "Partida registrada");
        resp.put("partidaId", p.getId());
        return resp;
    }

    public List<Partida> obtenerPartidas(Long usuarioId) {
        return partidaRepo.findByUsuarioIdOrderByCreatedAtDesc(usuarioId);
    }

    public Map<String, Object> obtenerStats(Long usuarioId) {
        long total = partidaRepo.countByUsuarioId(usuarioId);
        long ganadas = partidaRepo.countByUsuarioIdAndResultado(usuarioId, "GANADA");
        long perdidas = partidaRepo.countByUsuarioIdAndResultado(usuarioId, "PERDIDA");

        List<Partida> todas = partidaRepo.findByUsuarioIdOrderByCreatedAtDesc(usuarioId);
        int mejorRacha = 0;
        int rachaActual = 0;
        for (Partida p : todas) {
            if ("GANADA".equals(p.getResultado())) {
                rachaActual++;
                if (rachaActual > mejorRacha) mejorRacha = rachaActual;
            } else {
                rachaActual = 0;
            }
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalPartidas", total);
        stats.put("ganadas", ganadas);
        stats.put("perdidas", perdidas);
        stats.put("mejorRacha", mejorRacha);
        return stats;
    }
}
