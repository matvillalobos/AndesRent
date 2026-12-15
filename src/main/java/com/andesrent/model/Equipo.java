package com.andesrent.model;

import com.andesrent.exception.ValidacionException;
import com.andesrent.util.Validador;
import java.util.List;

/**
 * Clase abstracta padre: contiene los datos comunes de todos los equipos.
 * Las clases hijas (Carpa, Mochila, Bicicleta) agregan sus datos propios
 * y calculan el valor del arriendo con su propia regla (polimorfismo).
 */
public abstract class Equipo {

    public static final List<String> TIPOS = List.of("Carpa", "Mochila", "Bicicleta");
    public static final int DIAS_MINIMO = 1;
    public static final int DIAS_MAXIMO = 30;

    private final String codigo; // final: no se puede modificar una vez registrado
    private String marca;
    private int diasArriendo;
    private Estado estado;
    private Cliente cliente;
    private byte[] imagen;

    public Equipo(String codigo, String marca, int diasArriendo, Estado estado,
                  Cliente cliente, byte[] imagen) throws ValidacionException {
        Validador.validarCodigo(codigo, getPrefijo());
        this.codigo = codigo;
        this.estado = estado;
        setMarca(marca);
        setDiasArriendo(diasArriendo);
        setCliente(cliente);
        setImagen(imagen);
    }

    // ---------- Métodos que cada tipo de equipo debe definir ----------

    /** Calcula el valor del arriendo. Cada subclase usa su propia regla. */
    public abstract int calcularValor();

    /** Nombre del tipo ("Carpa", "Mochila" o "Bicicleta"). */
    public abstract String getTipo();

    /** Letras con las que comienza el código de este tipo. */
    public abstract String getPrefijo();

    /** Texto con los datos propios del tipo, para mostrar en pantalla. */
    public abstract String getDetalle();

    // ---------- Comportamiento común ----------

    /** Pasa al estado siguiente. No se puede retroceder ni pasar del último. */
    public void avanzarEstado() throws ValidacionException {
        if (estado.esUltimo()) {
            throw new ValidacionException("El equipo ya está en el último estado (" + estado + ").");
        }
        estado = estado.siguiente();
    }

    /** Un equipo en el último estado ya no se puede editar ni eliminar. */
    public boolean puedeModificarse() {
        return !estado.esUltimo();
    }

    // ---------- Getters y setters con validación ----------

    public String getCodigo() {
        return codigo;
    }

    public String getMarca() {
        return marca;
    }

    public final void setMarca(String marca) throws ValidacionException {
        Validador.validarTexto(marca, "Marca / modelo", 40);
        this.marca = marca.trim();
    }

    public int getDiasArriendo() {
        return diasArriendo;
    }

    public final void setDiasArriendo(int diasArriendo) throws ValidacionException {
        Validador.validarRango(diasArriendo, DIAS_MINIMO, DIAS_MAXIMO, "Días de arriendo");
        this.diasArriendo = diasArriendo;
    }

    public Estado getEstado() {
        return estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public final void setCliente(Cliente cliente) throws ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("Seleccione un cliente o registre uno nuevo.");
        }
        this.cliente = cliente;
    }

    public byte[] getImagen() {
        return imagen;
    }

    public final void setImagen(byte[] imagen) throws ValidacionException {
        Validador.validarImagen(imagen);
        this.imagen = imagen;
    }
}