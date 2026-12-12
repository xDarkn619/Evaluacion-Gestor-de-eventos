package cl.duoc.centroeventos.controller;

import cl.duoc.centroeventos.dao.PersistenciaException;
import cl.duoc.centroeventos.model.Espacio;
import cl.duoc.centroeventos.model.Evento;
import cl.duoc.centroeventos.model.FiestaComercial;
import cl.duoc.centroeventos.model.Matrimonio;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Collectors;


/** Vista con la tabla de eventos registrados (consulta, edición y eliminación). */
public class ListadoController {

    private static final String TODOS = "Todos los tipos";
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter FMT_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final ContextoApp ctx = ContextoApp.get();

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private Label lblTotales;

    @FXML private TableView<Evento> tabla;
    @FXML private TableColumn<Evento, Integer> colId;
    @FXML private TableColumn<Evento, String> colTipo;
    @FXML private TableColumn<Evento, String> colCliente;
    @FXML private TableColumn<Evento, LocalDate> colFecha;
    @FXML private TableColumn<Evento, String> colHorario;
    @FXML private TableColumn<Evento, Integer> colInvitados;
    @FXML private TableColumn<Evento, String> colEspacios;
    @FXML private TableColumn<Evento, Long> colCobro;

    private FilteredList<Evento> filtrados;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente()));
        colFecha.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getFecha()));
        colHorario.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getHoraInicio().format(FMT_HORA) + " – "
                        + c.getValue().getHoraFin().format(FMT_HORA)));
        colInvitados.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getInvitados()));
        colEspacios.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEspacios().stream()
                        .map(Espacio::getNombre)
                        .collect(Collectors.joining(", "))));
        colCobro.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().calcularCobro()));

        // La fecha y el cobro se ordenan por su valor real, pero se muestran formateados
        formatear(colFecha, fecha -> fecha.format(FMT_FECHA));
        formatear(colCobro, this::formatearMonto);
        colCobro.setStyle("-fx-alignment: CENTER-RIGHT;");

        cbFiltroTipo.setItems(FXCollections.observableArrayList(TODOS, Matrimonio.TIPO, FiestaComercial.TIPO));
        cbFiltroTipo.setValue(TODOS);

        filtrados = new FilteredList<>(ctx.getEventos(), e -> true);
        SortedList<Evento> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);
        tabla.setPlaceholder(new Label("No hay eventos para mostrar."));

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        filtrados.addListener((ListChangeListener<Evento>) cambio -> actualizarTotales());

        // Doble clic sobre una fila = editar
        tabla.setRowFactory(tv -> {
            TableRow<Evento> fila = new TableRow<>();
            fila.setOnMouseClicked(evento -> {
                if (evento.getClickCount() == 2 && !fila.isEmpty()) {
                    onEditar();
                }
            });
            return fila;
        });

        aplicarFiltro();
        actualizarTotales();
    }

    @FXML
    private void onNuevo() {
        ctx.setEventoEnEdicion(null);
        ctx.navegar(Vista.REGISTRO);
    }

    @FXML
    private void onEditar() {
        Evento seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            ctx.mostrarError("Selecciona un evento de la tabla para editar.");
            return;
        }
        ctx.setEventoEnEdicion(null);          // fuerza a recargar el formulario aunque sea el mismo evento
        ctx.setEventoEnEdicion(seleccionado);
        ctx.navegar(Vista.REGISTRO);
        ctx.mostrarInfo("Editando " + describir(seleccionado)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onEliminar() {
        Evento seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            ctx.mostrarError("Selecciona un evento de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar " + describir(seleccionado) + "? Esta acción no se puede deshacer.",
                ButtonType.OK, ButtonType.CANCEL);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.initOwner(tabla.getScene().getWindow());
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            ctx.eliminar(seleccionado.getId());
            Evento enEdicion = ctx.getEventoEnEdicion();
            if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                ctx.setEventoEnEdicion(null);
            }
            ctx.mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            ctx.mostrarError(e.getMessage());
        }
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cbFiltroTipo.getValue();
        filtrados.setPredicate(e ->
                (tipo == null || TODOS.equals(tipo) || e.getTipo().equals(tipo))
                        && (texto.isEmpty() || e.getCliente().toLowerCase().contains(texto)));
    }

    private void actualizarTotales() {
        long total = filtrados.stream().mapToLong(Evento::calcularCobro).sum();
        lblTotales.setText(filtrados.size() + " evento(s)  ·  Total cobrable: " + formatearMonto(total));
    }

    private <T> void formatear(TableColumn<Evento, T> columna, Function<T, String> formato) {
        columna.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(T item, boolean vacio) {
                super.updateItem(item, vacio);
                setText(vacio || item == null ? null : formato.apply(item));
            }
        });
    }

    private String describir(Evento evento) {
        return evento.getTipo() + " de " + evento.getCliente();
    }

    private String formatearMonto(long monto) {
        return String.format(LOCALE_CL, "$%,d", monto);
    }
}
