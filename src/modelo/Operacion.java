package modelo;

import java.sql.Timestamp;

public class Operacion {
    private int idOperacion;
    private int idUsuario;
    private int idFuncion;
    private Double operandoA;
    private Double operandoB;
    private Double resultado;
    private String estadoError;
    private Timestamp fechaHora;

    public Operacion() {}

    public Operacion(int idOperacion, int idUsuario, int idFuncion, Double operandoA, Double operandoB,
                     Double resultado, String estadoError, Timestamp fechaHora) {
        this.idOperacion = idOperacion;
        this.idUsuario = idUsuario;
        this.idFuncion = idFuncion;
        this.operandoA = operandoA;
        this.operandoB = operandoB;
        this.resultado = resultado;
        this.estadoError = estadoError;
        this.fechaHora = fechaHora;
    }

    public int veriDOperacion() {
        return idOperacion;
    }

    public Double verResultado() {
        return resultado;
    }

    public String verSacadoError() {
        return estadoError;
    }

    public int getIdOperacion() { return idOperacion; }
    public void setIdOperacion(int idOperacion) { this.idOperacion = idOperacion; }
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public int getIdFuncion() { return idFuncion; }
    public void setIdFuncion(int idFuncion) { this.idFuncion = idFuncion; }
    public Double getOperandoA() { return operandoA; }
    public void setOperandoA(Double operandoA) { this.operandoA = operandoA; }
    public Double getOperandoB() { return operandoB; }
    public void setOperandoB(Double operandoB) { this.operandoB = operandoB; }
    public Double getResultado() { return resultado; }
    public void setResultado(Double resultado) { this.resultado = resultado; }
    public String getEstadoError() { return estadoError; }
    public void setEstadoError(String estadoError) { this.estadoError = estadoError; }
    public Timestamp getFechaHora() { return fechaHora; }
    public void setFechaHora(Timestamp fechaHora) { this.fechaHora = fechaHora; }
}
