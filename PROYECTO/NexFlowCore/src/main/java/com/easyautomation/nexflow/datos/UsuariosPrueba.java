package com.easyautomation.nexflow.datos;

// aqui estan los usuarios de prueba, uno por cada tipo de usuario
// sirven para probar la app y ensenarsela al profesor
// columnas: id, nombre, apellidos, correo, contrasena, telefono, rol
public class UsuariosPrueba {

    public static final String[][] LISTA = {
        {"u-admin", "Manuel", "Delgado Lopes", "admin@nexflow.es", "Admin1234", "611111111", "ADMIN"},
        {"u-admin2", "Karlos", "Gorrochategui Perez", "admin2@nexflow.es", "Admin1234", "611111112", "ADMIN"},
        {"u-trabajador", "Laura", "Martin", "trabajador@nexflow.es", "Trabajador1234", "622222222", "TRABAJADOR"},
        {"u-practicas", "Pablo", "Gomez", "practicas@nexflow.es", "Practicas1234", "633333333", "PRACTICAS"},
        {"u-cliente", "Carlos", "Ruiz", "cliente@nexflow.es", "Cliente1234", "644444444", "CLIENTE"}
    };
}
