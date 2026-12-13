package com.andesrent.exception;

/**
 * Se lanza cuando ocurre un problema al acceder a la base de datos
 * (conexión caída, error en una consulta, etc.).
 */
public class DatosException extends Exception {

    public DatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}