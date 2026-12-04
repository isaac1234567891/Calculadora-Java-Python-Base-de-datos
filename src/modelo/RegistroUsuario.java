package modelo;

import java.sql.Timestamp;

public class RegistroUsuario {
    private int idRegistro;
    private int idUsuario;
    private Timestamp fechaRegistro;
    private String estadoCuenta;
    private String tokenActivado;

    public RegistroUsuario() {}

    public RegistroUsuario(int idRegistro, int idUsuario, Timestamp fechaRegistro, String estadoCuenta, String tokenActivado) {
        this.idRegistro = idRegistro;
        this.idUsuario = idUsuario;
        this.fechaRegistro = fechaRegistro;
        this.estadoCuenta = estadoCuenta;
        this.tokenActivado = tokenActivado;
    }

    public int veridRegistro() {
        return idRegistro;
    }

    public int veridUsuario() {
        return idUsuario;
    }

    public Timestamp verfechaRegistro() {
        return fechaRegistro;
    }

    public int getIdRegistro() { return idRegistro; }
    public void setIdRegistro(int idRegistro) { this.idRegistro = idRegistro; }
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public Timestamp getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(Timestamp fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public String getEstadoCuenta() { return estadoCuenta; }
    public void setEstadoCuenta(String estadoCuenta) { this.estadoCuenta = estadoCuenta; }
    public String getTokenActivado() { return tokenActivado; }
    public void setTokenActivado(String tokenActivado) { this.tokenActivado = tokenActivado; }
}
