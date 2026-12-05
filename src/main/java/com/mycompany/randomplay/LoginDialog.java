package com.mycompany.randomplay;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class LoginDialog extends JDialog {

    private static final int MAX_INTENTOS = 3;

    // Credenciales del equipo (cumplen con ValidadorRegex)
    private static final String[] USUARIOS  = {"RP-2026M",     "RP-2026E",    "RP-2027E"};
    private static final String[] NOMBRES   = {"Abraham Ruiz", "Alexis Reyna", "Isaac García"};
    private static final String[] PASSWORDS = {"Abraham#2026", "Alexis#2026",  "Isaac#2026"};

    // Paleta de colores oscura estilo Random Play
    private static final Color BG_OSCURO      = new Color(30, 30, 30);
    private static final Color BG_CAMPO       = new Color(45, 45, 48);
    private static final Color FG_TEXTO       = new Color(240, 240, 240);
    private static final Color ACENTO_AMARILLO = new Color(255, 193, 7);

    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JCheckBox chkMostrar;
    private JButton btnEntrar;
    private JButton btnCancelar;
    private JLabel lblAyuda;

    private char caracterOculto;
    private boolean autenticado = false;
    private String usuario = null;
    private String nombreEmpleado = null;
    private String rol = null;
    private int intentos = 0;

    public LoginDialog(Frame padre) {
        super(padre, "Random Play - Iniciar sesión", true);
        initComponents();
        configurarEventos();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(padre);
        setAlwaysOnTop(true);
    }

    private void initComponents() {
        JPanel contenido = new JPanel(new BorderLayout(12, 12));
        contenido.setBackground(BG_OSCURO);
        contenido.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Encabezado
        JPanel panelTitulo = new JPanel(new BorderLayout(0, 4));
        panelTitulo.setBackground(BG_OSCURO);

        JLabel titulo = new JLabel("RANDOM PLAY", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(ACENTO_AMARILLO);

        JLabel subtitulo = new JLabel("Control de Acceso al Videoclub", SwingConstants.CENTER);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitulo.setForeground(new Color(180, 180, 180));

        panelTitulo.add(titulo, BorderLayout.NORTH);
        panelTitulo.add(subtitulo, BorderLayout.SOUTH);
        contenido.add(panelTitulo, BorderLayout.NORTH);

        // Formulario
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(BG_OSCURO);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblUser = new JLabel("ID Empleado:");
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblUser.setForeground(FG_TEXTO);

        JLabel lblPass = new JLabel("Contraseña:");
        lblPass.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblPass.setForeground(FG_TEXTO);

        txtUsuario = new JTextField(16);
        estilizarCampo(txtUsuario);

        txtPassword = new JPasswordField(16);
        estilizarCampo(txtPassword);
        caracterOculto = txtPassword.getEchoChar();

        chkMostrar = new JCheckBox("Mostrar contraseña");
        chkMostrar.setBackground(BG_OSCURO);
        chkMostrar.setForeground(new Color(200, 200, 200));
        chkMostrar.setFocusPainted(false);

        lblAyuda = new JLabel(" ");
        lblAyuda.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblAyuda.setForeground(new Color(255, 107, 107));

        gbc.gridx = 0;
        gbc.gridy = 0;
        formulario.add(lblUser, gbc);
        gbc.gridx = 1;
        formulario.add(txtUsuario, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formulario.add(lblPass, gbc);
        gbc.gridx = 1;
        formulario.add(txtPassword, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        formulario.add(chkMostrar, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        formulario.add(lblAyuda, gbc);

        contenido.add(formulario, BorderLayout.CENTER);

        // Botones
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setBackground(BG_OSCURO);

        btnEntrar = new JButton("Entrar");
        btnEntrar.setBackground(ACENTO_AMARILLO);
        btnEntrar.setForeground(Color.BLACK);
        btnEntrar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnEntrar.setFocusPainted(false);
        btnEntrar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnCancelar = new JButton("Cancelar");
        btnCancelar.setBackground(new Color(65, 65, 68));
        btnCancelar.setForeground(FG_TEXTO);
        btnCancelar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCancelar.setFocusPainted(false);
        btnCancelar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        botones.add(btnEntrar);
        botones.add(btnCancelar);
        contenido.add(botones, BorderLayout.SOUTH);

        setContentPane(contenido);
        getRootPane().setDefaultButton(btnEntrar);
    }

    private void estilizarCampo(JTextField campo) {
        campo.setBackground(BG_CAMPO);
        campo.setForeground(FG_TEXTO);
        campo.setCaretColor(ACENTO_AMARILLO);
        campo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 80, 85)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
    }

    private void configurarEventos() {
        btnEntrar.addActionListener((ActionEvent e) -> intentarLogin());
        btnCancelar.addActionListener((ActionEvent e) -> dispose());

        chkMostrar.addActionListener((ActionEvent e) -> {
            txtPassword.setEchoChar(chkMostrar.isSelected() ? (char) 0 : caracterOculto);
        });

        txtUsuario.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { actualizarAyuda(); }
            @Override
            public void removeUpdate(DocumentEvent e) { actualizarAyuda(); }
            @Override
            public void changedUpdate(DocumentEvent e) { actualizarAyuda(); }
        });

        KeyAdapter cerrarConEsc = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    dispose();
                }
            }
        };
        txtUsuario.addKeyListener(cerrarConEsc);
        txtPassword.addKeyListener(cerrarConEsc);
    }

    private void actualizarAyuda() {
        String texto = txtUsuario.getText().trim();
        if (texto.isEmpty() || ValidadorRegex.validarUsuario(texto)) {
            lblAyuda.setText(" ");
        } else {
            lblAyuda.setText("Formato esperado: RP-2026M o RP-2026E");
        }
    }

    private void intentarLogin() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (!ValidadorRegex.validarUsuario(user)) {
            mostrarError("El usuario no es válido.\nDebe tener el formato RP-2026M o RP-2026E.", txtUsuario);
            return;
        }
        if (!ValidadorRegex.validarPassword(pass)) {
            mostrarError("La contraseña no es válida.\nMínimo 8 caracteres, con una mayúscula, un número y un símbolo (@#$%&*!).", txtPassword);
            return;
        }

        int indiceEncontrado = -1;
        for (int i = 0; i < USUARIOS.length; i++) {
            if (USUARIOS[i].equals(user) && PASSWORDS[i].equals(pass)) {
                indiceEncontrado = i;
                break;
            }
        }

        if (indiceEncontrado == -1) {
            intentos++;
            txtPassword.setText("");
            if (intentos >= MAX_INTENTOS) {
                JOptionPane.showMessageDialog(this,
                        "Demasiados intentos fallidos. Se cerrará el inicio de sesión.",
                        "Acceso denegado", JOptionPane.ERROR_MESSAGE);
                dispose();
            } else {
                mostrarError("Usuario o contraseña incorrectos.\nIntentos restantes: "
                        + (MAX_INTENTOS - intentos), txtPassword);
            }
            return;
        }

        autenticado = true;
        usuario = user;
        nombreEmpleado = NOMBRES[indiceEncontrado];
        rol = ValidadorRegex.obtenerRol(user);
        dispose();
    }

    private void mostrarError(String mensaje, JComponent campo) {
        JOptionPane.showMessageDialog(this, mensaje, "Error de inicio de sesión", JOptionPane.ERROR_MESSAGE);
        campo.requestFocusInWindow();
    }

    public boolean isAutenticado() {
        return autenticado;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getNombreEmpleado() {
        return nombreEmpleado;
    }

    public String getRol() {
        return rol;
    }
}