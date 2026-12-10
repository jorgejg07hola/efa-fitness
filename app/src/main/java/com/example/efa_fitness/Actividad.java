package com.example.efa_fitness;

public class Actividad {
    private final String nombre;
    private final String descripcion;
    private final String categoria;

    public Actividad(String nombre, String descripcion, String categoria) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getCategoria() {
        return categoria;
    }
}