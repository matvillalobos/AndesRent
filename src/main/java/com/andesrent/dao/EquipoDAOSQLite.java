package com.andesrent.dao;

import com.andesrent.exception.DatosException;
import com.andesrent.exception.ValidacionException;
import com.andesrent.model.Bicicleta;
import com.andesrent.model.Carpa;
import com.andesrent.model.Cliente;
import com.andesrent.model.Equipo;
import com.andesrent.model.Estado;
import com.andesrent.model.Mochila;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Implementación del EquipoDAO usando SQLite.
 * Todas las consultas usan "?" (sentencias parametrizadas): nunca se concatenan valores.
 * Los datos de un equipo están en 2 tablas: "equipo" (comunes) y la de su tipo (propios).
 */
public class EquipoDAOSQLite implements EquipoDAO {

    private static final String SQL_LISTAR =
            "SELECT e.codigo, e.tipo, e.marca, e.dias_arriendo, e.estado, e.imagen, e.rut_cliente, "
            + "c.capacidad_personas, c.estacion, m.litros, m.uso, b.rodado, b.suspension "
            + "FROM equipo e "
            + "LEFT JOIN carpa c ON c.codigo = e.codigo "
            + "LEFT JOIN mochila m ON m.codigo = e.codigo "
            + "LEFT JOIN bicicleta b ON b.codigo = e.codigo "
            + "ORDER BY e.codigo";

    private static final String SQL_INSERTAR_EQUIPO =
            "INSERT INTO equipo (codigo, tipo, marca, dias_arriendo, estado, imagen, rut_cliente) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERTAR_CARPA =
            "INSERT INTO carpa (codigo, capacidad_personas, estacion) VALUES (?, ?, ?)";
    private static final String SQL_INSERTAR_MOCHILA =
            "INSERT INTO mochila (codigo, litros, uso) VALUES (?, ?, ?)";
    private static final String SQL_INSERTAR_BICICLETA =
            "INSERT INTO bicicleta (codigo, rodado, suspension) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR_EQUIPO =
            "UPDATE equipo SET marca = ?, dias_arriendo = ?, imagen = ?, rut_cliente = ? WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_CARPA =
            "UPDATE carpa SET capacidad_personas = ?, estacion = ? WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_MOCHILA =
            "UPDATE mochila SET litros = ?, uso = ? WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_BICICLETA =
            "UPDATE bicicleta SET rodado = ?, suspension = ? WHERE codigo = ?";

    private static final String SQL_ACTUALIZAR_ESTADO = "UPDATE equipo SET estado = ? WHERE codigo = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM equipo WHERE codigo = ?";

