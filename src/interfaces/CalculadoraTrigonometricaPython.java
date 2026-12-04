package interfaces;

import excepciones.PythonInvocationException;

public interface CalculadoraTrigonometricaPython {
    double seno(double a) throws PythonInvocationException;
    double coseno(double a) throws PythonInvocationException;
    double tangente(double a) throws PythonInvocationException;
    String graficar(String exp, double min, double max) throws PythonInvocationException;
}
