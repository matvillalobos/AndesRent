package com.andesrent.repository;

import com.andesrent.dao.ClienteDAO;
import com.andesrent.dao.EquipoDAO;
import com.andesrent.exception.DatosException;
import com.andesrent.exception.ValidacionException;
import com.andesrent.model.Cliente;
import com.andesrent.model.Equipo;
import com.andesrent.model.Estado;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository: centraliza todas las operaciones sobre equipos y clientes.
 * Es lo único que usa el controlador. Trabaja con las INTERFACES de los DAO
 * (no sabe si detrás hay MySQL u otra cosa) y mantiene las colecciones en memoria
 * sincronizadas con la base de datos.
 */
public class EquipoRepository {

    private final EquipoDAO equipoDAO;
    private final ClienteDAO clienteDAO;

    private final List<Equipo> equipos = new ArrayList<>();
    private final Map<String, Cliente> clientes = new LinkedHashMap<>(); // clave: RUT

    public EquipoRepository(EquipoDAO equipoDAO, ClienteDAO clienteDAO) {
        this.equipoDAO = equipoDAO;
        this.clienteDAO = clienteDAO;
    }

    /** Carga desde la base de datos todos los clientes y equipos. Se llama al iniciar. */
    public void cargarDatos() throws DatosException {
        equipos.clear();
        clientes.clear();
        for (Cliente cliente : clienteDAO.listar()) {
            clientes.put(cliente.getRut(), cliente);
        }
        for (Equipo equipo : equipoDAO.listar(clientes)) {
            equipos.add(equipo);
            equipo.getCliente().agregarEquipo(equipo);
        }
    }

    // ---------------------------- CLIENTES ----------------------------

    public List<Cliente> getClientes() {
        return new ArrayList<>(clientes.values());
    }

    public void registrarCliente(Cliente cliente) throws ValidacionException, DatosException {
        if (clientes.containsKey(cliente.getRut())) {
            throw new ValidacionException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        clienteDAO.insertar(cliente);
        clientes.put(cliente.getRut(), cliente);
    }

    // ---------------------------- EQUIPOS -----------------------------

    public List<Equipo> getEquipos() {
        return Collections.unmodifiableList(equipos);
    }

    public Equipo buscarPorCodigo(String codigo) {
        for (Equipo equipo : equipos) {
            if (equipo.getCodigo().equals(codigo)) {
                return equipo;
            }
        }
        return null;
    }

    public void agregar(Equipo equipo) throws ValidacionException, DatosException {
        if (equipo.getEstado() != Estado.primero()) {
            throw new ValidacionException("Un equipo nuevo debe registrarse en el estado " + Estado.primero() + ".");
        }
        if (!clientes.containsKey(equipo.getCliente().getRut())) {
            throw new ValidacionException("El cliente no está registrado.");
        }
        if (buscarPorCodigo(equipo.getCodigo()) != null) {
            throw new ValidacionException("Ya existe un equipo con el código " + equipo.getCodigo() + ".");
        }
        equipoDAO.insertar(equipo);
        equipos.add(equipo);
        equipo.getCliente().agregarEquipo(equipo);
    }

    /** Reemplaza el equipo guardado (mismo código) por la versión editada. */
    public void actualizar(Equipo editado) throws ValidacionException, DatosException {
        Equipo original = buscarPorCodigo(editado.getCodigo());
        if (original == null) {
            throw new ValidacionException("No existe un equipo con el código " + editado.getCodigo() + ".");
        }
        if (!original.puedeModificarse()) {
            throw new ValidacionException("El equipo está en estado " + original.getEstado()
                    + " y ya no puede editarse.");
        }
        equipoDAO.actualizar(editado);
        original.getCliente().quitarEquipo(original);
        equipos.set(equipos.indexOf(original), editado);
        editado.getCliente().agregarEquipo(editado);
    }

    public void eliminar(Equipo equipo) throws ValidacionException, DatosException {
        if (!equipo.puedeModificarse()) {
            throw new ValidacionException("El equipo está en estado " + equipo.getEstado()
                    + " y ya no puede eliminarse.");
        }
        equipoDAO.eliminar(equipo.getCodigo());
        equipos.removeIf(actual -> actual.getCodigo().equals(equipo.getCodigo()));
        equipo.getCliente().quitarEquipo(equipo);
    }

    /** Avanza el equipo al estado siguiente (primero en la base de datos, luego en memoria). */
    public void avanzarEstado(Equipo equipo) throws ValidacionException, DatosException {
        Estado siguiente = equipo.getEstado().siguiente();
        if (siguiente == null) {
            throw new ValidacionException("El equipo ya está en el último estado (" + equipo.getEstado() + ").");
        }
        equipoDAO.actualizarEstado(equipo.getCodigo(), siguiente);
        equipo.avanzarEstado();
    }

    // ----------------------------- BÚSQUEDA ----------------------------

    /** Busca por texto (código, nombre o RUT del cliente) en todos los tipos. */
    public List<Equipo> buscar(String texto) {
        return buscar(texto, "Todos");
    }

    /** Busca por texto y además filtra por tipo ("Todos" no filtra por tipo). */
    public List<Equipo> buscar(String texto, String tipo) {
        String filtro = (texto == null) ? "" : texto.trim().toLowerCase();
        List<Equipo> resultado = new ArrayList<>();
        for (Equipo equipo : equipos) {
            boolean coincideTipo = tipo == null || tipo.equals("Todos") || equipo.getTipo().equals(tipo);
            boolean coincideTexto = equipo.getCodigo().toLowerCase().contains(filtro)
                    || equipo.getCliente().getNombre().toLowerCase().contains(filtro)
                    || equipo.getCliente().getRut().toLowerCase().contains(filtro);
            if (coincideTipo && coincideTexto) {
                resultado.add(equipo);
            }
        }
        return resultado;
    }

    // ---------------------------- INDICADORES --------------------------

    public int cantidadTotal() {
        return equipos.size();
    }

    /** Suma el valor de todos los equipos; cada uno calcula el suyo (polimorfismo). */
    public int valorTotal() {
        int total = 0;
        for (Equipo equipo : equipos) {
            total += equipo.calcularValor();
        }
        return total;
    }
}