package com.easyautomation.nexflow.modelo;

// aqui los datos del perfil que cada usuario personaliza en Ajustes > Perfil
// (foto, alias, estado, mensaje, sobre mi y color). Se guardan en SQLite, tabla perfiles
public class Perfil {

    // aqui los estados que se pueden elegir, como en las apps de chat
    public static final String[] ESTADOS = {"Disponible", "Ocupado", "Ausente", "Invisible"};

    private String usuarioId;
    private String alias = "";
    private String estado = "Disponible";
    private String mensaje = "";
    private String sobreMi = "";
    // aqui -1 significa usar el color del rol
    private int color = -1;
    private byte[] foto;

    public Perfil(String usuarioId) {
        this.usuarioId = usuarioId;
    }

    // aqui el nombre que se ensena arriba: el alias si tiene, si no el nombre completo
    public String nombreVisible(Usuario u) {
        return alias == null || alias.isBlank() ? u.getNombreCompleto() : alias;
    }

    // aqui una copia para editar sin tocar el original hasta guardar
    public Perfil copia() {
        Perfil p = new Perfil(usuarioId);
        p.alias = alias;
        p.estado = estado;
        p.mensaje = mensaje;
        p.sobreMi = sobreMi;
        p.color = color;
        p.foto = foto;
        return p;
    }

    public String getUsuarioId() { return usuarioId; }
    public String getAlias() { return alias == null ? "" : alias; }
    public void setAlias(String alias) { this.alias = alias == null ? "" : alias.trim(); }
    public String getEstado() { return estado == null ? "Disponible" : estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getMensaje() { return mensaje == null ? "" : mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje == null ? "" : mensaje.trim(); }
    public String getSobreMi() { return sobreMi == null ? "" : sobreMi; }
    public void setSobreMi(String sobreMi) { this.sobreMi = sobreMi == null ? "" : sobreMi.trim(); }
    public int getColor() { return color; }
    public void setColor(int color) { this.color = color; }
    public byte[] getFoto() { return foto; }
    public void setFoto(byte[] foto) { this.foto = foto; }
}
