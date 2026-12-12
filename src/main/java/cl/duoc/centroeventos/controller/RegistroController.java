package cl.duoc.centroeventos.controller;

import cl.duoc.centroeventos.dao.PersistenciaException;
import cl.duoc.centroeventos.model.Espacio;
import cl.duoc.centroeventos.model.Evento;
import cl.duoc.centroeventos.model.FiestaComercial;
import cl.duoc.centroeventos.model.Matrimonio;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


/** Vista de ingreso y edición de un evento. */
public class RegistroController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter FMT_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final ContextoApp ctx = ContextoApp.get();

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCliente;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<String> cbHoraInicio;
    @FXML private ComboBox<String> cbHoraFin;
    @FXML private TextField txtInvitados;
    @FXML private VBox boxEspacios;
    @FXML private CheckBox chkIncluyeDj;
    @FXML private Label lblCobroEstimado;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    private final Map<Espacio, CheckBox> chkEspacios = new LinkedHashMap<>();

    /** Evento que se está editando (null = evento nuevo). */
    private Evento enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Matrimonio.TIPO, FiestaComercial.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> {
            actualizarCamposPorTipo();
            actualizarCobroEstimado();
        });

        // Horas en tramos de 30 minutos (00:00 a 23:30); un evento puede terminar pasada la medianoche
        List<String> horas = new ArrayList<>();
        for (LocalTime hora = LocalTime.MIDNIGHT; ; hora = hora.plusMinutes(30)) {
            horas.add(hora.format(FMT_HORA));
            if (hora.equals(LocalTime.of(23, 30))) {
                break;
            }
        }
        cbHoraInicio.setItems(FXCollections.observableArrayList(horas));
        cbHoraFin.setItems(FXCollections.observableArrayList(horas));

        dpFecha.setEditable(false);
        dpFecha.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate fecha) {
                return fecha == null ? "" : fecha.format(FMT_FECHA);
            }

            @Override
            public LocalDate fromString(String texto) {
                return (texto == null || texto.isBlank()) ? null : LocalDate.parse(texto, FMT_FECHA);
            }
        });

        for (Espacio espacio : Espacio.TODOS) {
            String detalle = espacio.getRecargo() > 0
                    ? " (+" + formatearMonto(espacio.getRecargo()) + ")"
                    : " (incluido)";
            CheckBox casilla = new CheckBox(espacio.getNombre() + detalle);
            casilla.selectedProperty().addListener((obs, anterior, actual) -> actualizarCobroEstimado());
            chkEspacios.put(espacio, casilla);
            boxEspacios.getChildren().add(casilla);
        }
        chkIncluyeDj.selectedProperty().addListener((obs, anterior, actual) -> actualizarCobroEstimado());

        // Cuando el listado pide editar un evento (o se cancela/elimina), el formulario reacciona
        ctx.eventoEnEdicionProperty().addListener((obs, anterior, actual) -> {
            if (actual == null) {
                limpiarFormulario();
            } else {
                cargarEnFormulario(actual);
            }
        });

        limpiarFormulario();
    }

    @FXML
    private void onRegistrar() {
        Evento evento;
        try {
            evento = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            ctx.mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                ctx.insertar(evento);
                limpiarFormulario();
                ctx.mostrarExito(describir(evento) + " registrado correctamente.");
            } else {
                evento.setId(enEdicion.getId());
                ctx.actualizar(evento);
                limpiarFormulario();
                ctx.navegar(Vista.LISTADO);
                ctx.mostrarExito(describir(evento) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            ctx.mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        boolean estabaEditando = enEdicion != null;
        limpiarFormulario();
        if (estabaEditando) {
            ctx.navegar(Vista.LISTADO);
            ctx.mostrarInfo("Edición cancelada.");
        }
    }

    // ---------- formulario ----------

    private void cargarEnFormulario(Evento evento) {
        enEdicion = evento;
        cbTipo.setValue(evento.getTipo());
        cbTipo.setDisable(true);
        txtCliente.setText(evento.getCliente());
        dpFecha.setValue(evento.getFecha());
        cbHoraInicio.setValue(evento.getHoraInicio().format(FMT_HORA));
        cbHoraFin.setValue(evento.getHoraFin().format(FMT_HORA));
        txtInvitados.setText(String.valueOf(evento.getInvitados()));
        chkEspacios.forEach((espacio, casilla) ->
                casilla.setSelected(evento.getEspacios().contains(espacio)));
        if (evento instanceof FiestaComercial fiesta) {
            chkIncluyeDj.setSelected(fiesta.isIncluyeDj());
        }
        lblTitulo.setText("Editar evento — " + describir(evento));
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setText("Cancelar edición");
        txtCliente.requestFocus();
        actualizarCobroEstimado();
    }

    private void limpiarFormulario() {
        enEdicion = null;
        ctx.setEventoEnEdicion(null);
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCliente.clear();
        dpFecha.setValue(null);
        cbHoraInicio.setValue(null);
        cbHoraFin.setValue(null);
        txtInvitados.clear();
        chkEspacios.values().forEach(casilla -> casilla.setSelected(false));
        chkIncluyeDj.setSelected(false);
        lblTitulo.setText("Registrar evento");
        btnRegistrar.setText("Registrar");
        btnCancelar.setText("Limpiar formulario");
        actualizarCamposPorTipo();
        actualizarCobroEstimado();
    }

    private Evento crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de evento.");
        }
        String cliente = txtCliente.getText();
        LocalDate fecha = dpFecha.getValue();
        LocalTime horaInicio = leerHora(cbHoraInicio.getValue(), "Selecciona la hora de inicio.");
        LocalTime horaFin = leerHora(cbHoraFin.getValue(), "Selecciona la hora de término.");
        int invitados = leerEntero(txtInvitados.getText(), "Invitados: debe ser un número entero.");
        List<Espacio> espacios = espaciosSeleccionados();

        if (Matrimonio.TIPO.equals(tipo)) {
            return new Matrimonio(cliente, fecha, horaInicio, horaFin, invitados, espacios);
        }
        return new FiestaComercial(cliente, fecha, horaInicio, horaFin, invitados, espacios,
                chkIncluyeDj.isSelected());
    }

    private List<Espacio> espaciosSeleccionados() {
        List<Espacio> espacios = new ArrayList<>();
        chkEspacios.forEach((espacio, casilla) -> {
            if (casilla.isSelected()) {
                espacios.add(espacio);
            }
        });
        return espacios;
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private LocalTime leerHora(String texto, String mensajeError) {
        if (texto == null) {
            throw new IllegalArgumentException(mensajeError);
        }
        return LocalTime.parse(texto);
    }

    private void actualizarCamposPorTipo() {
        boolean esFiesta = FiestaComercial.TIPO.equals(cbTipo.getValue());
        chkIncluyeDj.setDisable(!esFiesta);
        if (!esFiesta) {
            chkIncluyeDj.setSelected(false);
        }
    }

    /** Muestra el cobro según tipo, espacios y DJ, sin esperar a que el resto del formulario esté completo. */
    private void actualizarCobroEstimado() {
        String tipo = cbTipo.getValue();
        List<Espacio> espacios = espaciosSeleccionados();
        if (tipo == null || espacios.isEmpty()) {
            lblCobroEstimado.setText("—");
            return;
        }
        LocalDate fecha = LocalDate.now();
        LocalTime inicio = LocalTime.of(0, 0);
        LocalTime fin = LocalTime.of(1, 0);
        Evento referencia = Matrimonio.TIPO.equals(tipo)
                ? new Matrimonio("-", fecha, inicio, fin, 1, espacios)
                : new FiestaComercial("-", fecha, inicio, fin, 1, espacios, chkIncluyeDj.isSelected());
        lblCobroEstimado.setText(formatearMonto(referencia.calcularCobro()));
    }

    private String describir(Evento evento) {
        return evento.getTipo() + " de " + evento.getCliente();
    }

    private String formatearMonto(long monto) {
        return String.format(LOCALE_CL, "$%,d", monto);
    }
}
