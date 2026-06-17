package com.slay.catalogo.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "enemigos")
public class Enemigo {

    @Id
    private String id;

    @NotBlank(message = "El nombre no puede estar vacio")
    private String nombre;

    @Min(value = 1, message = "La vida debe ser al menos 1")
    private int vida;

    @Min(value = 0, message = "El ataque no puede ser negativo")
    private int ataque;

    private String tipo;

    private String descripcion;

    private String iaTipo;

    public Enemigo() {}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getVida() {
        return vida;
    }

    public void setVida(int vida) {
        this.vida = vida;
    }

    public int getAtaque() {
        return ataque;
    }

    public void setAtaque(int ataque) {
        this.ataque = ataque;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getIaTipo() {
        return iaTipo;
    }

    public void setIaTipo(String iaTipo) {
        this.iaTipo = iaTipo;
    }
}
