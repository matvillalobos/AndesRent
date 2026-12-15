package com.andesrent.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/** Ventanas de mensaje (error, información y confirmación) con el estilo de la aplicación. */
public final class Mensajes {

    private Mensajes() {
    }

    public static void error(String mensaje) {
        mostrar(Alert.AlertType.ERROR, "Error", mensaje);
    }

    public static void info(String mensaje) {
        mostrar(Alert.AlertType.INFORMATION, "Información", mensaje);
    }

    /** Pregunta Sí/No al usuario. Devuelve true solo si presiona "Sí". */
    public static boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO);
        alerta.setTitle("Confirmación");
        alerta.setHeaderText(null);
        Estilos.aplicar(alerta.getDialogPane());
        return alerta.showAndWait().filter(boton -> boton == ButtonType.YES).isPresent();
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        Estilos.aplicar(alerta.getDialogPane());
        alerta.showAndWait();
    }
}