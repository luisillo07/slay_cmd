package com.slay.historial.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "partidas")
public class Partida {

    @Id
    private String id;

    private Long usuarioId;
    private String resultado;
    private int salasCompletadas;
    private int nivelFinal;
    private int cartasEnMazo;
    private LocalDateTime createdAt;

    public Partida() {}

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

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public int getSalasCompletadas() {
        return salasCompletadas;
    }

    public void setSalasCompletadas(int salasCompletadas) {
        this.salasCompletadas = salasCompletadas;
    }

    public int getNivelFinal() {
        return nivelFinal;
    }

    public void setNivelFinal(int nivelFinal) {
        this.nivelFinal = nivelFinal;
    }

    public int getCartasEnMazo() {
        return cartasEnMazo;
    }

    public void setCartasEnMazo(int cartasEnMazo) {
        this.cartasEnMazo = cartasEnMazo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
