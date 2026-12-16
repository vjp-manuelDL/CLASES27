package com.easyautomation.nexflow.modelo;

// aqui guardo una consulta o incidencia de la seccion de ayuda
public class Ticket {

    public int id;
    public String usuarioNombre;
    public String asunto;
    public String categoria;
    public String mensaje;
    public String estado;
    public String respuesta;
    public String respondidoPor;
    public String fecha;

    public Ticket(int id, String usuarioNombre, String asunto, String categoria, String mensaje,
                  String estado, String respuesta, String respondidoPor, String fecha) {
        this.id = id;
        this.usuarioNombre = usuarioNombre;
        this.asunto = asunto;
        this.categoria = categoria;
        this.mensaje = mensaje;
        this.estado = estado;
        this.respuesta = respuesta;
        this.respondidoPor = respondidoPor;
        this.fecha = fecha;
    }
}
