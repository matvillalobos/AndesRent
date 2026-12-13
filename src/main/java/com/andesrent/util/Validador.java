package com.andesrent.util;

import com.andesrent.exception.ValidacionException;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Reúne todas las validaciones de datos del programa.
 * Cada método lanza ValidacionException con un mensaje que dice qué corregir.
 */
public final class Validador {

    public static final int IMAGEN_MAX_BYTES = 2 * 1024 * 1024; // 2 MB

    private static final Pattern PATRON_RUT = Pattern.compile("^\\d{7,8}-[\\dkK]$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^\\d{9}$");

    private Validador() {
    }

    /** El texto no puede estar vacío ni superar el largo máximo. */
    public static void validarTexto(String valor, String campo, int largoMaximo) throws ValidacionException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException("El campo \"" + campo + "\" es obligatorio.");
        }
        if (valor.trim().length() > largoMaximo) {
            throw new ValidacionException("El campo \"" + campo + "\" no puede superar los "
                    + largoMaximo + " caracteres.");
        }
    }

    /** El número debe estar entre el mínimo y el máximo (ambos incluidos). */
    public static void validarRango(int valor, int minimo, int maximo, String campo) throws ValidacionException {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException("El campo \"" + campo + "\" debe estar entre "
                    + minimo + " y " + maximo + ".");
        }
    }

    /** El valor debe ser una de las opciones de la lista cerrada. */
    public static void validarOpcion(String valor, List<String> opciones, String campo) throws ValidacionException {
        if (valor == null || !opciones.contains(valor)) {
            throw new ValidacionException("Seleccione una opción válida en \"" + campo + "\".");
        }
    }

    /** El código debe ser el prefijo del tipo seguido de 4 dígitos (ej: CA1234). */
    public static void validarCodigo(String codigo, String prefijo) throws ValidacionException {
        if (codigo == null || !codigo.matches("^" + prefijo + "\\d{4}$")) {
            throw new ValidacionException("El código debe tener el formato " + prefijo + "0000: las letras "
                    + prefijo + " seguidas de 4 dígitos (ejemplo: " + prefijo + "1234).");
        }
    }

    public static void validarRut(String rut) throws ValidacionException {
        if (rut == null || !PATRON_RUT.matcher(rut).matches()) {
            throw new ValidacionException("El RUT debe tener el formato 12345678-9 (sin puntos y con guion).");
        }
    }

    public static void validarTelefono(String telefono) throws ValidacionException {
        if (telefono == null || !PATRON_TELEFONO.matcher(telefono).matches()) {
            throw new ValidacionException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }
    }

    public static void validarImagen(byte[] imagen) throws ValidacionException {
        if (imagen == null || imagen.length == 0) {
            throw new ValidacionException("Debe seleccionar una imagen para el equipo.");
        }
        if (imagen.length > IMAGEN_MAX_BYTES) {
            throw new ValidacionException("La imagen no puede superar los 2 MB.");
        }
    }

    /** Convierte un texto a número entero; si no es un número, avisa qué corregir. */
    public static int convertirEntero(String texto, String campo) throws ValidacionException {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new ValidacionException("El campo \"" + campo + "\" debe ser un número entero.");
        }
    }
}


