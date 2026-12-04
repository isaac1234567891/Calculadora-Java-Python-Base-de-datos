package vista;

import controlador.CONTROLADORCALC;
import excepciones.AutenticacionException;
import excepciones.BaseDatosException;
import excepciones.DivisionPorCeroException;
import excepciones.PythonInvocationException;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import modelo.CatalogoFuncion;
import modelo.Operacion;
import modelo.RecuperacionContraseña;

public class CalculadoraSwingApp extends JFrame {
    private final CONTROLADORCALC controlador;
    private final CardLayout cardLayout;
    private final JPanel rootPanel;

    private JTextField txtLoginEmail;
    private JPasswordField txtLoginPass;
    private JTextField txtRegNombre;
    private JTextField txtRegEmail;
    private JPasswordField txtRegPass;
    private JTextField txtRecEmail;
    private JTextArea txtRecResultado;

    private JLabel lblUsuarioActivo;
    private DefaultTableModel modeloCatalogo;
    private DefaultTableModel modeloHistorial;

    private JComboBox<String> cmbOpBasica;
    private JTextField txtOpA;
    private JTextField txtOpB;
    private JLabel lblResBasica;

    private JComboBox<String> cmbOpTrig;
    private JTextField txtAngulo;
    private JLabel lblResTrig;

    private JTextField txtExpresion;
    private JTextField txtMinX;
    private JTextField txtMaxX;
    private JTextArea txtSeriePuntos;
    private JLabel lblVisorGrafico;

    public CalculadoraSwingApp() {
        super("Sistema de Calculadora JAVA-PYTHON (MySQL + Swing)");
        this.controlador = new CONTROLADORCALC();
        this.cardLayout = new CardLayout();
        this.rootPanel = new JPanel(cardLayout);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 680);
        setLocationRelativeTo(null);

        rootPanel.add(crearPanelAcceso(), "ACCESO");
        rootPanel.add(crearPanelPrincipal(), "PRINCIPAL");

