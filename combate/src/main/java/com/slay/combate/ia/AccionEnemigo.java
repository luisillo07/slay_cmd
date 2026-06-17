package com.slay.combate.ia;

public class AccionEnemigo {

    private String tipo;
    private int valor;
    private String descripcion;

    public AccionEnemigo() {}

    public AccionEnemigo(String tipo, int valor, String descripcion) {
        this.tipo = tipo;
        this.valor = valor;
        this.descripcion = descripcion;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public int getValor() {
        return valor;
    }

    public void setValor(int valor) {
        this.valor = valor;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
