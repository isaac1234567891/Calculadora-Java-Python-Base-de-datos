package modelo;

public class CatalogoFuncion {
    private int idFuncion;
    private String nombre;
    private String sintaxis;
    private String descripcion;
    private String tipoOperacion;

    public CatalogoFuncion() {}

    public CatalogoFuncion(int idFuncion, String nombre, String sintaxis, String descripcion, String tipoOperacion) {
        this.idFuncion = idFuncion;
        this.nombre = nombre;
        this.sintaxis = sintaxis;
        this.descripcion = descripcion;
        this.tipoOperacion = tipoOperacion;
    }

    public int veridFuncion() {
        return idFuncion;
    }

    public String vernombre() {
        return nombre;
    }

    public int getIdFuncion() { return idFuncion; }
    public void setIdFuncion(int idFuncion) { this.idFuncion = idFuncion; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getSintaxis() { return sintaxis; }
    public void setSintaxis(String sintaxis) { this.sintaxis = sintaxis; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getTipoOperacion() { return tipoOperacion; }
    public void setTipoOperacion(String tipoOperacion) { this.tipoOperacion = tipoOperacion; }

    @Override
    public String toString() {
        return nombre + " (" + tipoOperacion + ") - " + sintaxis;
    }
}
