package modelo;

import java.sql.Timestamp;

public class RecuperacionContraseña {
    private int idRecuperacion;
    private int idUsuario;
    private String token;
    private Timestamp expiracion;
    private Boolean usado;

    public RecuperacionContraseña() {}

    public RecuperacionContraseña(int idRecuperacion, int idUsuario, String token, Timestamp expiracion, Boolean usado) {
        this.idRecuperacion = idRecuperacion;
        this.idUsuario = idUsuario;
        this.token = token;
        this.expiracion = expiracion;
        this.usado = usado;
    }

    public int getIdRecuperacion() { return idRecuperacion; }
    public void setIdRecuperacion(int idRecuperacion) { this.idRecuperacion = idRecuperacion; }
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public Timestamp getExpiracion() { return expiracion; }
    public void setExpiracion(Timestamp expiracion) { this.expiracion = expiracion; }
    public Boolean getUsado() { return usado; }
    public void setUsado(Boolean usado) { this.usado = usado; }
}
