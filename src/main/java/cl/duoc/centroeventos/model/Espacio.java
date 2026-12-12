package cl.duoc.centroeventos.model;

import java.util.List;


public class Espacio {

    public static final Espacio SALON = new Espacio(1, "Salón", 0);               // principal, incluido en la tarifa base
    public static final Espacio PIRCA = new Espacio(2, "La Pirca", 250_000);      // ceremonias de matrimonio
    public static final Espacio TERRAZA_ESTE = new Espacio(3, "Terraza Este", 300_000); // mayor explanada


    public static final List<Espacio> TODOS = List.of(SALON, PIRCA, TERRAZA_ESTE);

    private final int id;
    private final String nombre;
    private final long recargo;

    public Espacio(int id, String nombre, long recargo) {
        this.id = id;
        this.nombre = nombre;
        this.recargo = recargo;
    }

    public static Espacio porId(int id) {
        for (Espacio espacio : TODOS) {
            if (espacio.id == id) {
                return espacio;
            }
        }
        throw new IllegalArgumentException("Espacio desconocido: " + id);
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public long getRecargo() { return recargo; }

    @Override
    public String toString() {
        return nombre;
    }
}
