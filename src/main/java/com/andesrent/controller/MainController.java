package com.andesrent.controller;

import com.andesrent.exception.DatosException;
import com.andesrent.exception.ValidacionException;
import com.andesrent.model.Equipo;
import com.andesrent.model.Estado;
import com.andesrent.model.Inspeccionable;
import com.andesrent.repository.EquipoRepository;
import com.andesrent.util.Estilos;
import com.andesrent.util.Mensajes;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Controlador de la vista principal (MainView.fxml).
 * Recibe los eventos del usuario, le pide el trabajo al Repository y actualiza la pantalla.
 */
public class MainController {

    private static final NumberFormat FORMATO_PESOS = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    // Componentes de la vista (se vinculan por su fx:id)
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAvanzar;
    @FXML private TableView<Equipo> tablaEquipos;
    @FXML private TableColumn<Equipo, String> colCodigo;
    @FXML private TableColumn<Equipo, String> colTipo;
    @FXML private TableColumn<Equipo, String> colCliente;
    @FXML private TableColumn<Equipo, String> colEstado;
    @FXML private TableColumn<Equipo, String> colValor;
    @FXML private ImageView imgEquipo;
    @FXML private Label lblDetalle;
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;

    private EquipoRepository repositorio;
    // Colección observable: la tabla se redibuja sola cuando cambia su contenido
    private final ObservableList<Equipo> equiposVisibles = FXCollections.observableArrayList();

    /** Se ejecuta automáticamente al cargar el FXML: deja la vista en su estado inicial. */
    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFilasPorEstado();

        cmbTipo.getItems().add("Todos");
        cmbTipo.getItems().addAll(Equipo.TIPOS);
        cmbTipo.setValue("Todos");

