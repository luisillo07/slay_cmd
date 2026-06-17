package com.slay.combate.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "batallas")
public class Batalla {

    @Id
    private String id;

    private Long usuarioId;
    private String enemigoId;
    private String nombreEnemigo;
    private int turnoActual;
    private int hpJugador;
    private int hpJugadorMax;
    private int hpEnemigo;
    private int hpEnemigoMax;
    private int ataqueEnemigo;
    private String iaTipoEnemigo;
    private String estado;
    private List<String> cartasRestantes;
    private List<String> cartasUsadasIds;
    private List<LogTurno> historial;
    private LocalDateTime createdAt;
    private LocalDateTime finishedAt;

    public Batalla() {}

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

    public String getEnemigoId() {
        return enemigoId;
    }

    public void setEnemigoId(String enemigoId) {
        this.enemigoId = enemigoId;
    }

    public String getNombreEnemigo() {
        return nombreEnemigo;
    }

    public void setNombreEnemigo(String nombreEnemigo) {
        this.nombreEnemigo = nombreEnemigo;
    }

    public int getTurnoActual() {
        return turnoActual;
    }

    public void setTurnoActual(int turnoActual) {
        this.turnoActual = turnoActual;
    }

    public int getHpJugador() {
        return hpJugador;
    }

    public void setHpJugador(int hpJugador) {
        this.hpJugador = hpJugador;
    }

    public int getHpJugadorMax() {
        return hpJugadorMax;
    }

    public void setHpJugadorMax(int hpJugadorMax) {
        this.hpJugadorMax = hpJugadorMax;
    }

    public int getHpEnemigo() {
        return hpEnemigo;
    }

    public void setHpEnemigo(int hpEnemigo) {
        this.hpEnemigo = hpEnemigo;
    }

    public int getHpEnemigoMax() {
        return hpEnemigoMax;
    }

    public void setHpEnemigoMax(int hpEnemigoMax) {
        this.hpEnemigoMax = hpEnemigoMax;
    }

    public int getAtaqueEnemigo() {
        return ataqueEnemigo;
    }

    public void setAtaqueEnemigo(int ataqueEnemigo) {
        this.ataqueEnemigo = ataqueEnemigo;
    }

    public String getIaTipoEnemigo() {
        return iaTipoEnemigo;
    }

    public void setIaTipoEnemigo(String iaTipoEnemigo) {
        this.iaTipoEnemigo = iaTipoEnemigo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public List<String> getCartasRestantes() {
        return cartasRestantes;
    }

    public void setCartasRestantes(List<String> cartasRestantes) {
        this.cartasRestantes = cartasRestantes;
    }

    public List<String> getCartasUsadasIds() {
        return cartasUsadasIds;
    }

    public void setCartasUsadasIds(List<String> cartasUsadasIds) {
        this.cartasUsadasIds = cartasUsadasIds;
    }

    public List<LogTurno> getHistorial() {
        return historial;
    }

    public void setHistorial(List<LogTurno> historial) {
        this.historial = historial;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(LocalDateTime finishedAt) {
        this.finishedAt = finishedAt;
    }
}
