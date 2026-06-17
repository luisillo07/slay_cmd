package com.slay.combate.service;

import com.slay.combate.client.CatalogoClient;
import com.slay.combate.model.Batalla;
import com.slay.combate.model.Recompensa;
import com.slay.combate.repository.BatallaRepository;
import com.slay.combate.repository.RecompensaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecompensaService {

    @Autowired
    private BatallaRepository batallaRepo;

    @Autowired
    private RecompensaRepository recompensaRepo;

    @Autowired
    private MazoService mazoService;

    @Autowired
    private CatalogoClient catalogoClient;

    public List<Map<String, Object>> generarRecompensas(String batallaId) {
        Batalla b = batallaRepo.findById(batallaId)
            .orElseThrow(() -> new RuntimeException("Batalla no encontrada"));

        if (!"GANADA".equals(b.getEstado())) {
            throw new RuntimeException("La batalla no ha sido ganada");
        }

        Recompensa existente = recompensaRepo.findByBatallaId(batallaId);
        if (existente != null && existente.isReclamada()) {
            throw new RuntimeException("Recompensa ya reclamada");
        }
        if (existente != null && !existente.isReclamada()) {
            return obtenerCartasInfo(existente.getCartasOfrecidasIds());
        }

        List<String> idsQueTiene = mazoService.getCartasJugador(b.getUsuarioId());

        List<Map<String, Object>> todasCartas = new ArrayList<>();
        try {
            var resp = catalogoClient.listarCartas();
            if (resp.getBody() != null) {
                todasCartas = resp.getBody();
            }
        } catch (Exception e) {
            // sin catalogo, no hay recompensas
        }

        List<Map<String, Object>> disponibles = todasCartas.stream()
            .filter(c -> !idsQueTiene.contains((String) c.get("id")))
            .collect(Collectors.toList());

        if (disponibles.isEmpty()) {
            disponibles = new ArrayList<>(todasCartas);
        }

        List<Map<String, Object>> elegidas = seleccionarConPeso(disponibles, 3);

        List<String> idsElegidas = elegidas.stream()
            .map(c -> (String) c.get("id"))
            .collect(Collectors.toList());

        Recompensa r = new Recompensa();
        r.setBatallaId(batallaId);
        r.setUsuarioId(b.getUsuarioId());
        r.setCartasOfrecidasIds(idsElegidas);
        r.setReclamada(false);
        recompensaRepo.save(r);

        return elegidas;
    }

    public Map<String, Object> elegirRecompensa(String batallaId, String cartaId) {
        Recompensa r = recompensaRepo.findByBatallaId(batallaId);
        if (r == null || r.isReclamada()) {
            throw new RuntimeException("Recompensa no disponible");
        }

        if (!r.getCartasOfrecidasIds().contains(cartaId)) {
            throw new RuntimeException("Esa carta no está entre las ofrecidas");
        }

        r.setCartaElegidaId(cartaId);
        r.setReclamada(true);
        recompensaRepo.save(r);

        mazoService.agregarCarta(r.getUsuarioId(), cartaId);

        Map<String, Object> resp = new HashMap<>();
        resp.put("mensaje", "Carta agregada a tu mazo");
        resp.put("cartaId", cartaId);
        return resp;
    }

    private List<Map<String, Object>> seleccionarConPeso(List<Map<String, Object>> cartas, int cantidad) {
        if (cartas.size() <= cantidad) {
            return new ArrayList<>(cartas);
        }

        List<Map<String, Object>> pool = new ArrayList<>(cartas);
        List<Map<String, Object>> elegidas = new ArrayList<>();
        Random rand = new Random();

        for (int i = 0; i < cantidad && !pool.isEmpty(); i++) {
            double pesoTotal = pool.stream().mapToDouble(this::pesoRareza).sum();
            double r = rand.nextDouble() * pesoTotal;
            double acum = 0;
            Map<String, Object> elegida = null;

            for (Map<String, Object> c : pool) {
                acum += pesoRareza(c);
                if (acum >= r) {
                    elegida = c;
                    break;
                }
            }

            if (elegida != null) {
                elegidas.add(elegida);
                pool.remove(elegida);
            }
        }
        return elegidas;
    }

    private double pesoRareza(Map<String, Object> carta) {
        String rareza = (String) carta.get("rareza");
        if (rareza == null) return 6.0;
        switch (rareza.toUpperCase()) {
            case "LEGENDARIA": return 0.5;
            case "EPICA":      return 1.0;
            case "RARA":       return 2.5;
            default:           return 6.0;
        }
    }

    private List<Map<String, Object>> obtenerCartasInfo(List<String> ids) {
        List<Map<String, Object>> cartas = new ArrayList<>();
        for (String id : ids) {
            try {
                var resp = catalogoClient.obtenerCarta(id);
                if (resp.getBody() != null) {
                    cartas.add(resp.getBody());
                }
            } catch (Exception ignored) {
            }
        }
        return cartas;
    }
}
