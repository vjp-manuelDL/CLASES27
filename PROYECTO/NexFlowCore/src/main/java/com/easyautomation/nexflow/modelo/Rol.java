package com.easyautomation.nexflow.modelo;

// aqui estan los tipos de usuario que tiene la app
public enum Rol {

    ADMIN("Administrador"),
    TRABAJADOR("Trabajador"),
    PRACTICAS("Practicas"),
    CLIENTE("Cliente");

    private final String texto;

    Rol(String texto) {
        this.texto = texto;
    }

    // aqui devuelvo el nombre bonito para mostrarlo en pantalla
    public String getTexto() {
        return texto;
    }

    // aqui convierto el texto guardado en la base de datos a Rol (si viene mal, es cliente)
    public static Rol desdeTexto(String valor) {
        try {
            return Rol.valueOf(valor.trim().toUpperCase());
        } catch (Exception e) {
            return CLIENTE;
        }
    }

    @Override
    public String toString() {
        return texto;
    }
}
