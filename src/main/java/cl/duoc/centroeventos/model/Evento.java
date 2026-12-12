package cl.duoc.centroeventos.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;


public abstract class Evento implements Cobrable {

    private int id;
    private String cliente;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private int invitados;
    private List<Espacio> espacios;

    protected Evento(String cliente, LocalDate fecha, LocalTime horaInicio,
                     LocalTime horaFin, int invitados, List<Espacio> espacios) {
        setCliente(cliente);
        setFecha(fecha);
        setHorario(horaInicio, horaFin);
        setInvitados(invitados);
        setEspacios(espacios);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        if (cliente == null || cliente.isBlank()) {
            throw new IllegalArgumentException("El cliente no puede estar vacío.");
        }
        this.cliente = cliente.trim();
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha del evento es obligatoria.");
        }
        this.fecha = fecha;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public void setHorario(LocalTime horaInicio, LocalTime horaFin) {
        if (horaInicio == null || horaFin == null) {
            throw new IllegalArgumentException("La hora de inicio y la de término son obligatorias.");
        }
        if (horaInicio.equals(horaFin)) {
            throw new IllegalArgumentException("La hora de término debe ser distinta de la de inicio.");
        }
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    public int getInvitados() {
        return invitados;
    }

    public void setInvitados(int invitados) {
        if (invitados <= 0) {
            throw new IllegalArgumentException("La cantidad de invitados debe ser mayor que cero.");
        }
        this.invitados = invitados;
    }

    public List<Espacio> getEspacios() {
        return new ArrayList<>(espacios);
    }

    public void setEspacios(List<Espacio> espacios) {
        if (espacios == null || espacios.isEmpty()) {
            throw new IllegalArgumentException("El evento debe usar al menos un espacio.");
        }
        this.espacios = new ArrayList<>(new LinkedHashSet<>(espacios));
    }

    public abstract String getTipo();

    protected abstract long getTarifaBase();

    protected long getRecargos() {
        return 0;
    }

    @Override
    public long calcularCobro() {
        long cobroEspacios = espacios.stream().mapToLong(Espacio::getRecargo).sum();
        return getTarifaBase() + cobroEspacios + getRecargos();
    }
}
