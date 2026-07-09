package com.slay.combate.service;

import com.slay.combate.client.CatalogoClient;
import com.slay.combate.model.Mazo;
import com.slay.combate.repository.MazoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MazoService {

    @Autowired
    private MazoRepository mazoRepo;

    @Autowired
    private CatalogoClient catalogoClient;

    public List<String> getCartasJugador(Long usuarioId) {
        Optional<Mazo> mazoOpt = mazoRepo.findByUsuarioId(usuarioId);
        if (mazoOpt.isPresent()) {
            return new ArrayList<>(mazoOpt.get().getCartasIds());
        }
        return new ArrayList<>();
    }

    public Mazo getOMazo(Long usuarioId) {
        return mazoRepo.findByUsuarioId(usuarioId).orElse(null);
    }

    public void agregarCarta(Long usuarioId, String cartaId) {
        if (cartaId == null || cartaId.isEmpty()) return;

        Mazo m = mazoRepo.findByUsuarioId(usuarioId).orElse(null);

        if (m == null) {
            m = new Mazo();
            m.setUsuarioId(usuarioId);
            m.setCartasIds(new ArrayList<>());
        }

        if (!m.getCartasIds().contains(cartaId)) {
            m.getCartasIds().add(cartaId);
        }

        mazoRepo.save(m);
    }

    public List<Map<String, Object>> obtenerMazo(Long usuarioId) {
        Mazo m = getOMazo(usuarioId);
        if (m == null || m.getCartasIds().isEmpty()) {
            m = regalarCartasIniciales(usuarioId);
        }
        if (m == null || m.getCartasIds().isEmpty()) {
            return new ArrayList<>();
        }

        List<Map<String, Object>> cartas = new ArrayList<>();
        for (String id : m.getCartasIds()) {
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

    private Mazo regalarCartasIniciales(Long usuarioId) {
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
                return nuevoMazo;
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
