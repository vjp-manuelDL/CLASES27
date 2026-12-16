package com.easyautomation.nexflow.modelo;

// aqui guardo una compra de la tienda
public class Pedido {

    public int id;
    public String usuarioNombre;
    public String usuarioEmail;
    public String fecha;
    public String metodoPago;
    public String estado;
    public double total;
    public String resumen;

    public Pedido(int id, String usuarioNombre, String usuarioEmail, String fecha,
                  String metodoPago, String estado, double total, String resumen) {
        this.id = id;
        this.usuarioNombre = usuarioNombre;
        this.usuarioEmail = usuarioEmail;
        this.fecha = fecha;
        this.metodoPago = metodoPago;
        this.estado = estado;
        this.total = total;
        this.resumen = resumen;
    }
}
