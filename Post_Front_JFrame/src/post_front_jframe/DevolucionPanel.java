package post_front_jframe;

import com.pos.dto.DetalleDevolucionDTO;
import com.pos.dto.DevolucionDTO;
import com.pos.dto.ProductoDTO;
import com.pos.service.DevolucionService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Panel de Devoluciones.
 * - HISTORIAL: lista DevolucionDTO con detalles.
 * - NUEVA DEVOLUCION: carga ítems de una venta y procesa la devolución parcial o total.
 */
public class DevolucionPanel extends javax.swing.JPanel {

    private final DevolucionService devolucionService = new DevolucionService();

    // CardLayout interno para alternar entre historial y formulario
    private final CardLayout localCard = new CardLayout();
    private final JPanel pnlContenedor = new JPanel(localCard);

    // Componentes del historial
    private JTable tblDevoluciones;
    private DefaultTableModel modelDevoluciones;
    private JTextField txtBuscarId;

    // ID del usuario activo (se pasa desde MainFrame)
    private final Integer usuarioId;

    public DevolucionPanel(Integer usuarioId) {
        this.usuarioId = usuarioId;
        setLayout(new BorderLayout());
        setOpaque(false);
        initHistorialUI();
        initFormularioUI();
        add(pnlContenedor, BorderLayout.CENTER);
        cargarHistorial();
    }

    // =====================================================================
    // HISTORIAL DE DEVOLUCIONES
    // =====================================================================

