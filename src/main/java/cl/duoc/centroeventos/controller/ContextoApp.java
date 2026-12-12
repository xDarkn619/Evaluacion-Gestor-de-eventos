package cl.duoc.centroeventos.controller;

import cl.duoc.centroeventos.dao.EventoDAO;
import cl.duoc.centroeventos.dao.EventoDAOMySQL;
import cl.duoc.centroeventos.dao.PersistenciaException;
import cl.duoc.centroeventos.model.Evento;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;

import java.util.function.Consumer;

/**
 * Estado compartido entre las tres vistas: acceso a datos, la lista de eventos,
 * el evento que se está editando, la navegación y la barra de mensajes.
 */
public final class ContextoApp {

    private static final ContextoApp INSTANCIA = new ContextoApp();

    public static ContextoApp get() {
        return INSTANCIA;
    }

    private final EventoDAO dao = new EventoDAOMySQL();
    private final ObservableList<Evento> eventos = FXCollections.observableArrayList();
    private final ObjectProperty<Evento> eventoEnEdicion = new SimpleObjectProperty<>();

    private Consumer<Vista> navegador = vista -> { };
    private Label barraMensajes;

    private ContextoApp() { }

    // ---------- datos ----------

    public ObservableList<Evento> getEventos() {
        return eventos;
    }

    public void recargar() throws PersistenciaException {
        try {
            eventos.setAll(dao.obtenerTodos());
        } catch (PersistenciaException e) {
            eventos.clear();
            throw e;
        }
    }

    public void insertar(Evento evento) throws PersistenciaException {
        dao.insertar(evento);
        recargar();
    }

    public void actualizar(Evento evento) throws PersistenciaException {
        dao.actualizar(evento);
        recargar();
    }

    public void eliminar(int id) throws PersistenciaException {
        dao.eliminar(id);
        recargar();
    }

    // ---------- edición ----------

    public ObjectProperty<Evento> eventoEnEdicionProperty() {
        return eventoEnEdicion;
    }

    public Evento getEventoEnEdicion() {
        return eventoEnEdicion.get();
    }

    public void setEventoEnEdicion(Evento evento) {
        eventoEnEdicion.set(evento);
    }

    // ---------- navegación ----------

    public void setNavegador(Consumer<Vista> navegador) {
        this.navegador = navegador;
    }

    public void navegar(Vista vista) {
        navegador.accept(vista);
    }

    // ---------- mensajes ----------

    public void setBarraMensajes(Label barra) {
        this.barraMensajes = barra;
    }

    public void limpiarMensaje() {
        if (barraMensajes != null) {
            barraMensajes.setText("");
            barraMensajes.setStyle("");
        }
    }

    public void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    public void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#f1eef8", "#b9a9d9", "#3a2a5c");
    }

    public void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        if (barraMensajes == null) {
            return;
        }
        barraMensajes.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        barraMensajes.setText(mensaje);
    }
}