        add(rootPanel);
        cardLayout.show(rootPanel, "ACCESO");
    }

    private JPanel crearPanelAcceso() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Módulo de Acceso y Seguridad - Calculadora JAVA-PYTHON", JLabel.CENTER);
        panel.add(titulo, BorderLayout.NORTH);

        JTabbedPane tabsAcceso = new JTabbedPane();

        JPanel pLogin = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtLoginEmail = new JTextField(24);
        txtLoginPass = new JPasswordField(24);
        JButton btnLogin = new JButton("Iniciar Sesión");
        btnLogin.addActionListener(e -> accionLogin());

        gbc.gridx = 0; gbc.gridy = 0; pLogin.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; pLogin.add(txtLoginEmail, gbc);
        gbc.gridx = 0; gbc.gridy = 1; pLogin.add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 1; pLogin.add(txtLoginPass, gbc);
        gbc.gridx = 1; gbc.gridy = 2; pLogin.add(btnLogin, gbc);
        tabsAcceso.addTab("Iniciar Sesión", pLogin);

        JPanel pRegistro = new JPanel(new GridBagLayout());
        txtRegNombre = new JTextField(24);
        txtRegEmail = new JTextField(24);
        txtRegPass = new JPasswordField(24);
        JButton btnRegistrar = new JButton("Registrarse");
        btnRegistrar.addActionListener(e -> accionRegistrar());

        gbc.gridx = 0; gbc.gridy = 0; pRegistro.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; pRegistro.add(txtRegNombre, gbc);
        gbc.gridx = 0; gbc.gridy = 1; pRegistro.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; pRegistro.add(txtRegEmail, gbc);
        gbc.gridx = 0; gbc.gridy = 2; pRegistro.add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 1; pRegistro.add(txtRegPass, gbc);
        gbc.gridx = 1; gbc.gridy = 3; pRegistro.add(btnRegistrar, gbc);
        tabsAcceso.addTab("Registrarse", pRegistro);

        JPanel pRecuperar = new JPanel(new GridBagLayout());
        txtRecEmail = new JTextField(24);
        txtRecResultado = new JTextArea(4, 32);
        txtRecResultado.setEditable(false);
        JButton btnRecuperar = new JButton("Enviar correo de restablecimiento");
        btnRecuperar.addActionListener(e -> accionRecuperar());

        gbc.gridx = 0; gbc.gridy = 0; pRecuperar.add(new JLabel("Email registrado:"), gbc);
        gbc.gridx = 1; pRecuperar.add(txtRecEmail, gbc);
        gbc.gridx = 1; gbc.gridy = 1; pRecuperar.add(btnRecuperar, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        pRecuperar.add(new JScrollPane(txtRecResultado), gbc);
        gbc.gridwidth = 1;
        tabsAcceso.addTab("Olvidé mi contraseña", pRecuperar);

        panel.add(tabsAcceso, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelPrincipal() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topBar = new JPanel(new BorderLayout());
        lblUsuarioActivo = new JLabel("Usuario: -");
        JButton btnCerrarSesion = new JButton("Cerrar Sesión");
        btnCerrarSesion.addActionListener(e -> accionCerrarSesion());
        topBar.add(lblUsuarioActivo, BorderLayout.WEST);
        topBar.add(btnCerrarSesion, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Calculadora Básica", crearTabBasica());
        tabs.addTab("Calculadora Trigonométrica", crearTabTrigonometrica());
        tabs.addTab("Graficador", crearTabGraficador());
        tabs.addTab("Catálogo", crearTabCatalogo());
        tabs.addTab("Historial", crearTabHistorial());

        panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearTabBasica() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbOpBasica = new JComboBox<>(new String[]{"sumar", "restar", "multiplicar", "dividir"});
        txtOpA = new JTextField(14);
        txtOpB = new JTextField(14);
        lblResBasica = new JLabel("Resultado: -");
        JButton btnCalc = new JButton("Calcular (Java)");
        btnCalc.addActionListener(e -> accionCalcBasica());

        gbc.gridx = 0; gbc.gridy = 0; p.add(new JLabel("Operación:"), gbc);
        gbc.gridx = 1; p.add(cmbOpBasica, gbc);
        gbc.gridx = 0; gbc.gridy = 1; p.add(new JLabel("Operando A:"), gbc);
        gbc.gridx = 1; p.add(txtOpA, gbc);
        gbc.gridx = 0; gbc.gridy = 2; p.add(new JLabel("Operando B:"), gbc);
        gbc.gridx = 1; p.add(txtOpB, gbc);
        gbc.gridx = 1; gbc.gridy = 3; p.add(btnCalc, gbc);
        gbc.gridx = 1; gbc.gridy = 4; p.add(lblResBasica, gbc);
        return p;
    }

    private JPanel crearTabTrigonometrica() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbOpTrig = new JComboBox<>(new String[]{"seno", "coseno", "tangente"});
        txtAngulo = new JTextField(14);
        lblResTrig = new JLabel("Resultado (Python math): -");
        JButton btnCalc = new JButton("Calcular en Python");
        btnCalc.addActionListener(e -> accionCalcTrig());

        gbc.gridx = 0; gbc.gridy = 0; p.add(new JLabel("Función:"), gbc);
        gbc.gridx = 1; p.add(cmbOpTrig, gbc);
        gbc.gridx = 0; gbc.gridy = 1; p.add(new JLabel("Ángulo (radianes):"), gbc);
        gbc.gridx = 1; p.add(txtAngulo, gbc);
        gbc.gridx = 1; gbc.gridy = 2; p.add(btnCalc, gbc);
        gbc.gridx = 1; gbc.gridy = 3; p.add(lblResTrig, gbc);
        return p;
    }

    private JPanel crearTabGraficador() {
        JPanel main = new JPanel(new BorderLayout(8, 8));

        JPanel controles = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtExpresion = new JTextField("sin(x)", 16);
        txtMinX = new JTextField("-6.28", 8);
        txtMaxX = new JTextField("6.28", 8);
        JButton btnGrafExp = new JButton("Graficar Expresión");
        btnGrafExp.addActionListener(e -> accionGraficarExpresion());

        txtSeriePuntos = new JTextArea("(0, 0); (1, 2); (2, 1); (3, 4)", 2, 24);
        JButton btnGrafPuntos = new JButton("Graficar serie de puntos");
        btnGrafPuntos.addActionListener(e -> accionGraficarSeriePuntos());

        gbc.gridx = 0; gbc.gridy = 0; controles.add(new JLabel("Expresión y ="), gbc);
        gbc.gridx = 1; controles.add(txtExpresion, gbc);
        gbc.gridx = 2; controles.add(new JLabel("Min X:"), gbc);
        gbc.gridx = 3; controles.add(txtMinX, gbc);
        gbc.gridx = 4; controles.add(new JLabel("Max X:"), gbc);
        gbc.gridx = 5; controles.add(txtMaxX, gbc);
        gbc.gridx = 6; controles.add(btnGrafExp, gbc);

        gbc.gridx = 0; gbc.gridy = 1; controles.add(new JLabel("Serie puntos (X,Y):"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 4; controles.add(new JScrollPane(txtSeriePuntos), gbc);
        gbc.gridx = 5; gbc.gridwidth = 2; controles.add(btnGrafPuntos, gbc);

        main.add(controles, BorderLayout.NORTH);

        lblVisorGrafico = new JLabel("Aquí se mostrará el gráfico generado por Python (matplotlib)", JLabel.CENTER);
        main.add(new JScrollPane(lblVisorGrafico), BorderLayout.CENTER);

        return main;
    }

    private JPanel crearTabCatalogo() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        modeloCatalogo = new DefaultTableModel(new String[]{"ID", "Nombre", "Sintaxis", "Descripción", "Tipo"}, 0);
        JTable tabla = new JTable(modeloCatalogo);
        JButton btnRefrescar = new JButton("Actualizar Catálogo");
        btnRefrescar.addActionListener(e -> cargarCatalogo());
        p.add(new JScrollPane(tabla), BorderLayout.CENTER);
        p.add(btnRefrescar, BorderLayout.SOUTH);
        return p;
    }

    private JPanel crearTabHistorial() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        modeloHistorial = new DefaultTableModel(
                new String[]{"ID Op", "ID Función", "Op A", "Op B", "Resultado", "Estado", "Fecha/Hora"}, 0);
        JTable tabla = new JTable(modeloHistorial);
        JButton btnRefrescar = new JButton("Consultar Historial");
        btnRefrescar.addActionListener(e -> cargarHistorial());
        p.add(new JScrollPane(tabla), BorderLayout.CENTER);
        p.add(btnRefrescar, BorderLayout.SOUTH);
        return p;
    }

    private void accionRegistrar() {
        try {
            boolean ok = controlador.registrar(
                    txtRegNombre.getText(),
                    txtRegEmail.getText(),
                    new String(txtRegPass.getPassword())
            );
            if (ok) {
                JOptionPane.showMessageDialog(this, "Registro exitoso en MySQL. Ahora puede iniciar sesión.");
                txtLoginEmail.setText(txtRegEmail.getText().trim());
            }
        } catch (BaseDatosException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Registro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionRecuperar() {
        try {
            RecuperacionContraseña rec = controlador.solicitarRecuperacion(txtRecEmail.getText());
            txtRecResultado.setText("Correo de restablecimiento generado (simulado).\n" +
                    "Token: " + rec.getToken() + "\n" +
                    "Expira: " + rec.getExpiracion() + "\n" +
                    "Usado: " + rec.getUsado());
        } catch (BaseDatosException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Recuperación", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionLogin() {
        try {
            boolean ok = controlador.login(txtLoginEmail.getText(), new String(txtLoginPass.getPassword()));
            if (ok) {
                lblUsuarioActivo.setText("Usuario: " + controlador.getUsuarioActual().verNombre() +
                        " (" + controlador.getUsuarioActual().verEmail() + ")");
                cargarCatalogo();
                cargarHistorial();
                cardLayout.show(rootPanel, "PRINCIPAL");
            }
        } catch (AutenticacionException | BaseDatosException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Autenticación", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionCerrarSesion() {
        int resp = JOptionPane.showConfirmDialog(
                this,
                "¿Desea cerrar Sesión?",
                "Confirmar Cierre de Sesión",
                JOptionPane.YES_NO_OPTION
        );
        if (resp == JOptionPane.YES_OPTION) {
            controlador.cerrarSesion();
            txtLoginPass.setText("");
            cardLayout.show(rootPanel, "ACCESO");
        }
    }

    private void accionCalcBasica() {
        try {
            double a = Double.parseDouble(txtOpA.getText().trim());
            double b = Double.parseDouble(txtOpB.getText().trim());
            String tipo = (String) cmbOpBasica.getSelectedItem();
            double res = controlador.calculadoraBasica(tipo, a, b);
            lblResBasica.setText("Resultado: " + res);
            cargarHistorial();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Formato inválido: ingrese números válidos en A y B.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (DivisionPorCeroException | BaseDatosException ex) {
            lblResBasica.setText("Error: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error en Cálculo Básico", JOptionPane.ERROR_MESSAGE);
            try { cargarHistorial(); } catch (Exception ignored) {}
        }
    }

    private void accionCalcTrig() {
        try {
            double a = Double.parseDouble(txtAngulo.getText().trim());
            String tipo = (String) cmbOpTrig.getSelectedItem();
            double res = controlador.calculadoraTrig(tipo, a, 0.0);
            lblResTrig.setText("Resultado (Python math): " + res);
            cargarHistorial();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Formato inválido: ingrese un ángulo numérico.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (PythonInvocationException | BaseDatosException ex) {
            lblResTrig.setText("Error: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error en Operación Trigonométrica", JOptionPane.ERROR_MESSAGE);
            try { cargarHistorial(); } catch (Exception ignored) {}
        }
    }

    private void accionGraficarExpresion() {
        try {
            double min = Double.parseDouble(txtMinX.getText().trim());
            double max = Double.parseDouble(txtMaxX.getText().trim());
            String ruta = controlador.graficar(txtExpresion.getText(), min, max);
            mostrarImagenEnPanel(ruta);
            cargarHistorial();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Min X y Max X deben ser números válidos.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (PythonInvocationException | BaseDatosException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al Graficar Expresión", JOptionPane.ERROR_MESSAGE);
            try { cargarHistorial(); } catch (Exception ignored) {}
        }
    }

    private void accionGraficarSeriePuntos() {
        boolean reintentar = true;
        while (reintentar) {
            try {
                String ruta = controlador.graficarSeriePuntos(txtSeriePuntos.getText());
                mostrarImagenEnPanel(ruta);
                cargarHistorial();

                int otra = JOptionPane.showConfirmDialog(
                        this,
                        "Gráfico generado y guardado en:\n" + ruta + "\n¿Desea graficar otra serie?",
                        "Flujograma 2 - Éxito",
                        JOptionPane.YES_NO_OPTION
                );
                if (otra == JOptionPane.YES_OPTION) {
                    txtSeriePuntos.requestFocus();
                }
                reintentar = false;
            } catch (PythonInvocationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al Graficar Serie de Puntos", JOptionPane.ERROR_MESSAGE);
                try { cargarHistorial(); } catch (Exception ignored) {}

                int resp = JOptionPane.showConfirmDialog(
                        this,
                        "Ocurrió un error al procesar/validar los puntos.\n¿Desea reintentar?",
                        "Reintentar",
                        JOptionPane.YES_NO_OPTION
                );
                if (resp == JOptionPane.YES_OPTION) {
                    String nuevaEntrada = JOptionPane.showInputDialog(
                            this,
                            "Ingrese al menos 2 puntos (ej. (0,0); (2,4); (5,1)):",
                            txtSeriePuntos.getText()
                    );
                    if (nuevaEntrada != null) {
                        txtSeriePuntos.setText(nuevaEntrada);
                    } else {
                        reintentar = false;
                    }
                } else {
                    reintentar = false;
                }
            } catch (BaseDatosException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
                reintentar = false;
            }
        }
    }

    private void mostrarImagenEnPanel(String rutaArchivo) {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            lblVisorGrafico.setText("No se encontró el archivo generado: " + rutaArchivo);
            return;
        }
        ImageIcon icon = new ImageIcon(archivo.getAbsolutePath());
        Image escalada = icon.getImage().getScaledInstance(720, 380, Image.SCALE_SMOOTH);
        lblVisorGrafico.setIcon(new ImageIcon(escalada));
        lblVisorGrafico.setText("");
    }

    private void cargarCatalogo() {
        try {
            List<CatalogoFuncion> lista = controlador.verCatalogo();
            modeloCatalogo.setRowCount(0);
            for (CatalogoFuncion cf : lista) {
                modeloCatalogo.addRow(new Object[]{
                    cf.getIdFuncion(), cf.getNombre(), cf.getSintaxis(), cf.getDescripcion(), cf.getTipoOperacion()
                });
            }
        } catch (BaseDatosException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al cargar catálogo", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarHistorial() {
        try {
            List<Operacion> lista = controlador.verHistorial();
            modeloHistorial.setRowCount(0);
            for (Operacion op : lista) {
                modeloHistorial.addRow(new Object[]{
                    op.getIdOperacion(), op.getIdFuncion(), op.getOperandoA(), op.getOperandoB(),
                    op.getResultado(), op.getEstadoError(), op.getFechaHora()
                });
            }
        } catch (BaseDatosException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al cargar historial", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CalculadoraSwingApp app = new CalculadoraSwingApp();
            app.setVisible(true);
        });
    }
}
