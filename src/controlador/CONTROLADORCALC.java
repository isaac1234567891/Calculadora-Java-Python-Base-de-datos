package controlador;

import excepciones.AutenticacionException;
import excepciones.BaseDatosException;
import excepciones.DivisionPorCeroException;
import excepciones.PythonInvocationException;
import implementaciones.BaseDeDatosMySQL;
import implementaciones.CalculadoraJava;
import implementaciones.CalculadoraPython;
import interfaces.BaseDeDatos;
import interfaces.CalculadoraBasicaJava;
import interfaces.CalculadoraTrigonometricaPython;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import modelo.CatalogoFuncion;
import modelo.Grafico;
import modelo.Operacion;
import modelo.RecuperacionContraseña;
import modelo.RegistroUsuario;
import modelo.Usuario;

public class CONTROLADORCALC {
    public Usuario usuarioActual;
    public CalculadoraBasicaJava calcBasica;
    public CalculadoraTrigonometricaPython calcAvanzada;
    public BaseDeDatos bd;

    private List<CatalogoFuncion> catalogoCache = new ArrayList<>();

    public CONTROLADORCALC() {
        this.calcBasica = new CalculadoraJava();
        this.calcAvanzada = new CalculadoraPython();
        this.bd = new BaseDeDatosMySQL();
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public void cerrarSesion() {
        this.usuarioActual = null;
        this.catalogoCache.clear();
    }

    private int resolverIdFuncion(String nombreFuncion, int fallbackId) {
        for (CatalogoFuncion cf : catalogoCache) {
            if (cf.getNombre().equalsIgnoreCase(nombreFuncion)) {
                return cf.getIdFuncion();
            }
        }
        try {
            List<CatalogoFuncion> lista = bd.obtenerCatalogo();
            this.catalogoCache = lista;
            for (CatalogoFuncion cf : lista) {
                if (cf.getNombre().equalsIgnoreCase(nombreFuncion)) {
                    return cf.getIdFuncion();
                }
            }
        } catch (BaseDatosException ignored) {}
        return fallbackId;
    }

    public Boolean registrar(String nombre, String email, String pass) throws BaseDatosException {
        if (nombre == null || nombre.trim().isEmpty()
                || email == null || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
                || pass == null || pass.length() < 4) {
            throw new BaseDatosException("Datos de registro inválidos (nombre obligatorio, email válido y contraseña >= 4 caracteres).");
        }

        String hashPass = BaseDeDatosMySQL.cifrarSHA256(pass.trim());
        Usuario nuevoUsuario = new Usuario(0, nombre.trim(), email.trim().toLowerCase(), hashPass);
        RegistroUsuario registro = new RegistroUsuario();
        registro.setEstadoCuenta("Activo");
        registro.setTokenActivado("ACT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        return bd.registrarUsuario(nuevoUsuario, registro);
    }

    public RecuperacionContraseña solicitarRecuperacion(String email) throws BaseDatosException {
        if (email == null || email.trim().isEmpty()) {
            throw new BaseDatosException("Debe ingresar un correo electrónico.");
        }
        return bd.crearTokenRecuperacion(email.trim().toLowerCase());
    }

    public Boolean login(String email, String pass) throws AutenticacionException, BaseDatosException {
        if (email == null || email.trim().isEmpty() || pass == null || pass.isEmpty()) {
            throw new AutenticacionException("Ingrese su correo y contraseña.");
        }
        Usuario u = bd.validarUsuario(email.trim().toLowerCase(), pass);
        this.usuarioActual = u;
        this.catalogoCache = bd.obtenerCatalogo();
        return true;
    }

    public double calculadoraBasica(String tipo, double a, double b) throws DivisionPorCeroException, BaseDatosException {
        String opNorm = tipo.trim().toLowerCase();
        int idFunc = switch (opNorm) {
            case "sumar", "suma", "+" -> resolverIdFuncion("suma", 1);
            case "restar", "resta", "-" -> resolverIdFuncion("resta", 2);
            case "multiplicar", "multiplicacion", "*" -> resolverIdFuncion("multiplicacion", 3);
            case "dividir", "division", "/" -> resolverIdFuncion("division", 4);
            default -> resolverIdFuncion("suma", 1);
        };

        int idUser = usuarioActual != null ? usuarioActual.getIdUsuario() : 1;

        try {
            double resultado = switch (opNorm) {
                case "sumar", "suma", "+" -> calcBasica.sumar(a, b);
                case "restar", "resta", "-" -> calcBasica.restar(a, b);
                case "multiplicar", "multiplicacion", "*" -> calcBasica.multiplicar(a, b);
                case "dividir", "division", "/" -> calcBasica.dividir(a, b);
                default -> calcBasica.sumar(a, b);
            };

            Operacion opOk = new Operacion(0, idUser, idFunc, a, b, resultado, "OK", null);
            bd.RegistrarOperacion(opOk);
            return resultado;
        } catch (DivisionPorCeroException ex) {
            Operacion opErr = new Operacion(0, idUser, idFunc, a, b, null, "ERROR_DIV_0", null);
            bd.RegistrarOperacion(opErr);
            throw ex;
        }
    }

    public double calculadoraTrig(String tipo, double a, double b) throws PythonInvocationException, BaseDatosException {
        String opNorm = tipo.trim().toLowerCase();
        int idFunc = switch (opNorm) {
            case "seno", "sin" -> resolverIdFuncion("seno", 5);
            case "coseno", "cos" -> resolverIdFuncion("coseno", 6);
            case "tangente", "tan" -> resolverIdFuncion("tangente", 7);
            default -> resolverIdFuncion("seno", 5);
        };

        int idUser = usuarioActual != null ? usuarioActual.getIdUsuario() : 1;

        try {
            double resultado = switch (opNorm) {
                case "seno", "sin" -> calcAvanzada.seno(a);
                case "coseno", "cos" -> calcAvanzada.coseno(a);
                case "tangente", "tan" -> calcAvanzada.tangente(a);
                default -> calcAvanzada.seno(a);
            };

            Operacion opOk = new Operacion(0, idUser, idFunc, a, b == 0.0 ? null : b, resultado, "OK", null);
            bd.RegistrarOperacion(opOk);
            return resultado;
        } catch (PythonInvocationException ex) {
            String codigoEstado = ex.getMessage() != null && ex.getMessage().contains("ERROR_DOMINIO")
                    ? "ERROR_DOMINIO"
                    : "ERROR_JAVA";
            Operacion opErr = new Operacion(0, idUser, idFunc, a, b == 0.0 ? null : b, null, codigoEstado, null);
            bd.RegistrarOperacion(opErr);
            throw ex;
        }
    }

    public String graficar(String exp, double min, double max) throws PythonInvocationException, BaseDatosException {
        if (exp == null || exp.trim().isEmpty()) {
            throw new PythonInvocationException("ERROR_JAVA: La expresión matemática no puede estar vacía.");
        }
        int idFunc = resolverIdFuncion("graficar", 8);
        int idUser = usuarioActual != null ? usuarioActual.getIdUsuario() : 1;

        try {
            String rutaImagen = calcAvanzada.graficar(exp.trim(), min, max);
            Operacion opOk = new Operacion(0, idUser, idFunc, min, max, 0.0, "OK", null);
            bd.RegistrarOperacion(opOk);

            Grafico grafico = new Grafico(0, opOk.getIdOperacion(), rutaImagen, null);
            bd.RegistrarGrafico(grafico);
            return rutaImagen;
        } catch (PythonInvocationException ex) {
            String codigo = ex.getMessage() != null && ex.getMessage().contains("ERROR_DOMINIO")
                    ? "ERROR_DOMINIO"
                    : "ERROR_PYTHON";
            Operacion opErr = new Operacion(0, idUser, idFunc, min, max, null, codigo, null);
            bd.RegistrarOperacion(opErr);
            throw ex;
        }
    }

    public String graficarSeriePuntos(String entradaPuntos) throws PythonInvocationException, BaseDatosException {
        int idFunc = resolverIdFuncion("graficar_puntos", 9);
        int idUser = usuarioActual != null ? usuarioActual.getIdUsuario() : 1;

        if (entradaPuntos == null || entradaPuntos.trim().isEmpty()) {
            registrarFalloGrafico(idUser, idFunc, "ERROR_FORMATO");
            throw new PythonInvocationException("ERROR_FORMATO: Ingrese coordenadas en formato (x1,y1); (x2,y2) o JSON.");
        }

        List<double[]> puntosParseados = new ArrayList<>();
        String texto = entradaPuntos.trim();

        try {
            if (texto.startsWith("[") || texto.startsWith("{")) {
                Matcher parObjeto = Pattern.compile("\\{\\s*\"x\"\\s*:\\s*([-+]?\\d*\\.?\\d+(?:[eE][-+]?\\d+)?)\\s*,\\s*\"y\"\\s*:\\s*([-+]?\\d*\\.?\\d+(?:[eE][-+]?\\d+)?)\\s*\\}").matcher(texto);
                while (parObjeto.find()) {
                    puntosParseados.add(new double[]{Double.parseDouble(parObjeto.group(1)), Double.parseDouble(parObjeto.group(2))});
                }
                if (puntosParseados.isEmpty()) {
                    Matcher parArreglo = Pattern.compile("\\[\\s*([-+]?\\d*\\.?\\d+(?:[eE][-+]?\\d+)?)\\s*,\\s*([-+]?\\d*\\.?\\d+(?:[eE][-+]?\\d+)?)\\s*\\]").matcher(texto);
                    while (parArreglo.find()) {
                        puntosParseados.add(new double[]{Double.parseDouble(parArreglo.group(1)), Double.parseDouble(parArreglo.group(2))});
                    }
                }
                if (puntosParseados.isEmpty()) {
                    throw new IllegalArgumentException("JSON inválido");
                }
            } else {
                String[] tokens = texto.split("[;\\n|]+");
                Pattern pPar = Pattern.compile("^\\s*\\(?\\s*([-+]?\\d*\\.?\\d+(?:[eE][-+]?\\d+)?)\\s*,\\s*([-+]?\\d*\\.?\\d+(?:[eE][-+]?\\d+)?)\\s*\\)?\\s*$");
                for (String tok : tokens) {
                    if (tok.trim().isEmpty()) continue;
                    Matcher m = pPar.matcher(tok);
                    if (!m.matches()) {
                        throw new IllegalArgumentException("Sintaxis inválida en punto: " + tok);
                    }
                    double x = Double.parseDouble(m.group(1));
                    double y = Double.parseDouble(m.group(2));
                    if (Double.isNaN(x) || Double.isNaN(y) || Double.isInfinite(x) || Double.isInfinite(y)) {
                        throw new IllegalArgumentException("Coordenadas no numéricas");
                    }
                    puntosParseados.add(new double[]{x, y});
                }
            }
        } catch (Exception ex) {
            registrarFalloGrafico(idUser, idFunc, "ERROR_FORMATO");
            throw new PythonInvocationException("ERROR_FORMATO: Formato o estructura de puntos inválido (" + ex.getMessage() + ").");
        }

        if (puntosParseados.size() < 2) {
            registrarFalloGrafico(idUser, idFunc, "Operacion Fallida");
            throw new PythonInvocationException("ERROR_FORMATO: Debe ingresar al menos 2 puntos para graficar una serie.");
        }

        StringBuilder sbJson = new StringBuilder("{\"puntos\":[");
        for (int i = 0; i < puntosParseados.size(); i++) {
            if (i > 0) sbJson.append(",");
            sbJson.append("{\"x\":").append(puntosParseados.get(i)[0])
                  .append(",\"y\":").append(puntosParseados.get(i)[1]).append("}");
        }
        sbJson.append("]}");

        try {
            CalculadoraPython calcPy = (calcAvanzada instanceof CalculadoraPython cp)
                    ? cp : new CalculadoraPython();
            String rutaImagen = calcPy.graficarSeriePuntosJson(sbJson.toString());

            Operacion opOk = new Operacion(0, idUser, idFunc,
                    puntosParseados.get(0)[0], puntosParseados.get(0)[1],
                    (double) puntosParseados.size(), "OK", null);
            bd.RegistrarOperacion(opOk);

            Grafico grafico = new Grafico(0, opOk.getIdOperacion(), rutaImagen, null);
            bd.RegistrarGrafico(grafico);

            return rutaImagen;
        } catch (PythonInvocationException ex) {
            registrarFalloGrafico(idUser, idFunc, "Operacion Fallida");
            throw ex;
        }
    }

    private void registrarFalloGrafico(int idUser, int idFunc, String estado) {
        try {
            Operacion opFallo = new Operacion(0, idUser, idFunc, null, null, null, estado, null);
            bd.RegistrarOperacion(opFallo);
        } catch (BaseDatosException ignored) {}
    }

    public List<Operacion> verHistorial() throws BaseDatosException {
        if (usuarioActual == null) {
            throw new BaseDatosException("No hay una sesión activa.");
        }
        return bd.obtenerHistorial(usuarioActual.getIdUsuario());
    }

    public List<CatalogoFuncion> verCatalogo() throws BaseDatosException {
        this.catalogoCache = bd.obtenerCatalogo();
        return this.catalogoCache;
    }
}
