package com.iesvjp.orm;

// la lanzo cuando el find devuelve null
public class NoEncontradoException extends RuntimeException {

    public NoEncontradoException(String mensaje) {
        super(mensaje); // mensaje que ve el usuario
    }
}
