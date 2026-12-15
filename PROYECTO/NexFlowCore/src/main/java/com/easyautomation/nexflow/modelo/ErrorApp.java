package com.easyautomation.nexflow.modelo;

// aqui creo mi propio error con un mensaje claro para ensenarlo al usuario
// asi nunca se ven excepciones raras en pantalla
public class ErrorApp extends Exception {

    public ErrorApp(String mensaje) {
        super(mensaje);
    }
}
