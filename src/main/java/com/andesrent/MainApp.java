package com.andesrent;

import com.andesrent.controller.MainController;
import com.andesrent.dao.ClienteDAOSQLite;
import com.andesrent.dao.EquipoDAOSQLite;
import com.andesrent.exception.DatosException;
import com.andesrent.repository.EquipoRepository;
import com.andesrent.util.Estilos;
import com.andesrent.util.Mensajes;
import java.io.IOException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Clase principal: arma el Repository, carga los datos y muestra la vista principal. */
public class MainApp extends Application {

    @Override
    public void start(Stage ventana) throws IOException {
        // Se crea el Repository entregándole las implementaciones SQLite de los DAO
        EquipoRepository repositorio = new EquipoRepository(new EquipoDAOSQLite(), new ClienteDAOSQLite());
        try {
            repositorio.cargarDatos();
        } catch (DatosException e) {
            Mensajes.error(e.getMessage());
            Platform.exit();
            return;
        }

        FXMLLoader cargador = new FXMLLoader(getClass().getResource("/com/andesrent/view/MainView.fxml"));
        Parent raiz = cargador.load();
        MainController controlador = cargador.getController();
        controlador.setRepositorio(repositorio);

        Scene escena = new Scene(raiz, 1150, 680);
        Estilos.aplicar(escena);
        ventana.setTitle("AndesRent - Arriendo de equipos de montaña");
        ventana.setMinWidth(900);
        ventana.setMinHeight(560);
        ventana.setScene(escena);
        ventana.show();
    }
}
