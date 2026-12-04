package implementaciones;

import excepciones.PythonInvocationException;
import interfaces.CalculadoraTrigonometricaPython;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CalculadoraPython implements CalculadoraTrigonometricaPython {
    private String scriptPath;
    private Process processBuilder;

    public CalculadoraPython() {
        this.scriptPath = localizarScriptPython();
    }

    public CalculadoraPython(String scriptPath) {
        this.scriptPath = scriptPath;
    }

    private String localizarScriptPython() {
        String[] candidatos = {
            "python/calculadora_cientifica.py",
            "src/python/calculadora_cientifica.py",
            "calculadora_cientifica.py"
        };
        for (String ruta : candidatos) {
            File f = new File(ruta);
            if (f.exists()) {
                return f.getAbsolutePath();
            }
        }
        return new File("python/calculadora_cientifica.py").getAbsolutePath();
    }

    private String comandoPythonEjecutable() {
        String osName = System.getProperty("os.name").toLowerCase();
        if (osName.contains("win")) {
            return "python";
        }
        return "python3";
    }

    public String ejecutarSubproceso(List<String> args) throws PythonInvocationException {
        List<String> cmd = new ArrayList<>();
        cmd.add(comandoPythonEjecutable());
        cmd.add(scriptPath);
        cmd.addAll(args);

        try {
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectErrorStream(true);
            this.processBuilder = pb.start();

            StringBuilder salida = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(processBuilder.getInputStream(), StandardCharsets.UTF_8))) {
                String linea;
                while ((linea = reader.readLine()) != null) {
                    if (!linea.trim().isEmpty()) {
                        salida.append(linea.trim()).append("\n");
                    }
                }
            }

            int exitCode = processBuilder.waitFor();
            String respuesta = salida.toString().trim();

            if (exitCode != 0 && respuesta.isEmpty()) {
                throw new PythonInvocationException("ERROR_JAVA: Subproceso Python terminó con código " + exitCode);
            }

            if (respuesta.startsWith("ERROR_DOMINIO:")) {
                throw new PythonInvocationException("ERROR_DOMINIO: " + respuesta.substring("ERROR_DOMINIO:".length()).trim());
            }
            if (respuesta.startsWith("ERROR_JAVA:")) {
                throw new PythonInvocationException("ERROR_JAVA: " + respuesta.substring("ERROR_JAVA:".length()).trim());
            }
            if (respuesta.startsWith("ERROR_PYTHON:")) {
                throw new PythonInvocationException("ERROR_PYTHON: " + respuesta.substring("ERROR_PYTHON:".length()).trim());
            }
            if (respuesta.startsWith("OK:")) {
                return respuesta.substring("OK:".length()).trim();
            }
            if (respuesta.startsWith("OK_IMG:")) {
                return respuesta.substring("OK_IMG:".length()).trim();
            }

            throw new PythonInvocationException("ERROR_JAVA: Respuesta inesperada de Python -> " + respuesta);
        } catch (PythonInvocationException e) {
            throw e;
        } catch (Exception e) {
            throw new PythonInvocationException("ERROR_JAVA: Fallo al invocar Python (" + e.getMessage() + ")");
        }
    }

    @Override
    public double seno(double a) throws PythonInvocationException {
        String val = ejecutarSubproceso(List.of("seno", String.valueOf(a)));
        try {
            return Double.parseDouble(val);
        } catch (NumberFormatException e) {
            throw new PythonInvocationException("ERROR_JAVA: No se pudo parsear resultado de seno: " + val);
        }
    }

    @Override
    public double coseno(double a) throws PythonInvocationException {
        String val = ejecutarSubproceso(List.of("coseno", String.valueOf(a)));
        try {
            return Double.parseDouble(val);
        } catch (NumberFormatException e) {
            throw new PythonInvocationException("ERROR_JAVA: No se pudo parsear resultado de coseno: " + val);
        }
    }

    @Override
    public double tangente(double a) throws PythonInvocationException {
        String val = ejecutarSubproceso(List.of("tangente", String.valueOf(a)));
        try {
            return Double.parseDouble(val);
        } catch (NumberFormatException e) {
            throw new PythonInvocationException("ERROR_JAVA: No se pudo parsear resultado de tangente: " + val);
        }
    }

    @Override
    public String graficar(String exp, double min, double max) throws PythonInvocationException {
        return ejecutarSubproceso(List.of("graficar", exp, String.valueOf(min), String.valueOf(max)));
    }

    public String graficarSeriePuntosJson(String jsonPayload) throws PythonInvocationException {
        return ejecutarSubproceso(List.of("graficar_puntos", jsonPayload));
    }

    public String getScriptPath() { return scriptPath; }
    public void setScriptPath(String scriptPath) { this.scriptPath = scriptPath; }
}
