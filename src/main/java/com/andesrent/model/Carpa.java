package com.andesrent.model;

import com.andesrent.exception.ValidacionException;
import com.andesrent.util.Validador;
import java.util.List;

public class Carpa extends Equipo implements Inspeccionable {

    public static final String PREFIJO = "CA";
    public static final List<String> ESTACIONES = List.of("Verano", "Invierno", "Tres estaciones");
    public static final int CAPACIDAD_MINIMA = 1;
    public static final int CAPACIDAD_MAXIMA = 8;

    private static final int TARIFA_DIA = 6000;
    private static final int ADICIONAL_POR_PERSONA = 1500;

    private int capacidadPersonas;
    private String estacion;

    public Carpa(String codigo, String marca, int diasArriendo, Estado estado, Cliente cliente,
                 byte[] imagen, int capacidadPersonas, String estacion) throws ValidacionException {
        super(codigo, marca, diasArriendo, estado, cliente, imagen);
        setCapacidadPersonas(capacidadPersonas);
        setEstacion(estacion);
    }

    /** Regla de la carpa: $6.000 por día + $1.500 por cada persona de capacidad. */
    @Override
    public int calcularValor() {
        return TARIFA_DIA * getDiasArriendo() + ADICIONAL_POR_PERSONA * capacidadPersonas;
    }

    @Override
    public String getTipo() {
        return "Carpa";
    }

    @Override
    public String getPrefijo() {
        return PREFIJO;
    }

    @Override
    public String getDetalle() {
        return "Capacidad: " + capacidadPersonas + " personas\nEstación: " + estacion;
    }

    @Override
    public String obtenerChecklist() {
        return "Revisar varillas, cierres, costuras y sobretecho.";
    }

    public int getCapacidadPersonas() {
        return capacidadPersonas;
    }

    public final void setCapacidadPersonas(int capacidadPersonas) throws ValidacionException {
        Validador.validarRango(capacidadPersonas, CAPACIDAD_MINIMA, CAPACIDAD_MAXIMA, "Capacidad (personas)");
        this.capacidadPersonas = capacidadPersonas;
    }

    public String getEstacion() {
        return estacion;
    }

    public final void setEstacion(String estacion) throws ValidacionException {
        Validador.validarOpcion(estacion, ESTACIONES, "Estación");
        this.estacion = estacion;
    }
}