        // Filtros en tiempo real: se ejecutan cada vez que cambia el texto o el tipo
        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> filtrarTabla());
        cmbTipo.valueProperty().addListener((observable, anterior, nuevo) -> filtrarTabla());

        // Cada vez que el usuario selecciona otra fila se actualiza el panel de detalle
        tablaEquipos.getSelectionModel().selectedItemProperty()
                .addListener((observable, anterior, seleccionado) -> mostrarDetalle(seleccionado));

        tablaEquipos.setItems(equiposVisibles);
        mostrarDetalle(null);
    }

    /** El Repository lo entrega MainApp después de cargar la vista. */
    public void setRepositorio(EquipoRepository repositorio) {
        this.repositorio = repositorio;
        actualizarVista();
    }

    // ------------------------------------------------------------------
    // Configuración de la tabla
    // ------------------------------------------------------------------
    private void configurarColumnas() {
        colCodigo.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getCodigo()));
        colTipo.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getTipo()));
        colCliente.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getCliente().getNombre()));
        colEstado.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getEstado().getTexto()));
        colValor.setCellValueFactory(datos ->
                new SimpleStringProperty(FORMATO_PESOS.format(datos.getValue().calcularValor())));
    }

    /** Cada fila recibe una clase CSS según el estado del equipo (colores distintos). */
    private void configurarFilasPorEstado() {
        tablaEquipos.setRowFactory(tabla -> new TableRow<Equipo>() {
            @Override
            protected void updateItem(Equipo equipo, boolean vacia) {
                super.updateItem(equipo, vacia);
                getStyleClass().removeAll("fila-reservado", "fila-en-arriendo", "fila-devuelto");
                if (!vacia && equipo != null) {
                    getStyleClass().add(claseCssDelEstado(equipo.getEstado()));
                }
            }
        });
    }

    private String claseCssDelEstado(Estado estado) {
        switch (estado) {
            case RESERVADO:
                return "fila-reservado";
            case EN_ARRIENDO:
                return "fila-en-arriendo";
            default:
                return "fila-devuelto";
        }
    }

    // ------------------------------------------------------------------
    // Actualización de la pantalla
    // ------------------------------------------------------------------
    private void filtrarTabla() {
        if (repositorio == null) {
            return;
        }
        equiposVisibles.setAll(repositorio.buscar(txtBuscar.getText(), cmbTipo.getValue()));
        tablaEquipos.refresh();
    }

    /** Vuelve a llenar la tabla y recalcula los indicadores. Se llama tras cada operación. */
    private void actualizarVista() {
        filtrarTabla();
        lblCantidad.setText("Equipos registrados: " + repositorio.cantidadTotal());
        lblTotal.setText("Valor total de arriendos: " + FORMATO_PESOS.format(repositorio.valorTotal()));
    }

    private void mostrarDetalle(Equipo equipo) {
        boolean haySeleccion = equipo != null;
        btnEditar.setDisable(!haySeleccion || !equipo.puedeModificarse());
        btnEliminar.setDisable(!haySeleccion || !equipo.puedeModificarse());
        btnAvanzar.setDisable(!haySeleccion || equipo.getEstado().esUltimo());

        if (!haySeleccion) {
            imgEquipo.setImage(null);
            lblDetalle.setText("Seleccione un equipo de la tabla para ver su detalle.");
            return;
        }
        imgEquipo.setImage(new Image(new ByteArrayInputStream(equipo.getImagen())));
        StringBuilder texto = new StringBuilder();
        texto.append(equipo.getTipo()).append(" ").append(equipo.getMarca()).append("\n");
        texto.append(equipo.getDetalle()).append("\n");
        texto.append("Días de arriendo: ").append(equipo.getDiasArriendo()).append("\n");
        texto.append("Cliente: ").append(equipo.getCliente().getNombre()).append("\n");
        texto.append("Teléfono: ").append(equipo.getCliente().getTelefono());
        if (equipo instanceof Inspeccionable) {
            texto.append("\n\nAl devolver: ").append(((Inspeccionable) equipo).obtenerChecklist());
        }
        lblDetalle.setText(texto.toString());
    }

    // ------------------------------------------------------------------
    // Eventos de los botones (se vinculan con onAction en el FXML)
    // ------------------------------------------------------------------
    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            abrirFormulario(seleccionado);
        }
    }

    @FXML
    private void onEliminar() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        if (Mensajes.confirmar("¿Desea eliminar el equipo " + seleccionado.getCodigo() + "?")) {
            try {
                repositorio.eliminar(seleccionado);
                actualizarVista();
            } catch (ValidacionException | DatosException e) {
                Mensajes.error(e.getMessage());
            }
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        String siguiente = seleccionado.getEstado().siguiente().getTexto();
        if (Mensajes.confirmar("¿Pasar el equipo " + seleccionado.getCodigo() + " al estado \""
                + siguiente + "\"? No se podrá volver atrás.")) {
            try {
                repositorio.avanzarEstado(seleccionado);
                actualizarVista();
                tablaEquipos.getSelectionModel().select(seleccionado);
            } catch (ValidacionException | DatosException e) {
                Mensajes.error(e.getMessage());
            }
        }
    }

    /** Abre la vista secundaria (formulario). Con equipo = null registra uno nuevo; si no, lo edita. */
    private void abrirFormulario(Equipo equipo) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/com/andesrent/view/EquipoForm.fxml"));
            Parent raiz = cargador.load();

            // Se transfieren los datos al controlador del formulario
            EquipoFormController formulario = cargador.getController();
            formulario.setRepositorio(repositorio);
            formulario.setEquipo(equipo);

            Stage ventana = new Stage();
            ventana.setTitle(equipo == null ? "Registrar equipo" : "Editar equipo " + equipo.getCodigo());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaEquipos.getScene().getWindow());
            Scene escena = new Scene(raiz);
            Estilos.aplicar(escena);
            ventana.setScene(escena);
            ventana.showAndWait(); // espera a que se cierre el formulario

            actualizarVista();
        } catch (IOException e) {
            Mensajes.error("No se pudo abrir el formulario: " + e.getMessage());
        }
    }
}