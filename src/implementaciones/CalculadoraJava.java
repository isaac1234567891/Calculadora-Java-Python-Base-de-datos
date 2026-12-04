package implementaciones;

import excepciones.DivisionPorCeroException;
import interfaces.CalculadoraBasicaJava;

public class CalculadoraJava implements CalculadoraBasicaJava {

    @Override
    public double sumar(double a, double b) {
        return a + b;
    }

    @Override
    public double restar(double a, double b) {
        return a - b;
    }

    @Override
    public double multiplicar(double a, double b) {
        return a * b;
    }

    @Override
    public double dividir(double a, double b) throws DivisionPorCeroException {
        if (Math.abs(b) == 0.0 || b == 0) {
            throw new DivisionPorCeroException("ERROR_DIV_0: No es posible dividir entre cero.");
        }
        return a / b;
    }
}
