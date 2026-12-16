package com.andesrent;

import javafx.application.Application;

/**
 * Clase de arranque. Existe porque al empaquetar el programa en un .jar (instalador),
 * la clase principal no puede extender de Application directamente.
 */
public class Launcher {

    public static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }
}