    // ------------------------------------------------------------------
    // CONSULTAR
    // ------------------------------------------------------------------
    @Override
    public List<Equipo> listar(Map<String, Cliente> clientesPorRut) throws DatosException {
        List<Equipo> equipos = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                equipos.add(convertirFila(rs, clientesPorRut));
            }
        } catch (SQLException | ValidacionException e) {
            throw new DatosException("No se pudieron leer los equipos: " + e.getMessage(), e);
        }
        return equipos;
    }

    /** Convierte la fila actual del resultado en un objeto Carpa, Mochila o Bicicleta. */
    private Equipo convertirFila(ResultSet rs, Map<String, Cliente> clientesPorRut)
            throws SQLException, ValidacionException {
        String codigo = rs.getString("codigo");
        String marca = rs.getString("marca");
        int dias = rs.getInt("dias_arriendo");
        Estado estado = Estado.desdeTexto(rs.getString("estado"));
        byte[] imagen = rs.getBytes("imagen");
        Cliente cliente = clientesPorRut.get(rs.getString("rut_cliente"));

        switch (rs.getString("tipo")) {
            case "Carpa":
                return new Carpa(codigo, marca, dias, estado, cliente, imagen,
                        rs.getInt("capacidad_personas"), rs.getString("estacion"));
            case "Mochila":
                return new Mochila(codigo, marca, dias, estado, cliente, imagen,
                        rs.getInt("litros"), rs.getString("uso"));
            case "Bicicleta":
                return new Bicicleta(codigo, marca, dias, estado, cliente, imagen,
                        rs.getInt("rodado"), rs.getString("suspension"));
            default:
                throw new ValidacionException("Tipo de equipo desconocido en la base de datos.");
        }
    }

    // ------------------------------------------------------------------
    // INSERTAR (2 tablas: se usa una transacción para que se guarden ambas o ninguna)
    // ------------------------------------------------------------------
    @Override
    public void insertar(Equipo equipo) throws DatosException {
        Connection con = ConexionBD.obtenerConexion();
        try {
            con.setAutoCommit(false);
            insertarDatosComunes(con, equipo);
            insertarDatosPropios(con, equipo);
            con.commit();
        } catch (SQLException e) {
            deshacer(con);
            throw new DatosException("No se pudo guardar el equipo: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(con);
        }
    }

    private void insertarDatosComunes(Connection con, Equipo equipo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_EQUIPO)) {
            ps.setString(1, equipo.getCodigo());
            ps.setString(2, equipo.getTipo());
            ps.setString(3, equipo.getMarca());
            ps.setInt(4, equipo.getDiasArriendo());
            ps.setString(5, equipo.getEstado().getTexto());
            ps.setBytes(6, equipo.getImagen());
            ps.setString(7, equipo.getCliente().getRut());
            verificarFilas(ps.executeUpdate());
        }
    }

    private void insertarDatosPropios(Connection con, Equipo equipo) throws SQLException {
        if (equipo instanceof Carpa carpa) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_CARPA)) {
                ps.setString(1, carpa.getCodigo());
                ps.setInt(2, carpa.getCapacidadPersonas());
                ps.setString(3, carpa.getEstacion());
                verificarFilas(ps.executeUpdate());
            }
        } else if (equipo instanceof Mochila mochila) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_MOCHILA)) {
                ps.setString(1, mochila.getCodigo());
                ps.setInt(2, mochila.getLitros());
                ps.setString(3, mochila.getUso());
                verificarFilas(ps.executeUpdate());
            }
        } else if (equipo instanceof Bicicleta bicicleta) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_BICICLETA)) {
                ps.setString(1, bicicleta.getCodigo());
                ps.setInt(2, bicicleta.getRodado());
                ps.setString(3, bicicleta.getSuspension());
                verificarFilas(ps.executeUpdate());
            }
        }
    }

    // ------------------------------------------------------------------
    // ACTUALIZAR
    // ------------------------------------------------------------------
    @Override
    public void actualizar(Equipo equipo) throws DatosException {
        Connection con = ConexionBD.obtenerConexion();
        try {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_EQUIPO)) {
                ps.setString(1, equipo.getMarca());
                ps.setInt(2, equipo.getDiasArriendo());
                ps.setBytes(3, equipo.getImagen());
                ps.setString(4, equipo.getCliente().getRut());
                ps.setString(5, equipo.getCodigo());
                verificarFilas(ps.executeUpdate());
            }
            actualizarDatosPropios(con, equipo);
            con.commit();
        } catch (SQLException e) {
            deshacer(con);
            throw new DatosException("No se pudo actualizar el equipo: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(con);
        }
    }

    private void actualizarDatosPropios(Connection con, Equipo equipo) throws SQLException {
        if (equipo instanceof Carpa carpa) {
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_CARPA)) {
                ps.setInt(1, carpa.getCapacidadPersonas());
                ps.setString(2, carpa.getEstacion());
                ps.setString(3, carpa.getCodigo());
                verificarFilas(ps.executeUpdate());
            }
        } else if (equipo instanceof Mochila mochila) {
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_MOCHILA)) {
                ps.setInt(1, mochila.getLitros());
                ps.setString(2, mochila.getUso());
                ps.setString(3, mochila.getCodigo());
                verificarFilas(ps.executeUpdate());
            }
        } else if (equipo instanceof Bicicleta bicicleta) {
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_BICICLETA)) {
                ps.setInt(1, bicicleta.getRodado());
                ps.setString(2, bicicleta.getSuspension());
                ps.setString(3, bicicleta.getCodigo());
                verificarFilas(ps.executeUpdate());
            }
        }
    }

    @Override
    public void actualizarEstado(String codigo, Estado estado) throws DatosException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
            ps.setString(1, estado.getTexto());
            ps.setString(2, codigo);
            verificarFilas(ps.executeUpdate());
        } catch (SQLException e) {
            throw new DatosException("No se pudo cambiar el estado: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------
    // ELIMINAR (las tablas carpa/mochila/bicicleta se borran solas por ON DELETE CASCADE)
    // ------------------------------------------------------------------
    @Override
    public void eliminar(String codigo) throws DatosException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            verificarFilas(ps.executeUpdate());
        } catch (SQLException e) {
            throw new DatosException("No se pudo eliminar el equipo: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------
    // Métodos auxiliares
    // ------------------------------------------------------------------

    /** Las escrituras deben afectar exactamente 1 fila; si no, algo salió mal. */
    private void verificarFilas(int filasAfectadas) throws SQLException {
        if (filasAfectadas != 1) {
            throw new SQLException("La operación no afectó ninguna fila.");
        }
    }

    private void deshacer(Connection con) {
        try {
            con.rollback();
        } catch (SQLException e) {
            System.err.println("No se pudo deshacer la transacción: " + e.getMessage());
        }
    }
}
