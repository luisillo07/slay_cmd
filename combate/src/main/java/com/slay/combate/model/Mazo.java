package com.slay.combate.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "mazos")
public class Mazo {

    @Id
    private String id;

    private Long usuarioId;
    private List<String> cartasIds;

    public Mazo() {}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public List<String> getCartasIds() {
        if (cartasIds == null) cartasIds = new ArrayList<>();
        return cartasIds;
    }

    public void setCartasIds(List<String> cartasIds) {
        this.cartasIds = cartasIds;
    }
}
