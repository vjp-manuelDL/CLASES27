package com.easyautomation.nexflow.modelo;

// aqui guardo un flujo de automatizacion (lo principal de NexFlow)
public class Flujo {

    public int id;
    public String nombre;
    public String descripcion;
    public String disparador;
    public boolean activo;
    public int ejecuciones;
    public String ultimaEjecucion;
    public String creadoPor;

    public Flujo(int id, String nombre, String descripcion, String disparador, boolean activo,
                 int ejecuciones, String ultimaEjecucion, String creadoPor) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.disparador = disparador;
        this.activo = activo;
        this.ejecuciones = ejecuciones;
        this.ultimaEjecucion = ultimaEjecucion;
        this.creadoPor = creadoPor;
    }
}
