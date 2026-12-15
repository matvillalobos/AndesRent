package com.andesrent.controller;

import com.andesrent.exception.DatosException;
import com.andesrent.exception.ValidacionException;
import com.andesrent.model.Bicicleta;
import com.andesrent.model.Carpa;
import com.andesrent.model.Cliente;
import com.andesrent.model.Equipo;
import com.andesrent.model.Estado;
import com.andesrent.model.Mochila;
import com.andesrent.repository.EquipoRepository;
import com.andesrent.util.Mensajes;
import com.andesrent.util.Validador;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/**
 * Controlador del formulario (EquipoForm.fxml), que sirve para registrar y para editar.
 * Valida los datos y se los entrega al Repository.
 */
public class EquipoFormController {

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtDias;

    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private CheckBox chkClienteNuevo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    @FXML private TitledPane panelCarpa;
    @FXML private TextField txtCapacidad;
    @FXML private ComboBox<String> cmbEstacion;
    @FXML private TitledPane panelMochila;
    @FXML private TextField txtLitros;
    @FXML private ComboBox<String> cmbUso;
    @FXML private TitledPane panelBicicleta;
    @FXML private TextField txtRodado;
    @FXML private ComboBox<String> cmbSuspension;

    @FXML private ImageView imgPrevia;

    private EquipoRepository repositorio;
    private Equipo equipoEditado;      // null cuando se está registrando uno nuevo
    private byte[] imagenSeleccionada; // bytes de la imagen elegida (se guardan en la base de datos)

    /** Estado inicial del formulario: solo se habilitan los datos del tipo elegido. */
    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll(Equipo.TIPOS);
        cmbEstacion.getItems().addAll(Carpa.ESTACIONES);
        cmbUso.getItems().addAll(Mochila.USOS);
        cmbSuspension.getItems().addAll(Bicicleta.SUSPENSIONES);

        habilitarPanelDelTipo(null);
        cmbTipo.valueProperty().addListener((observable, anterior, nuevo) -> habilitarPanelDelTipo(nuevo));

