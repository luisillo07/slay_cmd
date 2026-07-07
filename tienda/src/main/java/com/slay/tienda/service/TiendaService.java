package com.slay.tienda.service;

import com.slay.tienda.client.CatalogoClient;
import com.slay.tienda.client.CombateClient;
import com.slay.tienda.client.PerfilClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class TiendaService {

    @Autowired
    private CatalogoClient catalogoClient;

    @Autowired
    private CombateClient combateClient;

    @Autowired
    private PerfilClient perfilClient;

    public List<Map<String, Object>> listarCartasTienda() {
        List<Map<String, Object>> resultado = new ArrayList<>();
        try {
            var resp = catalogoClient.listarCartas();
            if (resp.getBody() != null) {
                for (Map<String, Object> c : resp.getBody()) {
                    Map<String, Object> carta = new HashMap<>();
                    carta.put("id", c.get("id"));
                    carta.put("nombre", c.get("nombre"));
                    carta.put("danio", c.get("danio"));
                    carta.put("rareza", c.get("rareza"));
                    carta.put("coste", c.get("coste"));
                    carta.put("precio", ((Number) c.getOrDefault("coste", 1)).intValue());
                    resultado.add(carta);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("No se pudo conectar con el catálogo");
        }
        return resultado;
    }

    public Map<String, Object> comprarCarta(Long usuarioId, String cartaId) {
        Map<String, Object> respuesta = new HashMap<>();

        int precio = obtenerPrecioCarta(cartaId);
        if (precio == 0) {
            throw new RuntimeException("Carta no encontrada en el catálogo");
        }

        try {
            Map<String, Integer> bodyOro = new HashMap<>();
            bodyOro.put("costo", precio);
            ResponseEntity<Map<String, Object>> respOro = perfilClient.gastarOro(usuarioId, bodyOro);

            if (!respOro.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("No tienes suficiente oro. Precio: " + precio);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error al procesar el pago: " + e.getMessage());
        }

        try {
            Map<String, String> bodyCarta = new HashMap<>();
            bodyCarta.put("cartaId", cartaId);
            combateClient.agregarCarta(usuarioId, bodyCarta);
        } catch (Exception e) {
            throw new RuntimeException("Error al agregar la carta al mazo: " + e.getMessage());
        }

        respuesta.put("mensaje", "Carta comprada por " + precio + " de oro");
        respuesta.put("cartaId", cartaId);
        respuesta.put("precio", precio);
        return respuesta;
    }

    private int obtenerPrecioCarta(String cartaId) {
        try {
            var resp = catalogoClient.listarCartas();
            if (resp.getBody() != null) {
                for (Map<String, Object> c : resp.getBody()) {
                    if (cartaId.equals(c.get("id"))) {
                        return ((Number) c.getOrDefault("coste", 1)).intValue();
                    }
                }
            }
        } catch (Exception ignored) {}
        return 0;
    }
}