    /**
     * Construye el panel del historial de devoluciones con tabla y botones CRUD.
     */
    private void initHistorialUI() {
        JPanel pnlIndex = new JPanel(new BorderLayout(15, 15));
        pnlIndex.setOpaque(false);
        pnlIndex.setBorder(new EmptyBorder(10, 10, 10, 10));

        // ---- Encabezado ----
        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setOpaque(false);

        JPanel pnlTitulo = new JPanel(new BorderLayout());
        pnlTitulo.setOpaque(false);
        JLabel lblTitle = new JLabel("Devoluciones");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        JLabel lblDesc = new JLabel("Historial de devoluciones procesadas. Gestiona reembolsos y restauraciones de stock.");
        lblDesc.setFont(UITheme.FONT_SUBTITLE);
        lblDesc.setForeground(UITheme.TEXT_MUTED);
        pnlTitulo.add(lblTitle, BorderLayout.NORTH);
        pnlTitulo.add(lblDesc, BorderLayout.SOUTH);

        // Botón Nueva Devolución
        JButton btnNueva = UITheme.createButton("+ Nueva Devolución", UITheme.COLOR_SUCCESS, Color.WHITE, 170, 35);
        btnNueva.addActionListener(e -> localCard.show(pnlContenedor, "FORMULARIO"));

        JPanel pnlAccHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlAccHeader.setOpaque(false);
        pnlAccHeader.add(btnNueva);

        pnlTop.add(pnlTitulo, BorderLayout.WEST);
        pnlTop.add(pnlAccHeader, BorderLayout.EAST);

        // ---- Barra de búsqueda ----
        JPanel pnlBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        pnlBusqueda.setOpaque(false);
        JLabel lblBuscar = new JLabel("Buscar Devolución #ID:");
        lblBuscar.setFont(UITheme.FONT_BOLD_TEXT);
        txtBuscarId = UITheme.createTextField();
        txtBuscarId.setPreferredSize(new Dimension(180, 32));
        JButton btnBuscar = UITheme.createButton("Buscar", UITheme.COLOR_BORDER_HOVER, Color.WHITE, 90, 32);
        btnBuscar.addActionListener(e -> cargarHistorial());
        JButton btnLimpiar = UITheme.createButton("Ver Todos", new Color(243, 244, 246), UITheme.TEXT_PRIMARY, 90, 32);
        btnLimpiar.setBorder(new LineBorder(UITheme.COLOR_BORDER, 1, true));
        btnLimpiar.addActionListener(e -> { txtBuscarId.setText(""); cargarHistorial(); });
        pnlBusqueda.add(lblBuscar);
        pnlBusqueda.add(txtBuscarId);
        pnlBusqueda.add(btnBuscar);
        pnlBusqueda.add(btnLimpiar);

        // ---- Tabla ----
        JPanel pnlCard = UITheme.createCardPanel();
        modelDevoluciones = new DefaultTableModel(
                new String[]{"ID", "Venta ID", "Fecha", "Motivo", "Total Devuelto", "Usuario"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblDevoluciones = new JTable(modelDevoluciones);
        UITheme.styleTable(tblDevoluciones);
        tblDevoluciones.getColumnModel().getColumn(0).setMaxWidth(60);
        tblDevoluciones.getColumnModel().getColumn(1).setMaxWidth(80);

        pnlCard.add(new JScrollPane(tblDevoluciones), BorderLayout.CENTER);

        // ---- Acciones de la tabla ----
        JPanel pnlAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        pnlAcciones.setOpaque(false);

        JButton btnDetalle = UITheme.createButton("Ver Detalle", new Color(243, 244, 246), UITheme.TEXT_PRIMARY, 110, 32);
        btnDetalle.setBorder(new LineBorder(UITheme.COLOR_BORDER, 1, true));
        btnDetalle.addActionListener(e -> verDetalle());

        pnlAcciones.add(btnDetalle);
        pnlCard.add(pnlAcciones, BorderLayout.SOUTH);

        // ---- Ensamble ----
        JPanel pnlCentro = new JPanel(new BorderLayout(0, 10));
        pnlCentro.setOpaque(false);
        pnlCentro.add(pnlBusqueda, BorderLayout.NORTH);
        pnlCentro.add(pnlCard, BorderLayout.CENTER);

        pnlIndex.add(pnlTop, BorderLayout.NORTH);
        pnlIndex.add(pnlCentro, BorderLayout.CENTER);

        pnlContenedor.add(pnlIndex, "HISTORIAL");
    }

    // =====================================================================
    // FORMULARIO — NUEVA DEVOLUCIÓN
    // =====================================================================

    /**
     * Construye el formulario para procesar una nueva devolución.
     * El cajero ingresa el ID de venta, carga los ítems y selecciona cantidades.
     */
    private void initFormularioUI() {
        JPanel pnlForm = new JPanel(new BorderLayout(15, 15));
        pnlForm.setOpaque(false);
        pnlForm.setBorder(new EmptyBorder(10, 10, 10, 10));

        // ---- Encabezado ----
        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setOpaque(false);

        JButton btnVolver = UITheme.createButton("← Volver al Historial", new Color(243, 244, 246), UITheme.TEXT_PRIMARY, 165, 32);
        btnVolver.setBorder(new LineBorder(UITheme.COLOR_BORDER, 1, true));
        btnVolver.addActionListener(e -> localCard.show(pnlContenedor, "HISTORIAL"));
        pnlTop.add(btnVolver, BorderLayout.WEST);

        JLabel lblTitleForm = new JLabel("Nueva Devolución", SwingConstants.RIGHT);
        lblTitleForm.setFont(UITheme.FONT_TITLE);
        lblTitleForm.setForeground(UITheme.TEXT_PRIMARY);
        pnlTop.add(lblTitleForm, BorderLayout.EAST);

        // ---- Cuerpo del formulario ----
        JPanel pnlBody = UITheme.createCardPanel();
        pnlBody.setLayout(new BorderLayout(10, 10));
        pnlBody.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Fila: ID de Venta + botón Cargar
        JPanel pnlVentaSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlVentaSearch.setOpaque(false);

        JLabel lblVentaId = new JLabel("ID de Venta:");
        lblVentaId.setFont(UITheme.FONT_BOLD_TEXT);
        JTextField txtVentaId = UITheme.createTextField();
        txtVentaId.setPreferredSize(new Dimension(120, 34));

        JButton btnCargar = UITheme.createButton("Cargar Venta", UITheme.COLOR_BORDER_HOVER, Color.WHITE, 130, 34);

        pnlVentaSearch.add(lblVentaId);
        pnlVentaSearch.add(txtVentaId);
        pnlVentaSearch.add(btnCargar);

        // Motivo
        JPanel pnlMotivo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlMotivo.setOpaque(false);
        JLabel lblMotivo = new JLabel("Motivo:");
        lblMotivo.setFont(UITheme.FONT_BOLD_TEXT);
        JTextField txtMotivo = UITheme.createTextField();
        txtMotivo.setPreferredSize(new Dimension(400, 34));
        pnlMotivo.add(lblMotivo);
        pnlMotivo.add(txtMotivo);

        JPanel pnlInputs = new JPanel(new GridLayout(2, 1, 0, 8));
        pnlInputs.setOpaque(false);
        pnlInputs.add(pnlVentaSearch);
        pnlInputs.add(pnlMotivo);

        // Tabla de ítems de la venta (editable en columna "Cantidad Devuelta")
        DefaultTableModel modelItems = new DefaultTableModel(
                new String[]{"Producto ID", "Producto", "Comprado", "Devolver (editar)"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return c == 3; }
        };
        JTable tblItems = new JTable(modelItems);
        UITheme.styleTable(tblItems);
        tblItems.getColumnModel().getColumn(0).setMaxWidth(90);
        tblItems.getColumnModel().getColumn(2).setMaxWidth(80);

        JScrollPane scrollItems = new JScrollPane(tblItems);
        scrollItems.setBorder(new LineBorder(UITheme.COLOR_BORDER, 1, true));

        // Botón procesar devolución
        JPanel pnlProcesar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        pnlProcesar.setOpaque(false);
        JButton btnProcesar = UITheme.createButton("Procesar Devolución", UITheme.COLOR_DANGER, Color.WHITE, 190, 36);

        // Listener: cargar ítems de la venta desde el backend
        btnCargar.addActionListener(e -> {
            String txtId = txtVentaId.getText().trim();
            if (txtId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese el ID de la venta.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                Integer ventaId = Integer.parseInt(txtId);
                btnCargar.setEnabled(false);
                new Thread(() -> {
                    try {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> form = devolucionService.cargarFormularioDevolucion(ventaId);
                        SwingUtilities.invokeLater(() -> {
                            modelItems.setRowCount(0);
                            if (form == null || form.isEmpty()) {
                                JOptionPane.showMessageDialog(this, "No se encontró la venta #" + ventaId, "Error", JOptionPane.ERROR_MESSAGE);
                                btnCargar.setEnabled(true);
                                return;
                            }
                            // Los ítems vienen en "detalles" o "items" según el backend
                            Object detallesObj = form.getOrDefault("detalles", form.get("items"));
                            if (detallesObj instanceof List) {
                                @SuppressWarnings("unchecked")
                                List<Map<String, Object>> detalles = (List<Map<String, Object>>) detallesObj;
                                for (Map<String, Object> d : detalles) {
                                    Object prodId = d.getOrDefault("productoId", d.get("producto_id"));
                                    Object prodNom = d.getOrDefault("nombreProducto", d.getOrDefault("producto", "Producto"));
                                    Object cant = d.getOrDefault("cantidad", 0);
                                    modelItems.addRow(new Object[]{prodId, prodNom, cant, 0});
                                }
                            }
                            btnCargar.setEnabled(true);
                        });
                    } catch (Exception ex) {
                        SwingUtilities.invokeLater(() -> {
                            JOptionPane.showMessageDialog(this, "Error al cargar la venta: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                            btnCargar.setEnabled(true);
                        });
                    }
                }).start();
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "El ID de venta debe ser numérico.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Listener: procesar devolución enviando cantidades al backend
        btnProcesar.addActionListener(e -> {
            String txtId = txtVentaId.getText().trim();
            String motivo = txtMotivo.getText().trim();
            if (txtId.isEmpty() || modelItems.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Carga primero la venta.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (motivo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese el motivo de la devolución.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Construir mapa productoId -> cantidadDevuelta
            Map<Integer, Integer> cantidades = new HashMap<>();
            boolean alguno = false;
            for (int i = 0; i < modelItems.getRowCount(); i++) {
                Object prodIdObj = modelItems.getValueAt(i, 0);
                Object cantObj = modelItems.getValueAt(i, 3);
                int prodId = prodIdObj instanceof Integer ? (Integer) prodIdObj : Integer.parseInt(prodIdObj.toString());
                int cantDev = cantObj instanceof Integer ? (Integer) cantObj : Integer.parseInt(cantObj.toString());
                if (cantDev > 0) {
                    cantidades.put(prodId, cantDev);
                    alguno = true;
                }
            }
            if (!alguno) {
                JOptionPane.showMessageDialog(this, "Ingrese al menos una cantidad a devolver.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "¿Confirmar la devolución de la venta #" + txtId + "?\nEl stock será restaurado automáticamente.",
                    "Confirmar Devolución", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            Integer ventaId = Integer.parseInt(txtId);
            btnProcesar.setEnabled(false);
            new Thread(() -> {
                try {
                    Integer devId = devolucionService.procesar(ventaId, usuarioId, cantidades, motivo);
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this,
                                "Devolución #" + devId + " procesada correctamente.\nEl stock ha sido restaurado.",
                                "Éxito", JOptionPane.INFORMATION_MESSAGE);
                        txtVentaId.setText("");
                        txtMotivo.setText("");
                        modelItems.setRowCount(0);
                        btnProcesar.setEnabled(true);
                        cargarHistorial();
                        localCard.show(pnlContenedor, "HISTORIAL");
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this, "Error al procesar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        btnProcesar.setEnabled(true);
                    });
                }
            }).start();
        });

        pnlProcesar.add(btnProcesar);

        pnlBody.add(pnlInputs, BorderLayout.NORTH);
        pnlBody.add(scrollItems, BorderLayout.CENTER);
        pnlBody.add(pnlProcesar, BorderLayout.SOUTH);

        pnlForm.add(pnlTop, BorderLayout.NORTH);
        pnlForm.add(pnlBody, BorderLayout.CENTER);

        pnlContenedor.add(pnlForm, "FORMULARIO");
    }

    // =====================================================================
    // MÉTODOS DE DATOS
    // =====================================================================

    /**
     * Carga el historial de devoluciones del backend y puebla la tabla.
     */
    private void cargarHistorial() {
        new Thread(() -> {
            try {
                List<DevolucionDTO> lista = devolucionService.listar(1, 100);
                SwingUtilities.invokeLater(() -> {
                    modelDevoluciones.setRowCount(0);
                    for (DevolucionDTO d : lista) {
                        String usuario = d.getUsuario() != null ? d.getUsuario().getName() : "—";
                        modelDevoluciones.addRow(new Object[]{
                                d.getId(),
                                d.getVentaId(),
                                d.getFecha(),
                                d.getMotivo(),
                                "S/ " + d.getTotalDevuelto(),
                                usuario
                        });
                    }
                });
            } catch (Exception ignore) {}
        }).start();
    }

    /**
     * Muestra un diálogo con los detalles de la devolución seleccionada.
     */
    private void verDetalle() {
        int row = tblDevoluciones.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una devolución de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Integer id = (Integer) tblDevoluciones.getValueAt(row, 0);

        new Thread(() -> {
            try {
                DevolucionDTO dev = devolucionService.findById(id).orElse(null);
                SwingUtilities.invokeLater(() -> {
                    if (dev == null) {
                        JOptionPane.showMessageDialog(this, "No se encontró la devolución.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Detalle Devolución #" + id, true);
                    dlg.setSize(580, 420);
                    dlg.setLocationRelativeTo(this);
                    dlg.setLayout(new BorderLayout(10, 10));

                    DefaultTableModel modelDet = new DefaultTableModel(
                            new String[]{"Producto", "Cantidad Devuelta", "Precio U.", "Subtotal"}, 0
                    ) {
                        @Override
                        public boolean isCellEditable(int r, int c) { return false; }
                    };
                    JTable tblDet = new JTable(modelDet);
                    UITheme.styleTable(tblDet);

                    if (dev.getDetalles() != null) {
                        for (DetalleDevolucionDTO det : dev.getDetalles()) {
                            String nomProd = det.getProducto() != null ? det.getProducto().getNombre() : "ID: " + det.getProductoId();
                            modelDet.addRow(new Object[]{
                                    nomProd,
                                    det.getCantidad(),
                                    "S/ " + det.getPrecioUnitario(),
                                    "S/ " + det.getSubtotal()
                            });
                        }
                    }

                    JPanel pnlInfo = new JPanel(new GridLayout(2, 3, 10, 5));
                    pnlInfo.setBorder(new EmptyBorder(12, 12, 8, 12));
                    pnlInfo.add(new JLabel("Venta ID: #" + dev.getVentaId()));
                    pnlInfo.add(new JLabel("Fecha: " + dev.getFecha()));
                    pnlInfo.add(new JLabel("Total Devuelto: " + dev.getTotalFormateado()));
                    pnlInfo.add(new JLabel("Motivo: " + dev.getMotivo()));
                    String usuNom = dev.getUsuario() != null ? dev.getUsuario().getName() : "—";
                    pnlInfo.add(new JLabel("Procesado por: " + usuNom));

                    dlg.add(pnlInfo, BorderLayout.NORTH);
                    dlg.add(new JScrollPane(tblDet), BorderLayout.CENTER);

                    JButton btnCerrar = UITheme.createButton("Cerrar", new Color(243, 244, 246), UITheme.TEXT_PRIMARY, 90, 30);
                    btnCerrar.setBorder(new LineBorder(UITheme.COLOR_BORDER, 1, true));
                    btnCerrar.addActionListener(ev -> dlg.dispose());
                    JPanel pnlClose = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                    pnlClose.add(btnCerrar);
                    dlg.add(pnlClose, BorderLayout.SOUTH);

                    dlg.setVisible(true);
                });
            } catch (Exception ignore) {}
        }).start();
    }
}
