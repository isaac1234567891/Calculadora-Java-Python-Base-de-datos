package modelo;

import java.sql.Timestamp;

public class Grafico {
    private int idGrafico;
    private int idOperacion;
    private String rutaArchivo;
    private Timestamp fechaCreacion;

    public Grafico() {}

    public Grafico(int idGrafico, int idOperacion, String rutaArchivo, Timestamp fechaCreacion) {
        this.idGrafico = idGrafico;
        this.idOperacion = idOperacion;
        this.rutaArchivo = rutaArchivo;
        this.fechaCreacion = fechaCreacion;
    }

    public int veridGrafico() {
        return idGrafico;
    }

    public String verRutaArchivo() {
        return rutaArchivo;
    }

    public int getIdGrafico() { return idGrafico; }
    public void setIdGrafico(int idGrafico) { this.idGrafico = idGrafico; }
    public int getIdOperacion() { return idOperacion; }
    public void setIdOperacion(int idOperacion) { this.idOperacion = idOperacion; }
    public String getRutaArchivo() { return rutaArchivo; }
    public void setRutaArchivo(String rutaArchivo) { this.rutaArchivo = rutaArchivo; }
    public Timestamp getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Timestamp fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
