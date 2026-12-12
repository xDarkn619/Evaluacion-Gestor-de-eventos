package cl.duoc.centroeventos.controller;

/** Las tres vistas de la aplicación y el archivo FXML de cada una. */
public enum Vista {

    REGISTRO("Registrar evento", "registro-view.fxml"),
    LISTADO("Eventos", "listado-view.fxml"),
    RESUMEN("Resumen de cobros", "resumen-view.fxml");

    private final String titulo;
    private final String archivo;

    Vista(String titulo, String archivo) {
        this.titulo = titulo;
        this.archivo = archivo;
    }

    public String getTitulo() { return titulo; }
    public String getArchivo() { return archivo; }
}
