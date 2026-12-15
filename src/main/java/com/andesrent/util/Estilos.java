package com.andesrent.util;

import javafx.scene.Scene;
import javafx.scene.control.DialogPane;

/** Aplica la hoja de estilos propia de la aplicación a todas las ventanas. */
public final class Estilos {

    private static final String RUTA_CSS = "/com/andesrent/css/estilos.css";

    private Estilos() {
    }

    public static void aplicar(Scene escena) {
        escena.getStylesheets().add(Estilos.class.getResource(RUTA_CSS).toExternalForm());
    }

    public static void aplicar(DialogPane dialogo) {
        dialogo.getStylesheets().add(Estilos.class.getResource(RUTA_CSS).toExternalForm());
    }
}