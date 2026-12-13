package cl.duoc.centroeventos;

import cl.duoc.centroeventos.controller.ContextoApp;
import cl.duoc.centroeventos.controller.Vista;
import cl.duoc.centroeventos.dao.PersistenciaException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.util.EnumMap;
import java.util.Map;


public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        ContextoApp ctx = ContextoApp.get();

        // Barra de mensajes compartida (abajo)
        Label lblMensaje = new Label();
        lblMensaje.setWrapText(true);
        lblMensaje.setMaxWidth(Double.MAX_VALUE);
        lblMensaje.managedProperty().bind(lblMensaje.textProperty().isNotEmpty());
        lblMensaje.visibleProperty().bind(lblMensaje.textProperty().isNotEmpty());
        ctx.setBarraMensajes(lblMensaje);

        // Barra de navegación (arriba) + carga de las 3 vistas
        BorderPane raiz = new BorderPane();
        HBox barra = new HBox();
        barra.getStyleClass().add("barra-nav");
        Label titulo = new Label("Centro de Eventos");
        titulo.getStyleClass().add("titulo-app");
        barra.getChildren().add(titulo);

        ToggleGroup grupo = new ToggleGroup();
        Map<Vista, Node> nodos = new EnumMap<>(Vista.class);
        Map<Vista, ToggleButton> botones = new EnumMap<>(Vista.class);

        for (Vista vista : Vista.values()) {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/" + vista.getArchivo()));
            Node nodo = loader.load();
            nodos.put(vista, nodo);

            ToggleButton boton = new ToggleButton(vista.getTitulo());
            boton.getStyleClass().add("boton-nav");
            boton.setToggleGroup(grupo);
            boton.setUserData(vista);
            botones.put(vista, boton);
            barra.getChildren().add(boton);
        }

        grupo.selectedToggleProperty().addListener((obs, anterior, actual) -> {
            if (actual == null) {            // no permitir dejar todas sin seleccionar
                if (anterior != null) {
                    anterior.setSelected(true);
                }
                return;
            }
            ctx.limpiarMensaje();
            raiz.setCenter(nodos.get((Vista) actual.getUserData()));
        });
        ctx.setNavegador(vista -> botones.get(vista).setSelected(true));

        raiz.setTop(barra);
        raiz.setBottom(lblMensaje);
        BorderPane.setMargin(lblMensaje, new Insets(0, 16, 16, 16));

        Scene scene = new Scene(raiz, 1100, 720);
        scene.getStylesheets().add(App.class.getResource("view/centroeventos.css").toExternalForm());

        stage.setTitle("Centro de Eventos");
        stage.setScene(scene);
        stage.show();

        // Vista inicial y carga de datos
        ctx.navegar(Vista.LISTADO);
        try {
            ctx.recargar();
        } catch (PersistenciaException e) {
            ctx.mostrarError("Error al leer la información: " + e.getMessage());
        }
    }
}
