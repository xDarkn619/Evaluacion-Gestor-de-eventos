package cl.duoc.centroeventos.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;


public class Matrimonio extends Evento {

    public static final String TIPO = "Matrimonio";
    private static final long TARIFA_BASE = 1_500_000;

    public Matrimonio(String cliente, LocalDate fecha, LocalTime horaInicio,
                      LocalTime horaFin, int invitados, List<Espacio> espacios) {
        super(cliente, fecha, horaInicio, horaFin, invitados, espacios);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    protected long getTarifaBase() {
        return TARIFA_BASE;
    }
}
