/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

package com.mycompany.randomplay;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.text.Normalizer;

/**
 *
 * @author usuario
 */
public class VentanaPrincipal extends javax.swing.JFrame {
    
    private final GestorPeliculasRAF gestorPeliculas = new GestorPeliculasRAF("datos/peliculas.dat");
    private final GestorRentaRAF gestorRentas = new GestorRentaRAF("datos/rentas.dat");
    private HiloAutoguardado hiloAutoguardado;
    private int idPeliculaSeleccionada = -1;
    private int idRentaSeleccionada = -1;
    

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaPrincipal.class.getName());

    /** Creates new form VentanaPrincipal */
    public VentanaPrincipal() {
        initComponents();
        
        // Forzar que el JLabel del avatar mida al menos 155x155 sin que GroupLayout lo recorte
        java.awt.Dimension tamAvatar = new java.awt.Dimension(155, 155);
        lblAvatarUsuario.setPreferredSize(tamAvatar);
        lblAvatarUsuario.setMinimumSize(tamAvatar);
        
        configurarFiltrosRentas();
        recargarTablaPeliculas("", "Todos");
        recargarComboPeliculasDisponibles();
        recargarTablaRentas();
        setLocationRelativeTo(null);

        hiloAutoguardado = new HiloAutoguardado(gestorPeliculas, gestorRentas, lblEstadoBarra, 30);
        hiloAutoguardado.start();
    }

