package com.slay.combate.model;

public class LogTurno {

    private int numeroTurno;
    private String accionJugador;
    private int danioJugador;
    private String accionEnemigo;
    private int danioEnemigo;
    private int hpJugadorDespues;
    private int hpEnemigoDespues;

    public LogTurno() {}

    public int getNumeroTurno() {
        return numeroTurno;
    }

    public void setNumeroTurno(int numeroTurno) {
        this.numeroTurno = numeroTurno;
    }

    public String getAccionJugador() {
        return accionJugador;
    }

    public void setAccionJugador(String accionJugador) {
        this.accionJugador = accionJugador;
    }

    public int getDanioJugador() {
        return danioJugador;
    }

    public void setDanioJugador(int danioJugador) {
        this.danioJugador = danioJugador;
    }

    public String getAccionEnemigo() {
        return accionEnemigo;
    }

    public void setAccionEnemigo(String accionEnemigo) {
        this.accionEnemigo = accionEnemigo;
    }

    public int getDanioEnemigo() {
        return danioEnemigo;
    }

    public void setDanioEnemigo(int danioEnemigo) {
        this.danioEnemigo = danioEnemigo;
    }

    public int getHpJugadorDespues() {
        return hpJugadorDespues;
    }

    public void setHpJugadorDespues(int hpJugadorDespues) {
        this.hpJugadorDespues = hpJugadorDespues;
    }

    public int getHpEnemigoDespues() {
        return hpEnemigoDespues;
    }

    public void setHpEnemigoDespues(int hpEnemigoDespues) {
        this.hpEnemigoDespues = hpEnemigoDespues;
    }
}
