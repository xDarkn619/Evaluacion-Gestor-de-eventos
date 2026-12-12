package cl.duoc.centroeventos.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;


public class FiestaComercial extends Evento {

    public static final String TIPO = "Fiesta Comercial";
    private static final long TARIFA_BASE = 700_000;
    private static final long RECARGO_DJ = 150_000;

    private boolean incluyeDj;

    public FiestaComercial(String cliente, LocalDate fecha, LocalTime horaInicio,
                           LocalTime horaFin, int invitados, List<Espacio> espacios,
                           boolean incluyeDj) {
        super(cliente, fecha, horaInicio, horaFin, invitados, espacios);
        this.incluyeDj = incluyeDj;
    }

    public boolean isIncluyeDj() {
        return incluyeDj;
    }

    public void setIncluyeDj(boolean incluyeDj) {
        this.incluyeDj = incluyeDj;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    protected long getTarifaBase() {
        return TARIFA_BASE;
    }

    @Override
    protected long getRecargos() {
        return incluyeDj ? RECARGO_DJ : 0;
    }
}
