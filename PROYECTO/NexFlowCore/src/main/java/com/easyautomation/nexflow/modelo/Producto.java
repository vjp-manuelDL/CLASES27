package com.easyautomation.nexflow.modelo;

// aqui guardo un producto o servicio de la tienda (planes, conectores, formacion)
public class Producto {

    private final int id;
    private final String nombre;
    private final String descripcion;
    private final String categoria;
    private final double precio;
    private final String periodo;

    public Producto(int id, String nombre, String descripcion, String categoria, double precio, String periodo) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.precio = precio;
        this.periodo = periodo;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public String getCategoria() { return categoria; }
    public double getPrecio() { return precio; }
    public String getPeriodo() { return periodo; }
}
