package com.andesrent.model;

import com.andesrent.exception.ValidacionException;
import com.andesrent.util.Validador;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Cliente que arrienda equipos. Relación uno a muchos:
 * un cliente tiene una lista con todos sus equipos.
 */
public class Cliente {

    private final String rut;
    private String nombre;
    private String telefono;
    private final List<Equipo> equipos = new ArrayList<>();

    public Cliente(String rut, String nombre, String telefono) throws ValidacionException {
        Validador.validarRut(rut);
        this.rut = rut;
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) throws ValidacionException {
        Validador.validarTexto(nombre, "Nombre del cliente", 80);
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public final void setTelefono(String telefono) throws ValidacionException {
        Validador.validarTelefono(telefono);
        this.telefono = telefono;
    }

    public List<Equipo> getEquipos() {
        return Collections.unmodifiableList(equipos);
    }

    public void agregarEquipo(Equipo equipo) {
        equipos.add(equipo);
    }

    public void quitarEquipo(Equipo equipo) {
        equipos.remove(equipo);
    }

    /** Texto que se muestra en la lista desplegable de clientes. */
    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
