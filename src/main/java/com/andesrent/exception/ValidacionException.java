package com.andesrent.exception;

/**
 * Se lanza cuando un dato ingresado por el usuario no cumple una regla
 * (campo vacío, número fuera de rango, formato incorrecto, etc.).
 * El mensaje le indica al usuario qué debe corregir.
 */
public class ValidacionException extends Exception {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
