package interfaces;

import excepciones.AutenticacionException;
import excepciones.BaseDatosException;
import modelo.CatalogoFuncion;
import modelo.Grafico;
import modelo.Operacion;
import modelo.RecuperacionContraseña;
import modelo.RegistroUsuario;
import modelo.Usuario;
import java.util.List;

public interface BaseDeDatos {
    Boolean registrarUsuario(Usuario user, RegistroUsuario registro) throws BaseDatosException;
    Usuario validarUsuario(String email, String pass) throws AutenticacionException, BaseDatosException;
    Boolean RegistrarOperacion(Operacion op) throws BaseDatosException;
    boolean RegistrarGrafico(Grafico a) throws BaseDatosException;
    List<CatalogoFuncion> obtenerCatalogo() throws BaseDatosException;
    List<Operacion> obtenerHistorial(int userId) throws BaseDatosException;
    RecuperacionContraseña crearTokenRecuperacion(String email) throws BaseDatosException;
}
