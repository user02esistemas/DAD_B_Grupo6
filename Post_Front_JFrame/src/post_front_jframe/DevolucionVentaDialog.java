package post_front_jframe;

import com.pos.dto.DetalleVentaDTO;
import com.pos.dto.VentaDTO;
import com.pos.service.DevolucionService;
import com.pos.service.VentaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DevolucionVentaDialog — Diálogo modal para procesar la devolución de productos
 * desde una venta específica, fiel al flujo de Laravel (devolucion/create.blade.php).
 *
 * Flujo:
 *   1. Carga los detalles de la venta desde el backend (VentaService).
 *   2. Muestra tabla con: Producto | Vendido | Ya Devuelta | A Devolver (editable) | Precio U. | Subtotal
 *   3. Calcula el total a devolver en tiempo real al editar la columna "A Devolver".
 *   4. Al confirmar, llama a DevolucionService.procesar(...) y restaura el stock.
 */
public class DevolucionVentaDialog extends JDialog {

    // Índices de columnas en la tabla (para referencia clara)
    private static final int COL_PRODUCTO    = 0;
    private static final int COL_VENDIDO     = 1;
    private static final int COL_DEVUELTA    = 2;
    private static final int COL_A_DEVOLVER  = 3;  // Editable
    private static final int COL_PRECIO_U    = 4;
    private static final int COL_SUBTOTAL    = 5;

    private final VentaService ventaService = new VentaService();
    private final DevolucionService devolucionService = new DevolucionService();

    private final Integer ventaId;
    private final Integer usuarioId;

    private DefaultTableModel modelDetalles;
    private JLabel lblTotalADevolver;
    private JTextField txtMotivo;
    private JButton btnConfirmar;

    // Mapa auxiliar: fila → productoId (para construir el payload)
    private final Map<Integer, Integer> filaAProductoId = new HashMap<>();

    /**
     * Constructor principal.
     *
     * @param parent    Frame padre para centrar el diálogo
     * @param ventaId   ID de la venta desde la cual se realiza la devolución
     * @param usuarioId ID del usuario activo que procesa la devolución
     */
    public DevolucionVentaDialog(Frame parent, Integer ventaId, Integer usuarioId) {
        super(parent, "Realizar Devolución — Venta #" + ventaId, true);
        this.ventaId = ventaId;
        this.usuarioId = usuarioId;

        setSize(820, 550);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(0, 0));
        setResizable(false);

