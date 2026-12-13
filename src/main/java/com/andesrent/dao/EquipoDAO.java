package com.andesrent.dao;

import com.andesrent.exception.DatosException;
import com.andesrent.model.Cliente;
import com.andesrent.model.Equipo;
import com.andesrent.model.Estado;
import java.util.List;
import java.util.Map;

/** Contrato de acceso a datos de los equipos. */
public interface EquipoDAO {

    /** Lee todos los equipos; usa el mapa para asociar cada uno con su cliente (por RUT). */
    List<Equipo> listar(Map<String, Cliente> clientesPorRut) throws DatosException;

    void insertar(Equipo equipo) throws DatosException;

    void actualizar(Equipo equipo) throws DatosException;

    void actualizarEstado(String codigo, Estado estado) throws DatosException;

    void eliminar(String codigo) throws DatosException;
}