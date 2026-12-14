package com.andesrent.dao;

import com.andesrent.exception.DatosException;
import com.andesrent.exception.ValidacionException;
import com.andesrent.model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Implementación del ClienteDAO usando SQLite (sentencias parametrizadas). */
public class ClienteDAOSQLite implements ClienteDAO {

    private static final String SQL_LISTAR = "SELECT rut, nombre, telefono FROM cliente ORDER BY nombre";
    private static final String SQL_INSERTAR = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?)";

    @Override
    public List<Cliente> listar() throws DatosException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono")));
            }
        } catch (SQLException | ValidacionException e) {
            throw new DatosException("No se pudieron leer los clientes: " + e.getMessage(), e);
        }
        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws DatosException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se insertó el cliente.");
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudo guardar el cliente: " + e.getMessage(), e);
        }
    }
}
