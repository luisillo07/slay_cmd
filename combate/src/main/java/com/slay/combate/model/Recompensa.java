package com.slay.combate.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "recompensas")
public class Recompensa {

    @Id
    private String id;

    private String batallaId;
    private Long usuarioId;
    private List<String> cartasOfrecidasIds;
    private String cartaElegidaId;
    private boolean reclamada;

    public Recompensa() {}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBatallaId() {
        return batallaId;
    }

    public void setBatallaId(String batallaId) {
        this.batallaId = batallaId;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public List<String> getCartasOfrecidasIds() {
        return cartasOfrecidasIds;
    }

    public void setCartasOfrecidasIds(List<String> cartasOfrecidasIds) {
        this.cartasOfrecidasIds = cartasOfrecidasIds;
    }

    public String getCartaElegidaId() {
        return cartaElegidaId;
    }

    public void setCartaElegidaId(String cartaElegidaId) {
        this.cartaElegidaId = cartaElegidaId;
    }

    public boolean isReclamada() {
        return reclamada;
    }

    public void setReclamada(boolean reclamada) {
        this.reclamada = reclamada;
    }
}
