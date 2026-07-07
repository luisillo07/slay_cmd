package com.slay.mazmorra.model;

public class Sala {

    private int numeroSala;
    private String enemigoId;
    private String nombreEnemigo;
    private String tipo;
    private String estadoSala;
    private String batallaId;

    public Sala() {}

    public int getNumeroSala() {
        return numeroSala;
    }

    public void setNumeroSala(int numeroSala) {
        this.numeroSala = numeroSala;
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

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getEstadoSala() {
        return estadoSala;
    }

    public void setEstadoSala(String estadoSala) {
        this.estadoSala = estadoSala;
    }

    public String getBatallaId() {
        return batallaId;
    }

    public void setBatallaId(String batallaId) {
        this.batallaId = batallaId;
    }
}
