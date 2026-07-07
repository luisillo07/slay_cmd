package com.slay.logros.service;

import com.slay.logros.client.HistorialClient;
import com.slay.logros.model.LogroDefinicion;
import com.slay.logros.model.LogroUsuario;
import com.slay.logros.repository.LogroDefinicionRepository;
import com.slay.logros.repository.LogroUsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class LogrosService {

    @Autowired
    private LogroDefinicionRepository defRepo;

    @Autowired
    private LogroUsuarioRepository userRepo;

    @Autowired
    private HistorialClient historialClient;

    public List<LogroDefinicion> listarLogros() {
        return defRepo.findAll();
    }

    public List<Map<String, Object>> obtenerLogrosUsuario(Long usuarioId) {
        List<Map<String, Object>> resultado = new ArrayList<>();
        List<LogroDefinicion> todos = defRepo.findAll();

        for (LogroDefinicion def : todos) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("nombre", def.getNombre());
            entry.put("descripcion", def.getDescripcion());
            entry.put("tipo", def.getTipo());
            entry.put("umbral", def.getUmbral());

            LogroUsuario lu = userRepo.findByUsuarioIdAndLogroId(usuarioId, def.getId());
            entry.put("desbloqueado", lu != null && lu.isDesbloqueado());
            entry.put("fecha", lu != null ? lu.getFecha() : null);
            resultado.add(entry);
        }
        return resultado;
    }

    public Map<String, Object> verificarLogros(Long usuarioId, int nivel, int cartasEnMazo,
                                               boolean tieneLegendaria) {
        Map<String, Object> respuesta = new HashMap<>();
        List<String> nuevosLogros = new ArrayList<>();
        List<String> todosDesbloqueados = new ArrayList<>();

        // Obtener stats de historial
        long batallasGanadas = 0;
        long mazmorrasGanadas = 0;
        long mazmorrasPerdidas = 0;
        long mejorRacha = 0;

        try {
            var resp = historialClient.obtenerStats(usuarioId);
            if (resp.getBody() != null) {
                Map<String, Object> stats = resp.getBody();
                if (stats.get("ganadas") != null) batallasGanadas = ((Number) stats.get("ganadas")).longValue();
                if (stats.get("perdidas") != null) mazmorrasPerdidas = ((Number) stats.get("perdidas")).longValue();
                if (stats.get("mejorRacha") != null) mejorRacha = ((Number) stats.get("mejorRacha")).longValue();
            }
        } catch (Exception ignored) {}

        mazmorrasGanadas = batallasGanadas;

        List<LogroDefinicion> todos = defRepo.findAll();
        for (LogroDefinicion def : todos) {
            boolean cumple = false;

            switch (def.getTipo()) {
                case "BATALLAS":
                    batallasGanadas = mazmorrasGanadas + (mazmorrasPerdidas > 0 ? 0 : 0);
                    cumple = mazmorrasGanadas >= def.getUmbral();
                    break;
                case "MAZMORRAS":
                    cumple = mazmorrasGanadas >= def.getUmbral();
                    break;
                case "NIVEL":
                    cumple = nivel >= def.getUmbral();
                    break;
                case "CARTAS":
                    cumple = cartasEnMazo >= def.getUmbral();
                    break;
                case "CARTAS_LEGENDARIA":
                    cumple = tieneLegendaria;
                    break;
                case "RACHA":
                    cumple = mejorRacha >= def.getUmbral();
                    break;
            }

            if (cumple) {
                LogroUsuario existente = userRepo.findByUsuarioIdAndLogroId(usuarioId, def.getId());
                if (existente == null) {
                    LogroUsuario nuevo = new LogroUsuario();
                    nuevo.setUsuarioId(usuarioId);
                    nuevo.setLogroId(def.getId());
                    nuevo.setNombre(def.getNombre());
                    nuevo.setDesbloqueado(true);
                    nuevo.setFecha(LocalDateTime.now());
                    userRepo.save(nuevo);
                    nuevosLogros.add(def.getNombre());
                } else if (!existente.isDesbloqueado()) {
                    existente.setDesbloqueado(true);
                    existente.setFecha(LocalDateTime.now());
                    userRepo.save(existente);
                    nuevosLogros.add(def.getNombre());
                }
                todosDesbloqueados.add(def.getNombre());
            }
        }

        respuesta.put("nuevosLogros", nuevosLogros);
        respuesta.put("todosDesbloqueados", todosDesbloqueados);
        return respuesta;
    }
}
