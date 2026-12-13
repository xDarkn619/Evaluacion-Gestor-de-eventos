package cl.duoc.centroeventos.controller;

import cl.duoc.centroeventos.model.Espacio;
import cl.duoc.centroeventos.model.Evento;
import cl.duoc.centroeventos.model.FiestaComercial;
import cl.duoc.centroeventos.model.Matrimonio;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;


/** Vista de resumen: totales cobrables, desglose por tipo y por espacio, y próximos eventos. */
public class ResumenController {

    public record FilaTipo(String tipo, long cantidad, long total) { }

    public record FilaEspacio(String espacio, long usos, long recargos) { }

    private static final int MAX_PROXIMOS = 5;
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final ContextoApp ctx = ContextoApp.get();

    @FXML private Label lblTotalEventos;
    @FXML private Label lblTotalCobrable;
    @FXML private Label lblPromedio;
    @FXML private Label lblInvitados;

    @FXML private TableView<FilaTipo> tablaTipos;
    @FXML private TableColumn<FilaTipo, String> colTipoNombre;
    @FXML private TableColumn<FilaTipo, String> colTipoCantidad;
    @FXML private TableColumn<FilaTipo, String> colTipoTotal;

    @FXML private TableView<FilaEspacio> tablaEspacios;
    @FXML private TableColumn<FilaEspacio, String> colEspNombre;
    @FXML private TableColumn<FilaEspacio, String> colEspUsos;
    @FXML private TableColumn<FilaEspacio, String> colEspRecargos;

    @FXML private TableView<Evento> tablaProximos;
    @FXML private TableColumn<Evento, String> colProxFecha;
    @FXML private TableColumn<Evento, String> colProxCliente;
    @FXML private TableColumn<Evento, String> colProxTipo;
    @FXML private TableColumn<Evento, String> colProxCobro;

    @FXML
    private void initialize() {
        colTipoNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().tipo()));
        colTipoCantidad.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().cantidad())));
        colTipoTotal.setCellValueFactory(c -> new SimpleStringProperty(formatearMonto(c.getValue().total())));

        colEspNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().espacio()));
        colEspUsos.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().usos())));
        colEspRecargos.setCellValueFactory(c -> new SimpleStringProperty(formatearMonto(c.getValue().recargos())));

        colProxFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFecha().format(FMT_FECHA)));
        colProxCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente()));
        colProxTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colProxCobro.setCellValueFactory(c -> new SimpleStringProperty(formatearMonto(c.getValue().calcularCobro())));

        tablaProximos.setPlaceholder(new Label("No hay eventos próximos."));

        // Se recalcula solo cada vez que cambia la lista de eventos
        ctx.getEventos().addListener((ListChangeListener<Evento>) cambio -> calcular());
        calcular();
    }

    private void calcular() {
        List<Evento> eventos = ctx.getEventos();

        long total = eventos.stream().mapToLong(Evento::calcularCobro).sum();
        long invitados = eventos.stream().mapToLong(Evento::getInvitados).sum();

        lblTotalEventos.setText(String.valueOf(eventos.size()));
        lblTotalCobrable.setText(formatearMonto(total));
        lblPromedio.setText(eventos.isEmpty()
                ? "—" : formatearMonto(Math.round((double) total / eventos.size())));
        lblInvitados.setText(String.valueOf(invitados));

        // Por tipo de evento
        List<FilaTipo> porTipo = new ArrayList<>();
        for (String tipo : List.of(Matrimonio.TIPO, FiestaComercial.TIPO)) {
            List<Evento> delTipo = eventos.stream().filter(e -> e.getTipo().equals(tipo)).toList();
            porTipo.add(new FilaTipo(tipo, delTipo.size(),
                    delTipo.stream().mapToLong(Evento::calcularCobro).sum()));
        }
        tablaTipos.setItems(FXCollections.observableArrayList(porTipo));

        // Por espacio
        List<FilaEspacio> porEspacio = new ArrayList<>();
        for (Espacio espacio : Espacio.TODOS) {
            long usos = eventos.stream().filter(e -> e.getEspacios().contains(espacio)).count();
            porEspacio.add(new FilaEspacio(espacio.getNombre(), usos, usos * espacio.getRecargo()));
        }
        tablaEspacios.setItems(FXCollections.observableArrayList(porEspacio));

        // Próximos eventos (desde hoy)
        LocalDate hoy = LocalDate.now();
        List<Evento> proximos = eventos.stream()
                .filter(e -> !e.getFecha().isBefore(hoy))
                .sorted(Comparator.comparing(Evento::getFecha).thenComparing(Evento::getHoraInicio))
                .limit(MAX_PROXIMOS)
                .toList();
        tablaProximos.setItems(FXCollections.observableArrayList(proximos));
    }

    private String formatearMonto(long monto) {
        return String.format(LOCALE_CL, "$%,d", monto);
    }
}
