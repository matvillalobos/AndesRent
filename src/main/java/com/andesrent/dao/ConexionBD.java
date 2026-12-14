package com.andesrent.dao;

import com.andesrent.exception.DatosException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Única clase que conoce los datos de conexión a SQLite.
 * La base es un archivo (andesrent.db) en la carpeta del usuario; no usa clave.
 */
public final class ConexionBD {

    private static final String URL = "jdbc:sqlite:" + System.getProperty("user.home")
            + "/andesrent.db?foreign_keys=on";
    private static boolean tablasCreadas = false;

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws DatosException {
        try {
            Connection conexion = DriverManager.getConnection(URL);
            if (!tablasCreadas) {
                crearTablas(conexion);
                tablasCreadas = true;
            }
            return conexion;
        } catch (SQLException | IOException e) {
            throw new DatosException("No se pudo abrir la base de datos.\n\nDetalle técnico: " + e.getMessage(), e);
        }
    }

    /** Ejecuta el script andesrent.sql (solo crea lo que todavía no existe). */
    private static void crearTablas(Connection conexion) throws SQLException, IOException {
        try (InputStream entrada = ConexionBD.class.getResourceAsStream("/andesrent.sql");
             Statement sentencia = conexion.createStatement()) {
            if (entrada == null) {
                throw new IOException("No se encontró el script andesrent.sql");
            }
            String script = new String(entrada.readAllBytes(), StandardCharsets.UTF_8)
                    .replaceAll("(?m)^\\s*--.*$", "");
            for (String sql : script.split(";")) {
                if (!sql.isBlank()) {
                    sentencia.execute(sql);
                }
            }
        }
    }

    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
