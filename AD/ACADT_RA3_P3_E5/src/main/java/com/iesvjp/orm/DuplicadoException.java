package com.iesvjp.orm;

// la lanzo cuando falla un unique (nombre de curso, email o numero de carnet repetido)
public class DuplicadoException extends RuntimeException {

    public DuplicadoException(String mensaje) {
        super(mensaje); // mensaje que ve el usuario
    }
}
