package com.andesrent.model;

import com.andesrent.exception.ValidacionException;
import com.andesrent.util.Validador;
import java.util.List;

public class Bicicleta extends Equipo implements Inspeccionable {

    public static final String PREFIJO = "BI";
    public static final List<String> SUSPENSIONES = List.of("Rígida", "Delantera", "Doble");
    public static final int RODADO_MINIMO = 24;
    public static final int RODADO_MAXIMO = 29;

    private static final int TARIFA_DIA = 10000;
    private static final int RECARGO_DOBLE_SUSPENSION = 6000;

    private int rodado;
    private String suspension;

    public Bicicleta(String codigo, String marca, int diasArriendo, Estado estado, Cliente cliente,
                     byte[] imagen, int rodado, String suspension) throws ValidacionException {
        super(codigo, marca, diasArriendo, estado, cliente, imagen);
        setRodado(rodado);
        setSuspension(suspension);
    }

    /** Regla de la bicicleta: $10.000 por día + $6.000 si tiene suspensión doble. */
    @Override
    public int calcularValor() {
        int valor = TARIFA_DIA * getDiasArriendo();
        if ("Doble".equals(suspension)) {
            valor += RECARGO_DOBLE_SUSPENSION;
        }
        return valor;
    }

    @Override
    public String getTipo() {
        return "Bicicleta";
    }

    @Override
    public String getPrefijo() {
        return PREFIJO;
    }

    @Override
    public String getDetalle() {
        return "Rodado: " + rodado + " pulgadas\nSuspensión: " + suspension;
    }

    @Override
    public String obtenerChecklist() {
        return "Revisar frenos, cadena, neumáticos y suspensión.";
    }

    public int getRodado() {
        return rodado;
    }

    public final void setRodado(int rodado) throws ValidacionException {
        Validador.validarRango(rodado, RODADO_MINIMO, RODADO_MAXIMO, "Rodado (pulgadas)");
        this.rodado = rodado;
    }

    public String getSuspension() {
        return suspension;
    }

    public final void setSuspension(String suspension) throws ValidacionException {
        Validador.validarOpcion(suspension, SUSPENSIONES, "Suspensión");
        this.suspension = suspension;
    }
}