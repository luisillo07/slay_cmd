package com.slay.combate.service;

import com.slay.combate.client.CatalogoClient;
import com.slay.combate.client.PerfilClient;
import com.slay.combate.ia.AccionEnemigo;
import com.slay.combate.ia.EstrategiaIA;
import com.slay.combate.ia.IAFactory;
import com.slay.combate.model.Batalla;
import com.slay.combate.model.LogTurno;
import com.slay.combate.model.Mazo;
import com.slay.combate.repository.BatallaRepository;
import com.slay.combate.repository.MazoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class CombateService {

    @Autowired
    private BatallaRepository batallaRepo;

    @Autowired
    private MazoRepository mazoRepo;

    @Autowired
    private CatalogoClient catalogoClient;

    @Autowired
    private PerfilClient perfilClient;

    public Map<String, Object> iniciarBatalla(Long usuarioId, String enemigoId) {
        // 1. Calcular HP del jugador desde perfil
        int hpJugadorMax = 100;
        int nivel = 1;
        try {
            var resp = perfilClient.obtenerPerfil(usuarioId);
            if (resp.getBody() != null) {
                Map<String, Object> perfil = resp.getBody();
                if (perfil.get("nivel") != null) {
                    nivel = ((Number) perfil.get("nivel")).intValue();
                }
            }
        } catch (Exception e) {
            // si falla, usamos valores por defecto
        }
        hpJugadorMax = 80 + (nivel * 20);

        // 2. Obtener datos del enemigo desde catalogo
        int hpEnemigo = 50;
        int ataqueEnemigo = 10;
        String nombreEnemigo = "Enemigo desconocido";
        String iaTipo = "BASICO";
        try {
            var resp = catalogoClient.obtenerEnemigo(enemigoId);
            if (resp.getBody() != null) {
                Map<String, Object> enemigo = resp.getBody();
                if (enemigo.get("vida") != null) hpEnemigo = ((Number) enemigo.get("vida")).intValue();
                if (enemigo.get("ataque") != null) ataqueEnemigo = ((Number) enemigo.get("ataque")).intValue();
                if (enemigo.get("nombre") != null) nombreEnemigo = (String) enemigo.get("nombre");
                if (enemigo.get("iaTipo") != null) iaTipo = (String) enemigo.get("iaTipo");
            }
        } catch (Exception e) {
            // valores por defecto
        }

        // 3. Obtener mazo del jugador
        List<String> cartasIds = new ArrayList<>();
        Optional<Mazo> mazoOpt = mazoRepo.findByUsuarioId(usuarioId);
        if (mazoOpt.isPresent()) {
            cartasIds = new ArrayList<>(mazoOpt.get().getCartasIds());
        }

        // Si el jugador no tiene cartas, se le asignan 3 iniciales del catálogo
        if (cartasIds.isEmpty()) {
            try {
                var resp = catalogoClient.listarCartas();
                if (resp.getBody() != null && !resp.getBody().isEmpty()) {
                    List<Map<String, Object>> todas = resp.getBody();
                    Collections.shuffle(todas);
                    Mazo nuevoMazo = new Mazo();
                    nuevoMazo.setUsuarioId(usuarioId);
                    nuevoMazo.setCartasIds(new ArrayList<>());
                    int asignadas = 0;
                    for (Map<String, Object> c : todas) {
                        if (asignadas >= 3) break;
                        String cid = (String) c.get("id");
                        if (cid != null) {
                            nuevoMazo.getCartasIds().add(cid);
                            asignadas++;
                        }
                    }
                    mazoRepo.save(nuevoMazo);
                    cartasIds = new ArrayList<>(nuevoMazo.getCartasIds());
                }
            } catch (Exception ignored) {}
        }

        // 4. Crear batalla
        Batalla b = new Batalla();
        b.setUsuarioId(usuarioId);
        b.setEnemigoId(enemigoId);
        b.setNombreEnemigo(nombreEnemigo);
        b.setHpJugador(hpJugadorMax);
        b.setHpJugadorMax(hpJugadorMax);
        b.setHpEnemigo(hpEnemigo);
        b.setHpEnemigoMax(hpEnemigo);
        b.setAtaqueEnemigo(ataqueEnemigo);
        b.setIaTipoEnemigo(iaTipo);
        b.setTurnoActual(1);
        b.setEstado("EN_CURSO");
        b.setCartasRestantes(new ArrayList<>(cartasIds));
        b.setCartasUsadasIds(new ArrayList<>());
        b.setHistorial(new ArrayList<>());
        b.setCreatedAt(LocalDateTime.now());

        batallaRepo.save(b);

        return buildResponse(b);
    }

    public Map<String, Object> jugarTurno(String batallaId, String cartaId) {
        Batalla b = batallaRepo.findById(batallaId)
            .orElseThrow(() -> new RuntimeException("Batalla no encontrada"));

        if (!"EN_CURSO".equals(b.getEstado())) {
            throw new RuntimeException("La batalla ya terminó");
        }

        // Validar carta
        if (!b.getCartasRestantes().contains(cartaId)) {
            throw new RuntimeException("Esta carta ya fue usada en esta batalla");
        }

        // Obtener datos de la carta
        String nombreCarta = "Carta";
        int danioCarta = 5;
        try {
            var resp = catalogoClient.obtenerCarta(cartaId);
            if (resp.getBody() != null) {
                Map<String, Object> carta = resp.getBody();
                if (carta.get("nombre") != null) nombreCarta = (String) carta.get("nombre");
                if (carta.get("danio") != null) danioCarta = ((Number) carta.get("danio")).intValue();
            }
        } catch (Exception e) {
            // valor por defecto
        }

        // --- FASE JUGADOR ---
        b.getCartasRestantes().remove(cartaId);
        b.getCartasUsadasIds().add(cartaId);
        b.setHpEnemigo(b.getHpEnemigo() - danioCarta);

        LogTurno log = new LogTurno();
        log.setNumeroTurno(b.getTurnoActual());
        log.setAccionJugador("Jugó carta '" + nombreCarta + "' y causó " + danioCarta + " de daño");
        log.setDanioJugador(danioCarta);

        // Verificar si el enemigo murió
        if (b.getHpEnemigo() <= 0) {
            b.setHpEnemigo(0);
            b.setEstado("GANADA");
            b.setFinishedAt(LocalDateTime.now());
            log.setHpJugadorDespues(b.getHpJugador());
            log.setHpEnemigoDespues(0);
            log.setAccionEnemigo("¡Derrotado!");
            log.setDanioEnemigo(0);
            b.getHistorial().add(log);
            batallaRepo.save(b);

            // Otorgar experiencia y oro
            int expGanada = b.getHpEnemigoMax() * 2;
            int oroGanado = b.getHpEnemigoMax();
            try {
                Map<String, Integer> bodyExp = new HashMap<>();
                bodyExp.put("experiencia", expGanada);
                perfilClient.sumarExperiencia(b.getUsuarioId(), bodyExp);
            } catch (Exception ignored) {}
            try {
                Map<String, Integer> bodyOro = new HashMap<>();
                bodyOro.put("oro", oroGanado);
                perfilClient.sumarOro(b.getUsuarioId(), bodyOro);
            } catch (Exception ignored) {}

            Map<String, Object> resp = buildResponse(b);
            resp.put("mensaje", "¡Victoria! Has derrotado a " + b.getNombreEnemigo() + ".");
            resp.put("experienciaGanada", expGanada);
            resp.put("oroGanado", oroGanado);
            return resp;
        }

        // --- FASE ENEMIGO (IA) ---
        EstrategiaIA ia = IAFactory.crear(b.getIaTipoEnemigo(), b.getAtaqueEnemigo());
        AccionEnemigo accion = ia.decidirAccion(b);

        switch (accion.getTipo()) {
            case "ATACAR":
            case "ATACAR_DEVASTADOR":
                b.setHpJugador(b.getHpJugador() - accion.getValor());
                break;
            case "CURAR":
                int nuevaVida = b.getHpEnemigo() + accion.getValor();
                b.setHpEnemigo(Math.min(b.getHpEnemigoMax(), nuevaVida));
                break;
            case "CARGAR":
                break;
        }

        log.setAccionEnemigo(accion.getDescripcion());
        log.setDanioEnemigo(accion.getValor());
        log.setHpJugadorDespues(Math.max(0, b.getHpJugador()));
        log.setHpEnemigoDespues(b.getHpEnemigo());

        // Verificar si el jugador murió
        if (b.getHpJugador() <= 0) {
            b.setHpJugador(0);
            b.setEstado("PERDIDA");
            b.setFinishedAt(LocalDateTime.now());
        }

        b.getHistorial().add(log);
        b.setTurnoActual(b.getTurnoActual() + 1);

        // Reciclar mazo si no quedan cartas
        if (b.getCartasRestantes().isEmpty() && !b.getCartasUsadasIds().isEmpty()) {
            b.getCartasRestantes().addAll(b.getCartasUsadasIds());
            b.getCartasUsadasIds().clear();
        }

        batallaRepo.save(b);

        Map<String, Object> resp = buildResponse(b);
        if ("PERDIDA".equals(b.getEstado())) {
            resp.put("mensaje", "Has muerto... " + b.getNombreEnemigo() + " te ha derrotado.");
        } else {
            resp.put("mensaje", "Turno " + (b.getTurnoActual() - 1) + " completado.");
        }
        return resp;
    }

    public Map<String, Object> obtenerBatalla(String batallaId) {
        Batalla b = batallaRepo.findById(batallaId)
            .orElseThrow(() -> new RuntimeException("Batalla no encontrada"));
        return buildResponse(b);
    }

    public Map<String, Object> rendirse(String batallaId) {
        Batalla b = batallaRepo.findById(batallaId)
            .orElseThrow(() -> new RuntimeException("Batalla no encontrada"));
        b.setEstado("RENDIDA");
        b.setFinishedAt(LocalDateTime.now());
        batallaRepo.save(b);
        Map<String, Object> resp = buildResponse(b);
        resp.put("mensaje", "Te has rendido. " + b.getNombreEnemigo() + " sigue en pie.");
        return resp;
    }

    private Map<String, Object> buildResponse(Batalla b) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("batallaId", b.getId());
        resp.put("turno", b.getTurnoActual());
        resp.put("estado", b.getEstado());
        resp.put("hpJugador", b.getHpJugador());
        resp.put("hpJugadorMax", b.getHpJugadorMax());
        resp.put("hpEnemigo", b.getHpEnemigo());
        resp.put("hpEnemigoMax", b.getHpEnemigoMax());
        resp.put("nombreEnemigo", b.getNombreEnemigo());
        resp.put("iaTipoEnemigo", b.getIaTipoEnemigo());
        resp.put("cartasRestantes", b.getCartasRestantes());

        List<LogTurno> historial = b.getHistorial();
        int desde = Math.max(0, historial.size() - 5);
        resp.put("ultimosTurnos", historial.subList(desde, historial.size()));

        return resp;
    }
}
