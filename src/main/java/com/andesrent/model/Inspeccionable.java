package com.andesrent.model;

/**
 * Contrato común para los equipos que se revisan al ser devueltos.
 * Lo implementan Carpa y Bicicleta (la Mochila no necesita revisión técnica).
 */
public interface Inspeccionable {

    /** Texto con los puntos que se deben revisar en la devolución. */
    String obtenerChecklist();
}