        habilitarClienteNuevo(false);
        chkClienteNuevo.selectedProperty().addListener((observable, anterior, nuevo) -> habilitarClienteNuevo(nuevo));
    }

    /** Recibe el Repository desde la vista principal y carga la lista de clientes. */
    public void setRepositorio(EquipoRepository repositorio) {
        this.repositorio = repositorio;
        cmbCliente.getItems().setAll(repositorio.getClientes());
    }

    /** Recibe el equipo a editar (o null para uno nuevo) y carga sus datos en el formulario. */
    public void setEquipo(Equipo equipo) {
        this.equipoEditado = equipo;
        if (equipo == null) {
            lblTitulo.setText("Registrar equipo");
            return;
        }
        lblTitulo.setText("Editar equipo");
        txtCodigo.setText(equipo.getCodigo());
        txtCodigo.setDisable(true);   // el código no se puede modificar
        cmbTipo.setValue(equipo.getTipo());
        cmbTipo.setDisable(true);     // el tipo tampoco (va ligado al código)
        txtMarca.setText(equipo.getMarca());
        txtDias.setText(String.valueOf(equipo.getDiasArriendo()));
        cmbCliente.setValue(equipo.getCliente());

        if (equipo instanceof Carpa) {
            Carpa carpa = (Carpa) equipo;
            txtCapacidad.setText(String.valueOf(carpa.getCapacidadPersonas()));
            cmbEstacion.setValue(carpa.getEstacion());
        } else if (equipo instanceof Mochila) {
            Mochila mochila = (Mochila) equipo;
            txtLitros.setText(String.valueOf(mochila.getLitros()));
            cmbUso.setValue(mochila.getUso());
        } else if (equipo instanceof Bicicleta) {
            Bicicleta bicicleta = (Bicicleta) equipo;
            txtRodado.setText(String.valueOf(bicicleta.getRodado()));
            cmbSuspension.setValue(bicicleta.getSuspension());
        }
        imagenSeleccionada = equipo.getImagen();
        imgPrevia.setImage(new Image(new ByteArrayInputStream(imagenSeleccionada)));
    }

    // ------------------------------------------------------------------
    // Habilitar / deshabilitar campos
    // ------------------------------------------------------------------
    private void habilitarPanelDelTipo(String tipo) {
        panelCarpa.setDisable(!"Carpa".equals(tipo));
        panelMochila.setDisable(!"Mochila".equals(tipo));
        panelBicicleta.setDisable(!"Bicicleta".equals(tipo));
    }

    private void habilitarClienteNuevo(boolean esNuevo) {
        cmbCliente.setDisable(esNuevo);
        txtRut.setDisable(!esNuevo);
        txtNombre.setDisable(!esNuevo);
        txtTelefono.setDisable(!esNuevo);
    }

    // ------------------------------------------------------------------
    // Eventos de los botones
    // ------------------------------------------------------------------
    @FXML
    private void onSeleccionarImagen() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Seleccionar imagen del equipo");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imágenes (png, jpg, jpeg)", "*.png", "*.jpg", "*.jpeg"));
        File archivo = selector.showOpenDialog(txtCodigo.getScene().getWindow());
        if (archivo == null) {
            return; // el usuario canceló
        }
        try {
            byte[] bytes = Files.readAllBytes(archivo.toPath());
            Validador.validarImagen(bytes);
            Image imagen = new Image(new ByteArrayInputStream(bytes));
            if (imagen.isError()) {
                throw new ValidacionException("El archivo seleccionado no es una imagen válida.");
            }
            imagenSeleccionada = bytes;
            imgPrevia.setImage(imagen);
        } catch (IOException e) {
            Mensajes.error("No se pudo leer el archivo: " + e.getMessage());
        } catch (ValidacionException e) {
            Mensajes.error(e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            Cliente cliente = obtenerCliente();
            Equipo equipo = construirEquipo(cliente); // aquí se validan todos los datos del equipo

            if (chkClienteNuevo.isSelected()) {
                repositorio.registrarCliente(cliente);
                // Si luego falla el guardado, el cliente ya existe: pasa a la lista para no repetirlo
                cmbCliente.getItems().add(cliente);
                cmbCliente.setValue(cliente);
                chkClienteNuevo.setSelected(false);
            }
            if (equipoEditado == null) {
                repositorio.agregar(equipo);
            } else {
                repositorio.actualizar(equipo);
            }
            cerrar();
        } catch (ValidacionException | DatosException e) {
            Mensajes.error(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    // ------------------------------------------------------------------
    // Construcción de objetos a partir de lo escrito en el formulario
    // ------------------------------------------------------------------
    private Cliente obtenerCliente() throws ValidacionException {
        if (chkClienteNuevo.isSelected()) {
            return new Cliente(txtRut.getText().trim(), txtNombre.getText(), txtTelefono.getText().trim());
        }
        Cliente seleccionado = cmbCliente.getValue();
        if (seleccionado == null) {
            throw new ValidacionException("Seleccione un cliente o registre uno nuevo.");
        }
        return seleccionado;
    }

    /** Crea una Carpa, Mochila o Bicicleta según el tipo elegido (valida cada dato al crearla). */
    private Equipo construirEquipo(Cliente cliente) throws ValidacionException {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Seleccione el tipo de equipo.");
        }
        String codigo = txtCodigo.getText().trim().toUpperCase();
        String marca = txtMarca.getText();
        int dias = Validador.convertirEntero(txtDias.getText(), "Días de arriendo");
        Estado estado = (equipoEditado == null) ? Estado.primero() : equipoEditado.getEstado();

        switch (tipo) {
            case "Carpa":
                int capacidad = Validador.convertirEntero(txtCapacidad.getText(), "Capacidad (personas)");
                return new Carpa(codigo, marca, dias, estado, cliente, imagenSeleccionada,
                        capacidad, cmbEstacion.getValue());
            case "Mochila":
                int litros = Validador.convertirEntero(txtLitros.getText(), "Litros");
                return new Mochila(codigo, marca, dias, estado, cliente, imagenSeleccionada,
                        litros, cmbUso.getValue());
            default:
                int rodado = Validador.convertirEntero(txtRodado.getText(), "Rodado (pulgadas)");
                return new Bicicleta(codigo, marca, dias, estado, cliente, imagenSeleccionada,
                        rodado, cmbSuspension.getValue());
        }
    }
}
