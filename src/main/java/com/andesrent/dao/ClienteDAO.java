package com.andesrent.dao;

import com.andesrent.exception.DatosException;
import com.andesrent.model.Cliente;
import java.util.List;

/** Contrato de acceso a datos de los clientes. */
public interface ClienteDAO {

    List<Cliente> listar() throws DatosException;

    void insertar(Cliente cliente) throws DatosException;
}