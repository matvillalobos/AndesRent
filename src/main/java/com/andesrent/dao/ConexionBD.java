package com.andesrent.dao;

import com.andesrent.exception.DatosException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Única clase que conoce los datos de conexión a MySQL.
 * Si cambia la clave o el servidor, solo se modifica aquí.
 */
public final class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/andesrent"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
    private static final String USUARIO = "root";
    private static final String CLAVE = "root"; // <-- CAMBIAR por la clave de su MySQL

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws DatosException {
        try {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException e) {
            throw new DatosException("No se pudo conectar a la base de datos. Revise que MySQL esté "
                    + "encendido, que exista la base 'andesrent' y que la clave en ConexionBD sea correcta."
                    + "\n\nDetalle técnico: " + e.getMessage(), e);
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