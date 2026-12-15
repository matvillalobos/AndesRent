package com.andesrent.model;

import com.andesrent.exception.ValidacionException;
import com.andesrent.util.Validador;
import java.util.List;

public class Mochila extends Equipo {

    public static final String PREFIJO = "MO";
    public static final List<String> USOS = List.of("Trekking", "Montañismo", "Urbana");
    public static final int LITROS_MINIMO = 20;
    public static final int LITROS_MAXIMO = 100;

    private static final int TARIFA_DIA = 3000;
    private static final int LITROS_RECARGO = 60;
    private static final int RECARGO_GRANDE = 5000;

    private int litros;
    private String uso;

    public Mochila(String codigo, String marca, int diasArriendo, Estado estado, Cliente cliente,
                   byte[] imagen, int litros, String uso) throws ValidacionException {
        super(codigo, marca, diasArriendo, estado, cliente, imagen);
        setLitros(litros);
        setUso(uso);
    }

    /** Regla de la mochila: $3.000 por día + $5.000 si tiene más de 60 litros. */
    @Override
    public int calcularValor() {
        int valor = TARIFA_DIA * getDiasArriendo();
        if (litros > LITROS_RECARGO) {
            valor += RECARGO_GRANDE;
        }
        return valor;
    }

    @Override
    public String getTipo() {
        return "Mochila";
    }

    @Override
    public String getPrefijo() {
        return PREFIJO;
    }

    @Override
    public String getDetalle() {
        return "Capacidad: " + litros + " litros\nUso: " + uso;
    }

    public int getLitros() {
        return litros;
    }

    public final void setLitros(int litros) throws ValidacionException {
        Validador.validarRango(litros, LITROS_MINIMO, LITROS_MAXIMO, "Litros");
        this.litros = litros;
    }

    public String getUso() {
        return uso;
    }

    public final void setUso(String uso) throws ValidacionException {
        Validador.validarOpcion(uso, USOS, "Tipo de uso");
        this.uso = uso;
    }
}