        initUI();
        cargarDetallesVenta();
    }

    // =====================================================================
    // CONSTRUCCIÓN DE LA UI
    // =====================================================================

    private void initUI() {
        // ---- Header del diálogo ----
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(30, 58, 138));
        pnlHeader.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel lblTitulo = new JLabel("Realizar Devolución");
        lblTitulo.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSubtitulo = new JLabel("Venta #" + ventaId + " — Selecciona los productos y cantidades a devolver");
        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        lblSubtitulo.setForeground(new Color(186, 230, 253));

        JPanel pnlTitulos = new JPanel(new BorderLayout(0, 4));
        pnlTitulos.setOpaque(false);
        pnlTitulos.add(lblTitulo, BorderLayout.NORTH);
        pnlTitulos.add(lblSubtitulo, BorderLayout.SOUTH);

        pnlHeader.add(pnlTitulos, BorderLayout.WEST);
        add(pnlHeader, BorderLayout.NORTH);

        // ---- Tabla de productos de la venta ----
        modelDetalles = new DefaultTableModel(
                new String[]{"Producto", "Vendido", "Ya Devuelta", "A Devolver ✎", "Precio U.", "Subtotal Dev."},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                // Solo la columna "A Devolver" es editable
                return col == COL_A_DEVOLVER;
            }

            @Override
            public Class<?> getColumnClass(int col) {
                if (col == COL_A_DEVOLVER) return Integer.class;
                return String.class;
            }
        };

        JTable tblDetalles = new JTable(modelDetalles);
        UITheme.styleTable(tblDetalles);
        tblDetalles.setRowHeight(38);

        // Anchos de columnas
        tblDetalles.getColumnModel().getColumn(COL_PRODUCTO).setPreferredWidth(220);
        tblDetalles.getColumnModel().getColumn(COL_VENDIDO).setMaxWidth(80);
        tblDetalles.getColumnModel().getColumn(COL_DEVUELTA).setMaxWidth(90);
        tblDetalles.getColumnModel().getColumn(COL_A_DEVOLVER).setMaxWidth(110);
        tblDetalles.getColumnModel().getColumn(COL_PRECIO_U).setMaxWidth(100);
        tblDetalles.getColumnModel().getColumn(COL_SUBTOTAL).setMaxWidth(120);

        // Resaltar columna editable con fondo amarillo claro
        tblDetalles.getColumnModel().getColumn(COL_A_DEVOLVER).setCellRenderer(
                (table, value, isSelected, hasFocus, row, column) -> {
                    JLabel lbl = new JLabel(value != null ? value.toString() : "0", SwingConstants.CENTER);
                    lbl.setOpaque(true);
                    lbl.setFont(UITheme.FONT_BOLD_TEXT);
                    lbl.setBackground(isSelected ? new Color(254, 243, 199) : new Color(255, 251, 235));
                    lbl.setForeground(new Color(146, 64, 14));
                    lbl.setBorder(new LineBorder(new Color(253, 230, 138), 1));
                    return lbl;
                }
        );

        // Listener: recalcular subtotal y total al editar "A Devolver"
        modelDetalles.addTableModelListener(e -> {
            if (e.getType() == TableModelEvent.UPDATE && e.getColumn() == COL_A_DEVOLVER) {
                recalcularFila(e.getFirstRow());
                recalcularTotal();
            }
        });

        JScrollPane scroll = UITheme.createScrollPane(tblDetalles);
        scroll.setBorder(new LineBorder(UITheme.COLOR_BORDER, 1));
        add(scroll, BorderLayout.CENTER);

        // ---- Footer: Motivo + Total + Botones ----
        JPanel pnlFooter = new JPanel(new BorderLayout(15, 0));
        pnlFooter.setBorder(new EmptyBorder(12, 20, 16, 20));
        pnlFooter.setBackground(new Color(249, 250, 251));

        // Motivo (izquierda)
        JPanel pnlMotivo = new JPanel(new BorderLayout(0, 5));
        pnlMotivo.setOpaque(false);
        JLabel lblMotivo = new JLabel("Motivo de la devolución (opcional):");
        lblMotivo.setFont(UITheme.FONT_BOLD_TEXT);
        lblMotivo.setForeground(UITheme.TEXT_PRIMARY);
        txtMotivo = UITheme.createTextField();
        txtMotivo.setPreferredSize(new Dimension(0, 34));
        pnlMotivo.add(lblMotivo, BorderLayout.NORTH);
        pnlMotivo.add(txtMotivo, BorderLayout.CENTER);

        // Total + Botones (derecha)
        JPanel pnlDerecha = new JPanel(new BorderLayout(0, 10));
        pnlDerecha.setOpaque(false);
        pnlDerecha.setPreferredSize(new Dimension(330, 115));

        // Total a devolver en tiempo real
        JPanel pnlTotal = new JPanel(new BorderLayout(0, 3));
        pnlTotal.setOpaque(false);
        JLabel lblTotalLabel = new JLabel("Total a Devolver:");
        lblTotalLabel.setFont(UITheme.FONT_BOLD_TEXT);
        lblTotalLabel.setForeground(UITheme.TEXT_MUTED);
        lblTotalLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        lblTotalADevolver = new JLabel("S/ 0.00");
        lblTotalADevolver.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 28));
        lblTotalADevolver.setForeground(new Color(37, 99, 235));
        lblTotalADevolver.setHorizontalAlignment(SwingConstants.RIGHT);

        pnlTotal.add(lblTotalLabel, BorderLayout.NORTH);
        pnlTotal.add(lblTotalADevolver, BorderLayout.CENTER);

        // Botones de acción
        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlBotones.setOpaque(false);

        JButton btnCancelar = UITheme.createButton("Cancelar", new Color(243, 244, 246), UITheme.TEXT_PRIMARY, 100, 36);
        btnCancelar.setBorder(new LineBorder(UITheme.COLOR_BORDER, 1, true));
        btnCancelar.addActionListener(e -> dispose());

        btnConfirmar = UITheme.createButton("Confirmar Devolución", new Color(37, 99, 235), Color.WHITE, 185, 36);
        btnConfirmar.addActionListener(e -> procesarDevolucion());

        pnlBotones.add(btnCancelar);
        pnlBotones.add(btnConfirmar);

        pnlDerecha.add(pnlTotal, BorderLayout.CENTER);
        pnlDerecha.add(pnlBotones, BorderLayout.SOUTH);

        pnlFooter.add(pnlMotivo, BorderLayout.CENTER);
        pnlFooter.add(pnlDerecha, BorderLayout.EAST);

        add(pnlFooter, BorderLayout.SOUTH);
    }

    // =====================================================================
    // CARGA DE DATOS
    // =====================================================================

    /**
     * Carga los detalles de la venta desde el backend en un hilo secundario.
     * Puebla la tabla con: Producto, Vendido, Ya Devuelta, 0 (A Devolver), Precio U., Subtotal.
     */
    private void cargarDetallesVenta() {
        btnConfirmar.setEnabled(false);
        new Thread(() -> {
            try {
                VentaDTO venta = ventaService.findById(ventaId).orElse(null);
                SwingUtilities.invokeLater(() -> {
                    if (venta == null) {
                        JOptionPane.showMessageDialog(this,
                                "No se encontró la venta #" + ventaId, "Error", JOptionPane.ERROR_MESSAGE);
                        dispose();
                        return;
                    }

                    // Verificar que la venta no esté anulada (igual que Laravel)
                    if (venta.getEstado() != null && venta.getEstado().toString().equalsIgnoreCase("anulada")) {
                        JOptionPane.showMessageDialog(this,
                                "No se pueden realizar devoluciones de una venta anulada.",
                                "No permitido", JOptionPane.WARNING_MESSAGE);
                        dispose();
                        return;
                    }

                    List<DetalleVentaDTO> detalles = venta.getDetalles();
                    if (detalles == null || detalles.isEmpty()) {
                        JOptionPane.showMessageDialog(this,
                                "Esta venta no tiene productos registrados.",
                                "Sin detalles", JOptionPane.WARNING_MESSAGE);
                        dispose();
                        return;
                    }

                    modelDetalles.setRowCount(0);
                    filaAProductoId.clear();

                    for (int i = 0; i < detalles.size(); i++) {
                        DetalleVentaDTO d = detalles.get(i);
                        String nomProducto = d.getProducto() != null ? d.getProducto().getNombre() : "ID: " + d.getProductoId();
                        BigDecimal vendido     = d.getCantidad() != null ? d.getCantidad() : BigDecimal.ZERO;
                        BigDecimal yaDevuelta  = d.getCantidadDevuelta() != null ? d.getCantidadDevuelta() : BigDecimal.ZERO;
                        BigDecimal precioU     = d.getPrecioUnitario() != null ? d.getPrecioUnitario() : BigDecimal.ZERO;

                        modelDetalles.addRow(new Object[]{
                                nomProducto,
                                vendido.toPlainString(),
                                yaDevuelta.toPlainString(),
                                0,                              // A Devolver (editable, inicia en 0)
                                "S/ " + precioU.setScale(2, RoundingMode.HALF_UP),
                                "S/ 0.00"                       // Subtotal (se calcula al editar)
                        });
                        filaAProductoId.put(i, d.getProductoId());
                    }
                    btnConfirmar.setEnabled(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this,
                            "Error al cargar los detalles: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    dispose();
                });
            }
        }).start();
    }

    // =====================================================================
    // CÁLCULOS EN TIEMPO REAL (igual al JS calcularTotales() de Laravel)
    // =====================================================================

    /**
     * Recalcula el subtotal de una fila específica al cambiar "A Devolver".
     * Replica la lógica de calcularTotales() en devolucion/create.blade.php.
     *
     * @param row Índice de la fila modificada
     */
    private void recalcularFila(int row) {
        try {
            Object cantObj = modelDetalles.getValueAt(row, COL_A_DEVOLVER);
            int cantDev = cantObj instanceof Integer ? (Integer) cantObj : Integer.parseInt(cantObj.toString());
            
            // Restricción: No menor a 0
            if (cantDev < 0) {
                cantDev = 0;
                modelDetalles.setValueAt(0, row, COL_A_DEVOLVER);
            }

            // Restricción: No mayor a (Vendido - Ya Devuelta)
            double vendido = Double.parseDouble(modelDetalles.getValueAt(row, COL_VENDIDO).toString());
            double yaDevuelta = Double.parseDouble(modelDetalles.getValueAt(row, COL_DEVUELTA).toString());
            int maxPermitido = (int) (vendido - yaDevuelta);

            if (cantDev > maxPermitido) {
                cantDev = maxPermitido;
                modelDetalles.removeTableModelListener(modelDetalles.getTableModelListeners()[0]);
                modelDetalles.setValueAt(maxPermitido, row, COL_A_DEVOLVER);
                modelDetalles.addTableModelListener(e -> {
                    if (e.getType() == TableModelEvent.UPDATE && e.getColumn() == COL_A_DEVOLVER) {
                        recalcularFila(e.getFirstRow());
                        recalcularTotal();
                    }
                });
                JOptionPane.showMessageDialog(this,
                        "La cantidad a devolver excede el límite disponible (" + maxPermitido + ").",
                        "Límite Excedido", JOptionPane.WARNING_MESSAGE);
            }

            // Extraer precio unitario (formato "S/ X.XX")
            String precioStr = modelDetalles.getValueAt(row, COL_PRECIO_U).toString().replace("S/ ", "").trim();
            BigDecimal precio = new BigDecimal(precioStr);
            BigDecimal subtotal = precio.multiply(BigDecimal.valueOf(cantDev)).setScale(2, RoundingMode.HALF_UP);

            // Actualizar celda de subtotal sin disparar otro evento
            modelDetalles.removeTableModelListener(modelDetalles.getTableModelListeners()[0]);
            modelDetalles.setValueAt("S/ " + subtotal.toPlainString(), row, COL_SUBTOTAL);
            modelDetalles.addTableModelListener(e -> {
                if (e.getType() == TableModelEvent.UPDATE && e.getColumn() == COL_A_DEVOLVER) {
                    recalcularFila(e.getFirstRow());
                    recalcularTotal();
                }
            });
        } catch (Exception ignore) {}
    }

    /**
     * Suma todos los subtotales de la tabla y actualiza el label del total a devolver.
     */
    private void recalcularTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < modelDetalles.getRowCount(); i++) {
            try {
                String subStr = modelDetalles.getValueAt(i, COL_SUBTOTAL).toString()
                        .replace("S/ ", "").trim();
                total = total.add(new BigDecimal(subStr));
            } catch (Exception ignore) {}
        }
        lblTotalADevolver.setText("S/ " + total.setScale(2, RoundingMode.HALF_UP).toPlainString());
    }

    // =====================================================================
    // PROCESAMIENTO DE LA DEVOLUCIÓN
    // =====================================================================

    /**
     * Valida los datos, construye el mapa productoId→cantidad y llama a
     * devolucionService.procesar(...). Restaura el stock automáticamente en el backend.
     */
    private void procesarDevolucion() {
        // Construir mapa de cantidades a devolver (solo las > 0)
        Map<Integer, Integer> cantidades = new HashMap<>();
        boolean alguinaSeleccionada = false;

        for (int i = 0; i < modelDetalles.getRowCount(); i++) {
            Object cantObj = modelDetalles.getValueAt(i, COL_A_DEVOLVER);
            int cantDev = cantObj instanceof Integer ? (Integer) cantObj : 0;
            try { cantDev = Integer.parseInt(cantObj.toString()); } catch (Exception ignored) {}

            if (cantDev > 0) {
                Integer prodId = filaAProductoId.get(i);
                if (prodId != null) {
                    cantidades.put(prodId, cantDev);
                    alguinaSeleccionada = true;
                }
            }
        }

        // Validar: al menos 1 producto con cantidad > 0 (igual que Laravel)
        if (!alguinaSeleccionada) {
            JOptionPane.showMessageDialog(this,
                    "Debes especificar una cantidad para al menos un producto.",
                    "Error de Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String motivo = txtMotivo.getText().trim();
        String totalStr = lblTotalADevolver.getText();

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Confirmar la devolución de la Venta #" + ventaId + "?\n" +
                "Total a devolver: " + totalStr + "\n" +
                "El stock de los productos será restaurado automáticamente.",
                "Confirmar Devolución",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        btnConfirmar.setEnabled(false);
        btnConfirmar.setText("Procesando...");

        new Thread(() -> {
            try {
                // ORDEN CORRECTO: procesar(usuarioId, ventaId, cantidades, motivo)
                Integer devId = devolucionService.procesar(usuarioId, ventaId, cantidades, motivo);
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this,
                            "✅ Devolución #" + devId + " registrada correctamente.\n" +
                            "El stock ha sido restaurado.",
                            "Devolución Exitosa", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this,
                            "Error al procesar la devolución:\n" + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    btnConfirmar.setEnabled(true);
                    btnConfirmar.setText("Confirmar Devolución");
                });
            }
        }).start();
    }
}
