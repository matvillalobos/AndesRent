package com.andesrent.model;

import com.andesrent.exception.ValidacionException;

/**
 * Lista cerrada de estados de un equipo, en el orden en que deben avanzar.
 * Un equipo nuevo siempre parte en RESERVADO y nunca puede retroceder.
 */
public enum Estado {
    RESERVADO("Reservado"),
    EN_ARRIENDO("En arriendo"),
    DEVUELTO("Devuelto");

    private final String texto;

    Estado(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }

    /** Primer estado del orden definido (el estado inicial). */
    public static Estado primero() {
        return values()[0];
    }

    public boolean esUltimo() {
        return this == values()[values().length - 1];
    }

    /** Devuelve el estado que sigue, o null si ya es el último. */
    public Estado siguiente() {
        if (esUltimo()) {
            return null;
        }
        return values()[ordinal() + 1];
    }

    /** Convierte el texto guardado en la base de datos al valor del enum. */
    public static Estado desdeTexto(String texto) throws ValidacionException {
        for (Estado estado : values()) {
            if (estado.texto.equals(texto)) {
                return estado;
            }
        }
        throw new ValidacionException("Estado desconocido: " + texto);
    }

    @Override
    public String toString() {
        return texto;
    }
}