public void establecerUsuarioActivo(String idUsuario, String nombreEmpleado, String rol) {
        if (lblInfoUsuario != null) {
            lblInfoUsuario.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            lblInfoUsuario.setText("<html><div style='text-align:center; font-family:Segoe UI;'>"
                    + "<span style='font-size:12px; color:#FFFFFF;'><b>" + nombreEmpleado + "</b></span><br>"
                    + "<span style='font-size:11px; color:#FFC107;'>" + rol + " (" + idUsuario + ")</span>"
                    + "</div></html>");
        }

        String rutaImagen = switch (idUsuario) {
            case "RP-2026M" -> "/Imagenes/abraham.png";
            case "RP-2026E" -> "/Imagenes/alexis.png";
            case "RP-2027E" -> "/Imagenes/isaac.jpg";
            default         -> "/Imagenes/default.png";
        };

        java.net.URL url = getClass().getResource(rutaImagen);
        if (url != null && lblAvatarUsuario != null) {
            try {
                
                java.awt.image.BufferedImage original = javax.imageio.ImageIO.read(url);
                int diametro = 160;

                java.awt.image.BufferedImage avatarCircular = new java.awt.image.BufferedImage(
                        diametro, diametro, java.awt.image.BufferedImage.TYPE_INT_ARGB);
                java.awt.Graphics2D g2 = avatarCircular.createGraphics();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                // Máscara circular
                g2.setColor(java.awt.Color.WHITE);
                g2.fillOval(2, 2, diametro - 4, diametro - 4);

                // Recortar y escalar la foto original directamente dentro del círculo
                g2.setComposite(java.awt.AlphaComposite.SrcIn);
                g2.drawImage(original, 2, 2, diametro - 4, diametro - 4, null);

                // Borde amarillo
                g2.setComposite(java.awt.AlphaComposite.SrcOver);
                g2.setColor(new java.awt.Color(255, 193, 7));
                g2.setStroke(new java.awt.BasicStroke(3f));
                g2.drawOval(2, 2, diametro - 4, diametro - 4);
                g2.dispose();

                lblAvatarUsuario.setOpaque(false);
                lblAvatarUsuario.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                lblAvatarUsuario.setVerticalAlignment(javax.swing.SwingConstants.CENTER);
                lblAvatarUsuario.setIcon(new javax.swing.ImageIcon(avatarCircular));
                lblAvatarUsuario.setText("");
            } catch (java.io.IOException ex) {
                System.out.println("Error al leer imagen: " + ex.getMessage());
            }
        }
    }
    private void configurarFiltrosRentas() {
        // 1. Celular: solo permite dígitos y un máximo estricto de 10 caracteres
        ((javax.swing.text.AbstractDocument) txtTelefonoCliente.getDocument()).setDocumentFilter(new javax.swing.text.DocumentFilter() {
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, javax.swing.text.AttributeSet attrs)
                    throws javax.swing.text.BadLocationException {
                String actual = fb.getDocument().getText(0, fb.getDocument().getLength());
                String futuro = actual.substring(0, offset) + text + actual.substring(offset + length);
                if (futuro.matches("\\d{0,10}")) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        });

        // 2. Fecha (DD/MM/AAAA): máximo 10 caracteres, solo dígitos y diagonales '/',
        // y auto-inserta la diagonal al completar el día (2 dígitos) y el mes (5 caracteres)
        ((javax.swing.text.AbstractDocument) txtFechaRenta.getDocument()).setDocumentFilter(new javax.swing.text.DocumentFilter() {
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, javax.swing.text.AttributeSet attrs)
                    throws javax.swing.text.BadLocationException {
                String actual = fb.getDocument().getText(0, fb.getDocument().getLength());
                String futuro = actual.substring(0, offset) + text + actual.substring(offset + length);

                // Solo permite dígitos y '/' con tope de 10 caracteres
                if (!futuro.matches("[0-9/]{0,10}")) {
                    return;
                }

                // Si el usuario está escribiendo al final y completó DD o DD/MM sin poner '/', la agrega sola
                if (length == 0 && text.matches("\\d") && (futuro.length() == 2 || futuro.length() == 5)) {
                    super.replace(fb, offset, length, text + "/", attrs);
                } else {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        });
    }

    private void recargarTablaPeliculas(String filtroTexto, String filtroGenero) {
        DefaultTableModel modelo = (DefaultTableModel) tblPeliculas.getModel();
        modelo.setRowCount(0);

        String textoNorm = normalizar(filtroTexto);
        String generoNorm = normalizar(filtroGenero);

        try {
            for (Pelicula p : gestorPeliculas.listarActivas()) {
                boolean coincideGenero = generoNorm.isEmpty()
                        || generoNorm.equals("todos")
                        || normalizar(p.getGenero()).equals(generoNorm);

                boolean coincideTexto = textoNorm.isEmpty()
                        || normalizar(p.getTitulo()).contains(textoNorm)
                        || normalizar(p.getCodigo()).contains(textoNorm);

                if (coincideGenero && coincideTexto) {
                    modelo.addRow(new Object[]{
                        p.getId(),
                        p.getCodigo(),
                        p.getTitulo(),
                        p.getGenero(),
                        String.format("$ %.2f", p.getPrecioRenta()),
                        p.getCopiasDisponibles()
                    });
                }
            }
        } catch (Exception ex) {
            if (lblEstadoBarra != null) {
                lblEstadoBarra.setText("Error al cargar películas: " + ex.getMessage());
            }
        }
    }

    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .trim();
    }

    private void recargarComboPeliculasDisponibles() {
        DefaultComboBoxModel<String> modeloCombo = new DefaultComboBoxModel<>();
        try {
            for (Pelicula p : gestorPeliculas.listarActivas()) {
                if (p.getCopiasDisponibles() > 0) {
                    modeloCombo.addElement(p.getCodigo() + " - " + p.getTitulo());
                }
            }
            cmbPeliculasRenta.setModel(modeloCombo);
            actualizarMontoSeleccionado();
        } catch (Exception ex) {
            lblEstadoBarra.setText("Error cargando cintas disponibles.");
        }
    }

    private void actualizarMontoSeleccionado() {
        Object seleccion = cmbPeliculasRenta.getSelectedItem();
        if (seleccion != null) {
            String codigo = seleccion.toString().split(" - ")[0].trim();
            try {
                Pelicula p = gestorPeliculas.buscarPorCodigo(codigo);
                if (p != null) {
                    lblMontoRenta.setText(String.format("$ %.2f", p.getPrecioRenta()));
                    return;
                }
            } catch (Exception ex) {
                // Ignorar y mostrar $ 0.00
            }
        }
        lblMontoRenta.setText("$ 0.00");
    }

    private void recargarTablaRentas() {
        DefaultTableModel modelo = (DefaultTableModel) tblRentas.getModel();
        modelo.setRowCount(0);
        try {
            for (Renta r : gestorRentas.listarActivas()) {
                modelo.addRow(new Object[]{
                    r.getIdRenta(),
                    r.getCodigoPelicula(),
                    r.getNombreCliente(),
                    r.getTelefonoCliente(),
                    r.getFechaRenta(),
                    String.format("$ %.2f", r.getMontoPagado()),
                    r.isDevuelta() ? "Devuelta" : "Activa"
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al leer rentas: " + ex.getMessage(), "Error RAF", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarFormularioPelicula() {
        idPeliculaSeleccionada = -1;
        txtCodigo.setText("");
        txtTitulo.setText("");
        cmbGenero.setSelectedIndex(0);
        txtSinopsis.setText("");
        txtPrecio.setText("");
        spnCopias.setValue(1);
        tblPeliculas.clearSelection();
    }
    
    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel10 = new javax.swing.JPanel();
        lblEstadoBarra = new javax.swing.JLabel();
        lblEstadoBarra1 = new javax.swing.JLabel();
        barraProgreso = new javax.swing.JProgressBar();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtCodigo = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtTitulo = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        cmbGenero = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtSinopsis = new javax.swing.JTextArea();
        jLabel6 = new javax.swing.JLabel();
        txtPrecio = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        spnCopias = new javax.swing.JSpinner();
        lblAvatarUsuario = new javax.swing.JLabel();
        lblAvatarUsuario.setPreferredSize(new java.awt.Dimension(170, 170));
        lblAvatarUsuario.setMinimumSize(new java.awt.Dimension(170, 170));
        lblAvatarUsuario.setMaximumSize(new java.awt.Dimension(170, 170));
        lblInfoUsuario = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        txtBuscarPelicula = new javax.swing.JTextField();
        cmbFiltroGenero = new javax.swing.JComboBox<>();
        btnFiltrar = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblPeliculas = new javax.swing.JTable();
        jPanel6 = new javax.swing.JPanel();
        btnGuardarPelicula = new javax.swing.JButton();
        btnActualizarPelicula = new javax.swing.JButton();
        btnEliminarPelicula = new javax.swing.JButton();
        btnLimpiarPelicula = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        cmbPeliculasRenta = new javax.swing.JComboBox<>();
        txtNombreCliente = new javax.swing.JTextField();
        txtTelefonoCliente = new javax.swing.JTextField();
        txtFechaRenta = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        lblMontoRenta = new javax.swing.JLabel();
        btnRegistrarRenta = new javax.swing.JButton();
        jPanel8 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblRentas = new javax.swing.JTable();
        jPanel9 = new javax.swing.JPanel();
        btnMarcarDevuelta = new javax.swing.JButton();
        btnEliminarRenta = new javax.swing.JButton();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        menuImportarCSV = new javax.swing.JMenuItem();
        menuExportarCSV = new javax.swing.JMenuItem();
        menuRespaldo = new javax.swing.JMenuItem();
        menuSalir = new javax.swing.JMenuItem();
        menuLimpiar = new javax.swing.JMenu();
        menuBuscarReemplazar = new javax.swing.JMenuItem();
        menuLimpiarFormulario = new javax.swing.JMenuItem();
        jMenu3 = new javax.swing.JMenu();
        menuAcercaDe = new javax.swing.JMenuItem();
        menuRestaurar = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Random Play - Sistema de Gestión de Videoclub");
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });

        jPanel10.setBackground(new java.awt.Color(24, 24, 27));
        java.awt.FlowLayout flowLayout1 = new java.awt.FlowLayout(java.awt.FlowLayout.LEFT);
        flowLayout1.setAlignOnBaseline(true);
        jPanel10.setLayout(flowLayout1);

        lblEstadoBarra.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblEstadoBarra.setForeground(new java.awt.Color(255, 255, 255));
        lblEstadoBarra.setText("Sistema listo. Autoguardado activo...");
        jPanel10.add(lblEstadoBarra);

        lblEstadoBarra1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblEstadoBarra1.setForeground(new java.awt.Color(255, 255, 255));
        lblEstadoBarra1.setText("Progreso de importación...");
        jPanel10.add(lblEstadoBarra1);

        barraProgreso.setStringPainted(true);
        jPanel10.add(barraProgreso);

        getContentPane().add(jPanel10, java.awt.BorderLayout.SOUTH);

        jPanel1.setBackground(new java.awt.Color(24, 24, 27));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel3.setBackground(new java.awt.Color(34, 34, 38));
        jPanel3.setMinimumSize(new java.awt.Dimension(320, 100));
        jPanel3.setPreferredSize(new java.awt.Dimension(320, 500));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("DETALLE DE CINTA");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Código de Película");

        txtCodigo.addActionListener(this::txtCodigoActionPerformed);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Título");
        jLabel3.setToolTipText("");

        txtTitulo.addActionListener(this::txtTituloActionPerformed);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Género");
        jLabel4.setToolTipText("");

        cmbGenero.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Documental", "Urbanismo", "Romance", "Acción", "Ciencia Ficción", "Entrevista" }));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Sinopsis");
        jLabel5.setToolTipText("");

        txtSinopsis.setColumns(20);
        txtSinopsis.setLineWrap(true);
        txtSinopsis.setRows(5);
        txtSinopsis.setWrapStyleWord(true);
        jScrollPane1.setViewportView(txtSinopsis);

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Precio de Renta ($)");
        jLabel6.setToolTipText("");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Copías disponibles");
        jLabel7.setToolTipText("");

        spnCopias.setModel(new javax.swing.SpinnerNumberModel(0, 0, null, 1));

        lblAvatarUsuario.setMaximumSize(new java.awt.Dimension(155, 155));
        lblAvatarUsuario.setMinimumSize(new java.awt.Dimension(155, 155));
        lblAvatarUsuario.setPreferredSize(new java.awt.Dimension(155, 155));

        lblInfoUsuario.setBackground(new java.awt.Color(255, 255, 0));
        lblInfoUsuario.setForeground(new java.awt.Color(255, 255, 0));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jLabel2)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel6)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel3)
                                    .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 234, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(cmbGenero, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 252, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(spnCopias, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel7))
                                .addGap(0, 50, Short.MAX_VALUE)))
                        .addContainerGap())))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(82, 82, 82)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblInfoUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAvatarUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel3)
                .addGap(18, 18, 18)
                .addComponent(txtTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel4)
                .addGap(18, 18, 18)
                .addComponent(cmbGenero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(spnCopias, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(19, 19, 19)
                .addComponent(lblAvatarUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblInfoUsuario, javax.swing.GroupLayout.DEFAULT_SIZE, 42, Short.MAX_VALUE))
        );

        jPanel1.add(jPanel3, java.awt.BorderLayout.WEST);

        jPanel4.setBackground(new java.awt.Color(24, 24, 27));
        jPanel4.setLayout(new java.awt.BorderLayout());

        jPanel5.setBackground(new java.awt.Color(24, 24, 27));
        jPanel5.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Buscar / Filtrar:");
        jPanel5.add(jLabel8);

        txtBuscarPelicula.setPreferredSize(new java.awt.Dimension(220, 26));
        txtBuscarPelicula.addActionListener(this::txtBuscarPeliculaActionPerformed);
        jPanel5.add(txtBuscarPelicula);

        cmbFiltroGenero.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "Documental", "Urbanismo", "Romance", "Acción", "Ciencia Ficción", "Entrevista" }));
        cmbFiltroGenero.addActionListener(this::cmbFiltroGeneroActionPerformed);
        jPanel5.add(cmbFiltroGenero);

        btnFiltrar.setText("Filtrar");
        btnFiltrar.addActionListener(this::btnFiltrarActionPerformed);
        jPanel5.add(btnFiltrar);

        jPanel4.add(jPanel5, java.awt.BorderLayout.NORTH);

        tblPeliculas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Código", "Título", "Género", "Precio", "Copias"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, true, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPeliculas.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPeliculasMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblPeliculas);

        jPanel4.add(jScrollPane2, java.awt.BorderLayout.CENTER);

        jPanel6.setBackground(new java.awt.Color(34, 34, 38));
        jPanel6.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnGuardarPelicula.setBackground(new java.awt.Color(245, 184, 0));
        btnGuardarPelicula.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnGuardarPelicula.setText("Guardar / Registrar");
        btnGuardarPelicula.addActionListener(this::btnGuardarPeliculaActionPerformed);
        jPanel6.add(btnGuardarPelicula);

        btnActualizarPelicula.setText("Modificar Seleccionada");
        btnActualizarPelicula.addActionListener(this::btnActualizarPeliculaActionPerformed);
        jPanel6.add(btnActualizarPelicula);

        btnEliminarPelicula.setText("Dar de Baja");
        btnEliminarPelicula.addActionListener(this::btnEliminarPeliculaActionPerformed);
        jPanel6.add(btnEliminarPelicula);

        btnLimpiarPelicula.setText("Limpiar Campos");
        btnLimpiarPelicula.addActionListener(this::btnLimpiarPeliculaActionPerformed);
        jPanel6.add(btnLimpiarPelicula);

        jPanel4.add(jPanel6, java.awt.BorderLayout.SOUTH);

        jPanel1.add(jPanel4, java.awt.BorderLayout.CENTER);

        jTabbedPane1.addTab("Catálogo de Cintas", jPanel1);

        jPanel2.setLayout(new java.awt.BorderLayout());

        jPanel7.setBackground(new java.awt.Color(34, 34, 38));
        jPanel7.setPreferredSize(new java.awt.Dimension(320, 500));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("MOSTRADOR DE RENTA");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("Cinta a rentar:");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("Nombre del cliente:");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setText("Teléfono (10 dígitos):");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setText("Fecha de Renta (dd/MM/yyyy):");

        cmbPeliculasRenta.addActionListener(this::cmbPeliculasRentaActionPerformed);

        txtNombreCliente.addActionListener(this::txtNombreClienteActionPerformed);

        txtTelefonoCliente.addActionListener(this::txtTelefonoClienteActionPerformed);

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(255, 255, 255));
        jLabel14.setText("Total a Cobrar:");

        lblMontoRenta.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblMontoRenta.setForeground(new java.awt.Color(245, 184, 0));
        lblMontoRenta.setText("$ 0.00");

        btnRegistrarRenta.setBackground(new java.awt.Color(245, 184, 0));
        btnRegistrarRenta.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRegistrarRenta.setText("Confirmar Renta");
        btnRegistrarRenta.addActionListener(this::btnRegistrarRentaActionPerformed);

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(624, 624, 624))
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel10)
                            .addComponent(jLabel11)
                            .addComponent(txtNombreCliente, javax.swing.GroupLayout.DEFAULT_SIZE, 246, Short.MAX_VALUE)
                            .addComponent(jLabel12)
                            .addComponent(txtTelefonoCliente, javax.swing.GroupLayout.DEFAULT_SIZE, 246, Short.MAX_VALUE)
                            .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtFechaRenta, javax.swing.GroupLayout.DEFAULT_SIZE, 246, Short.MAX_VALUE)
                            .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(btnRegistrarRenta)
                                .addGroup(jPanel7Layout.createSequentialGroup()
                                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(lblMontoRenta, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(cmbPeliculasRenta, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbPeliculasRenta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtNombreCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel12)
                .addGap(12, 12, 12)
                .addComponent(txtTelefonoCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtFechaRenta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(lblMontoRenta))
                .addGap(28, 28, 28)
                .addComponent(btnRegistrarRenta)
                .addContainerGap(319, Short.MAX_VALUE))
        );

        jPanel2.add(jPanel7, java.awt.BorderLayout.WEST);

        jPanel8.setLayout(new java.awt.BorderLayout());

        tblRentas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Renta", "Cinta", "Cliente", "Teléfono", "Fecha", "Monto", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblRentas.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblRentasMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblRentas);

        jPanel8.add(jScrollPane3, java.awt.BorderLayout.CENTER);

        jPanel2.add(jPanel8, java.awt.BorderLayout.CENTER);

        jPanel9.setBackground(new java.awt.Color(34, 34, 38));
        jPanel9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnMarcarDevuelta.setText("Registrar Devolución");
        btnMarcarDevuelta.addActionListener(this::btnMarcarDevueltaActionPerformed);
        jPanel9.add(btnMarcarDevuelta);

        btnEliminarRenta.setText("Cancelar Registro");
        btnEliminarRenta.addActionListener(this::btnEliminarRentaActionPerformed);
        jPanel9.add(btnEliminarRenta);

        jPanel2.add(jPanel9, java.awt.BorderLayout.SOUTH);

        jTabbedPane1.addTab("Control de Rentas", jPanel2);

        getContentPane().add(jTabbedPane1, java.awt.BorderLayout.CENTER);

        jMenu1.setText("Archivo");

        menuImportarCSV.setText("Importar CSV");
        menuImportarCSV.addActionListener(this::menuImportarCSVActionPerformed);
        jMenu1.add(menuImportarCSV);

        menuExportarCSV.setText("Exportar CSV");
        menuExportarCSV.addActionListener(this::menuExportarCSVActionPerformed);
        jMenu1.add(menuExportarCSV);

        menuRespaldo.setText("Crear Respaldo");
        menuRespaldo.addActionListener(this::menuRespaldoActionPerformed);
        jMenu1.add(menuRespaldo);

        menuSalir.setText("Salir");
        menuSalir.addActionListener(this::menuSalirActionPerformed);
        jMenu1.add(menuSalir);

        jMenuBar1.add(jMenu1);

        menuLimpiar.setText("Edición");

        menuBuscarReemplazar.setText("Buscar y Reemplazar (Regex)");
        menuBuscarReemplazar.addActionListener(this::menuBuscarReemplazarActionPerformed);
        menuLimpiar.add(menuBuscarReemplazar);

        menuLimpiarFormulario.setText("Limpiar Formulario");
        menuLimpiarFormulario.addActionListener(this::menuLimpiarFormularioActionPerformed);
        menuLimpiar.add(menuLimpiarFormulario);

        jMenuBar1.add(menuLimpiar);

        jMenu3.setText("Ayuda");

        menuAcercaDe.setText("Acerca de RandomPlay");
        menuAcercaDe.addActionListener(this::menuAcercaDeActionPerformed);
        jMenu3.add(menuAcercaDe);

        menuRestaurar.setText("Restaurar Respaldo");
        menuRestaurar.addActionListener(this::menuRestaurarActionPerformed);
        jMenu3.add(menuRestaurar);

        jMenuBar1.add(jMenu3);

        setJMenuBar(jMenuBar1);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void menuImportarCSVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuImportarCSVActionPerformed
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivoCSV = chooser.getSelectedFile();
            barraProgreso.setValue(0);
            TareaImportacion tarea = new TareaImportacion(archivoCSV, gestorPeliculas, barraProgreso, lblEstadoBarra, () -> {
                recargarTablaPeliculas("", "Todos");
                recargarComboPeliculasDisponibles();
            });
            tarea.execute();
        }
    }//GEN-LAST:event_menuImportarCSVActionPerformed

    private void menuExportarCSVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuExportarCSVActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("catalogo_random_play.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                java.util.ArrayList<Pelicula> lista = new java.util.ArrayList<>(gestorPeliculas.listarActivas());
                GestorArchivosUtil.exportarPeliculasCSV(lista, chooser.getSelectedFile().getAbsolutePath());
                lblEstadoBarra.setText("Catálogo exportado a CSV correctamente.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al exportar CSV: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_menuExportarCSVActionPerformed

    private void menuRespaldoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuRespaldoActionPerformed
        try {
        GestorArchivosUtil.respaldarArchivoBinario("datos/peliculas.dat", "respaldos/peliculas.bak");
        GestorArchivosUtil.respaldarArchivoBinario("datos/rentas.dat", "respaldos/rentas.bak");
        lblEstadoBarra.setText("Copia de seguridad creada en carpeta respaldos/.");
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Error al respaldar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
}
    }//GEN-LAST:event_menuRespaldoActionPerformed

    private void menuAcercaDeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuAcercaDeActionPerformed
        JOptionPane.showMessageDialog(this,
                "Random Play - Sistema de Gestión de Videoclub\n"
                + "Persistencia binaria RAF, Regex y Concurrencia Swing.\n\n"
                + "En caso de dudas llamar al siguiente número: +52 622 100 4474",
                "Acerca de Random Play",
                JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_menuAcercaDeActionPerformed

    private void txtTituloActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTituloActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTituloActionPerformed

    private void txtCodigoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCodigoActionPerformed

    private void txtBuscarPeliculaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarPeliculaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarPeliculaActionPerformed

    private void cmbFiltroGeneroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFiltroGeneroActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbFiltroGeneroActionPerformed

    private void btnGuardarPeliculaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarPeliculaActionPerformed
        String codigo = txtCodigo.getText().trim().toUpperCase();
        String titulo = txtTitulo.getText().trim();
        String genero = cmbGenero.getSelectedItem().toString();
        String sinopsis = txtSinopsis.getText().trim();
        String precioStr = txtPrecio.getText().trim();
        int copias = (Integer) spnCopias.getValue();

        if (codigo.isEmpty() || titulo.isEmpty() || precioStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Completa código, título y precio antes de guardar.", "Campos vacíos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double precio = Double.parseDouble(precioStr);
            Pelicula nueva = new Pelicula(0, codigo, titulo, genero, sinopsis, precio, copias, true);
            gestorPeliculas.agregar(nueva);

            recargarTablaPeliculas("", "Todos");
            recargarComboPeliculasDisponibles();
            limpiarFormularioPelicula();
            lblEstadoBarra.setText("Cinta registrada en archivo binario.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El precio debe ser un número válido (ej. 45.50).", "Formato inválido", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar en disco: " + ex.getMessage(), "Error RAF", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnGuardarPeliculaActionPerformed

    private void btnActualizarPeliculaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarPeliculaActionPerformed
        if (idPeliculaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona primero una cinta de la tabla.");
            return;
        }
        try {
            Pelicula editada = new Pelicula(
                idPeliculaSeleccionada,
                txtCodigo.getText().trim().toUpperCase(),
                txtTitulo.getText().trim(),
                cmbGenero.getSelectedItem().toString(),
                txtSinopsis.getText().trim(),
                Double.parseDouble(txtPrecio.getText().trim()),
                (Integer) spnCopias.getValue(),
                true
            );
            gestorPeliculas.modificar(editada);

            recargarTablaPeliculas("", "Todos");
            recargarComboPeliculasDisponibles();
            limpiarFormularioPelicula();
            lblEstadoBarra.setText("Registro actualizado correctamente.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar: " + ex.getMessage(), "Error RAF", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnActualizarPeliculaActionPerformed

    private void btnEliminarPeliculaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarPeliculaActionPerformed
        if (idPeliculaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una cinta de la tabla para dar de baja.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "¿Dar de baja esta cinta del catálogo?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                gestorPeliculas.eliminarLogico(idPeliculaSeleccionada);
                recargarTablaPeliculas("", "Todos");
                recargarComboPeliculasDisponibles();
                limpiarFormularioPelicula();
                lblEstadoBarra.setText("Cinta dada de baja correctamente.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage(), "Error RAF", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnEliminarPeliculaActionPerformed

    private void txtNombreClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreClienteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreClienteActionPerformed

    private void txtTelefonoClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelefonoClienteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTelefonoClienteActionPerformed

    private void btnRegistrarRentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarRentaActionPerformed
        
        String telefono = txtTelefonoCliente.getText().trim();
        String fecha = txtFechaRenta.getText().trim();
        String cliente = txtNombreCliente.getText().trim();
        

        // Validar exactamente 10 dígitos numéricos
        if (!telefono.matches("^\\d{10}$")) {
            JOptionPane.showMessageDialog(this,
                    "El número de celular debe tener exactamente 10 dígitos.",
                    "Teléfono inválido", JOptionPane.WARNING_MESSAGE);
            txtTelefonoCliente.requestFocus();
            return;
        }

        // Validar formato DD/MM/AAAA con días (01-31) y meses (01-12) válidos
        if (!fecha.matches("^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[0-2])/\\d{4}$")) {
            JOptionPane.showMessageDialog(this,
                    "La fecha debe tener el formato válido DD/MM/AAAA (ejemplo: 04/12/2026).",
                    "Fecha inválida", JOptionPane.WARNING_MESSAGE);
            txtFechaRenta.requestFocus();
            return;
        }
        
        Object seleccion = cmbPeliculasRenta.getSelectedItem();
        if (seleccion == null) {
            JOptionPane.showMessageDialog(this, "No hay cintas disponibles para rentar.");
            return;
        }
        String codigoCinta = seleccion.toString().split(" - ")[0].trim();


        if (cliente.isEmpty() || telefono.isEmpty() || fecha.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Completa los datos del cliente y la fecha.");
            return;
        }

        try {
            Pelicula cinta = gestorPeliculas.buscarPorCodigo(codigoCinta);
            if (cinta == null || cinta.getCopiasDisponibles() <= 0) {
                JOptionPane.showMessageDialog(this, "No hay copias disponibles de esta cinta.");
                return;
            }

            Renta nuevaRenta = new Renta(0, cinta.getCodigo(), cliente, telefono, fecha, cinta.getPrecioRenta(), false, true);
            gestorRentas.agregar(nuevaRenta);

            cinta.setCopiasDisponibles(cinta.getCopiasDisponibles() - 1);
            gestorPeliculas.modificar(cinta);

            txtNombreCliente.setText("");
            txtTelefonoCliente.setText("");
            recargarTablaRentas();
            recargarTablaPeliculas("", "Todos");
            recargarComboPeliculasDisponibles();
            lblEstadoBarra.setText("Renta registrada en rentas.dat y stock actualizado.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al registrar renta: " + ex.getMessage(), "Error RAF", JOptionPane.ERROR_MESSAGE);
        }
        
    // Limpiar formulario de renta tras guardar
        txtNombreCliente.setText("");
        txtTelefonoCliente.setText("");
        txtFechaRenta.setText("");
    }//GEN-LAST:event_btnRegistrarRentaActionPerformed

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        if (hiloAutoguardado != null && hiloAutoguardado.isAlive()) {
        hiloAutoguardado.detener();
    }
    }//GEN-LAST:event_formWindowClosing

    private void btnMarcarDevueltaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMarcarDevueltaActionPerformed
        if (idRentaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una renta activa en la tabla.");
            return;
        }
        try {
            Renta r = gestorRentas.buscarPorId(idRentaSeleccionada);
            if (r != null && !r.isDevuelta()) {
                r.setDevuelta(true);
                gestorRentas.modificar(r);

                Pelicula p = gestorPeliculas.buscarPorCodigo(r.getCodigoPelicula());
                if (p != null) {
                    p.setCopiasDisponibles(p.getCopiasDisponibles() + 1);
                    gestorPeliculas.modificar(p);
                }

                idRentaSeleccionada = -1;
                recargarTablaRentas();
                recargarTablaPeliculas("", "Todos");
                recargarComboPeliculasDisponibles();
                lblEstadoBarra.setText("Devolución registrada; copia reintegrada al inventario.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al devolver cinta: " + ex.getMessage(), "Error RAF", JOptionPane.ERROR_MESSAGE);
        }

        // En btnEliminarRentaActionPerformed (Cancelar / baja lógica de renta):
        if (idRentaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una renta de la tabla.");
            return;
        }
        try {
            gestorRentas.eliminarLogico(idRentaSeleccionada);
            idRentaSeleccionada = -1;
            recargarTablaRentas();
            lblEstadoBarra.setText("Registro de renta cancelado.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al cancelar renta: " + ex.getMessage(), "Error RAF", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnMarcarDevueltaActionPerformed

    private void tblPeliculasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPeliculasMouseClicked
        int fila = tblPeliculas.getSelectedRow();
        if (fila >= 0) {
            idPeliculaSeleccionada = Integer.parseInt(tblPeliculas.getValueAt(fila, 0).toString());
            try {
                Pelicula p = gestorPeliculas.buscarPorId(idPeliculaSeleccionada);
                if (p != null) {
                    txtCodigo.setText(p.getCodigo());
                    txtTitulo.setText(p.getTitulo());
                    cmbGenero.setSelectedItem(p.getGenero());
                    txtSinopsis.setText(p.getSinopsis());
                    txtPrecio.setText(String.valueOf(p.getPrecioRenta()));
                    spnCopias.setValue(p.getCopiasDisponibles());
                }
            } catch (Exception ex) {
                lblEstadoBarra.setText("Error al cargar detalles de la cinta.");
            }
        }
    }//GEN-LAST:event_tblPeliculasMouseClicked

    private void btnLimpiarPeliculaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarPeliculaActionPerformed
        limpiarFormularioPelicula();
    }//GEN-LAST:event_btnLimpiarPeliculaActionPerformed

    private void btnFiltrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarActionPerformed
        String texto = txtBuscarPelicula.getText().trim();
        String genero = cmbFiltroGenero.getSelectedItem() != null
                ? cmbFiltroGenero.getSelectedItem().toString()
                : "Todos";
        recargarTablaPeliculas(texto, genero);
    }//GEN-LAST:event_btnFiltrarActionPerformed

    private void cmbPeliculasRentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbPeliculasRentaActionPerformed
        actualizarMontoSeleccionado();
    }//GEN-LAST:event_cmbPeliculasRentaActionPerformed

    private void tblRentasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblRentasMouseClicked
        int fila = tblRentas.getSelectedRow();
        if (fila >= 0) {
            idRentaSeleccionada = Integer.parseInt(tblRentas.getValueAt(fila, 0).toString());
        }
    }//GEN-LAST:event_tblRentasMouseClicked

    private void btnEliminarRentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarRentaActionPerformed
        int fila = tblRentas.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una renta de la tabla para eliminar.");
            return;
        }

        int idRenta = Integer.parseInt(tblRentas.getValueAt(fila, 0).toString());
        String codigoPelicula = tblRentas.getValueAt(fila, 1).toString();
        String cliente = tblRentas.getValueAt(fila, 2).toString();

        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Seguro que deseas eliminar la renta #" + idRenta + " de " + cliente + "?",
                "Confirmar baja de renta",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Renta renta = gestorRentas.buscarPorId(idRenta);
            if (renta != null) {
                // Si la cinta seguía prestada (no devuelta), reponer la copia al catálogo
                if (!renta.isDevuelta()) {
                    Pelicula cinta = gestorPeliculas.buscarPorCodigo(codigoPelicula);
                    if (cinta != null) {
                        cinta.setCopiasDisponibles(cinta.getCopiasDisponibles() + 1);
                        gestorPeliculas.modificar(cinta);
                    }
                }

                // Baja lógica en rentas.dat (activa = false)
                gestorRentas.eliminarLogico(idRenta);

                recargarTablaRentas();
                recargarTablaPeliculas("", "Todos");
                recargarComboPeliculasDisponibles();
                lblEstadoBarra.setText("Renta #" + idRenta + " eliminada de rentas.dat.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al eliminar renta: " + ex.getMessage(),
                    "Error RAF",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnEliminarRentaActionPerformed

    private void menuRestaurarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuRestaurarActionPerformed
        int confirm = JOptionPane.showConfirmDialog(this, "¿Restaurar datos desde el respaldo? Se sobrescribirán los actuales.", "Restaurar", JOptionPane.YES_NO_OPTION);
    if (confirm == JOptionPane.YES_OPTION) {
        try {
            GestorArchivosUtil.respaldarArchivoBinario("respaldos/peliculas.bak", "datos/peliculas.dat");
            GestorArchivosUtil.respaldarArchivoBinario("respaldos/rentas.bak", "datos/rentas.dat");
            recargarTablaPeliculas("", "Todos");
            recargarComboPeliculasDisponibles();
            recargarTablaRentas();
            lblEstadoBarra.setText("Datos restaurados desde el respaldo.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al restaurar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    }//GEN-LAST:event_menuRestaurarActionPerformed

    private void menuSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuSalirActionPerformed
        formWindowClosing(null);
        System.exit(0);
    }//GEN-LAST:event_menuSalirActionPerformed

    private void menuBuscarReemplazarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuBuscarReemplazarActionPerformed
        DialogBusquedaReemplazo dialogo = new DialogBusquedaReemplazo(this, gestorPeliculas, () -> {
            recargarTablaPeliculas("", "Todos");
            recargarComboPeliculasDisponibles();
        });
        dialogo.setVisible(true);
    }//GEN-LAST:event_menuBuscarReemplazarActionPerformed

    private void menuLimpiarFormularioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuLimpiarFormularioActionPerformed
        limpiarFormularioPelicula();
        txtNombreCliente.setText("");
        txtTelefonoCliente.setText("");
        txtFechaRenta.setText("");
        idRentaSeleccionada = -1;
        tblRentas.clearSelection();
        lblEstadoBarra.setText("Formularios limpiados.");
    }//GEN-LAST:event_menuLimpiarFormularioActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JProgressBar barraProgreso;
    private javax.swing.JButton btnActualizarPelicula;
    private javax.swing.JButton btnEliminarPelicula;
    private javax.swing.JButton btnEliminarRenta;
    private javax.swing.JButton btnFiltrar;
    private javax.swing.JButton btnGuardarPelicula;
    private javax.swing.JButton btnLimpiarPelicula;
    private javax.swing.JButton btnMarcarDevuelta;
    private javax.swing.JButton btnRegistrarRenta;
    private javax.swing.JComboBox<String> cmbFiltroGenero;
    private javax.swing.JComboBox<String> cmbGenero;
    private javax.swing.JComboBox<String> cmbPeliculasRenta;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu3;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lblAvatarUsuario;
    private javax.swing.JLabel lblEstadoBarra;
    private javax.swing.JLabel lblEstadoBarra1;
    private javax.swing.JLabel lblInfoUsuario;
    private javax.swing.JLabel lblMontoRenta;
    private javax.swing.JMenuItem menuAcercaDe;
    private javax.swing.JMenuItem menuBuscarReemplazar;
    private javax.swing.JMenuItem menuExportarCSV;
    private javax.swing.JMenuItem menuImportarCSV;
    private javax.swing.JMenu menuLimpiar;
    private javax.swing.JMenuItem menuLimpiarFormulario;
    private javax.swing.JMenuItem menuRespaldo;
    private javax.swing.JMenuItem menuRestaurar;
    private javax.swing.JMenuItem menuSalir;
    private javax.swing.JSpinner spnCopias;
    private javax.swing.JTable tblPeliculas;
    private javax.swing.JTable tblRentas;
    private javax.swing.JTextField txtBuscarPelicula;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtFechaRenta;
    private javax.swing.JTextField txtNombreCliente;
    private javax.swing.JTextField txtPrecio;
    private javax.swing.JTextArea txtSinopsis;
    private javax.swing.JTextField txtTelefonoCliente;
    private javax.swing.JTextField txtTitulo;
    // End of variables declaration//GEN-END:variables

}
