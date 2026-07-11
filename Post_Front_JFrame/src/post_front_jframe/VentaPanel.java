package post_front_jframe;

import com.pos.dto.ClienteDTO;
import com.pos.dto.ProductoDTO;
import com.pos.dto.VentaDTO;
import com.pos.dto.DetalleVentaDTO;
import com.pos.service.CatalogoService;
import com.pos.service.ProductoService;
import com.pos.service.VentaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Panel para la consulta de Historial de Ventas e ingreso al POS interactivo.
 */
public class VentaPanel extends javax.swing.JPanel {
    
    private final ProductoService productoService = new ProductoService();
    private final CatalogoService catalogoService = new CatalogoService();
    private final VentaService ventaService = new VentaService();

    // ID del usuario activo (para procesar devoluciones)
    private Integer usuarioId = 1; // valor por defecto

    private final CardLayout localCardLayout = new CardLayout();
    private final JPanel pnlContenedorPrincipal = new JPanel(localCardLayout);

    // Componentes del Historial (INDEX)
    private JTable tblVentas;
    private DefaultTableModel modelVentas;
    private JTextField txtBuscarHistorial;

    // Componentes del POS (CREATE)
    private final List<CartItem> cart = new ArrayList<>();
    private JTextField txtCodigoBarras;
    private JTextField txtBuscarNombre;
    private JTable tblCarrito;
    private DefaultTableModel modelCarrito;
    private JComboBox<ClienteItem> cbClientes;
    private JComboBox<String> cbMetodoPago;
    private JLabel lblTotalVenta;
    private JButton btnCobrar;
    private JButton btnCobrarImprimir;

    public VentaPanel() {
        this(1);
    }

    public VentaPanel(Integer usuarioId) {
        this.usuarioId = usuarioId;
        setLayout(new BorderLayout());
        setOpaque(false);
        pnlContenedorPrincipal.setOpaque(false);

        initHistorialUI();
        initPosUI();

        add(pnlContenedorPrincipal, BorderLayout.CENTER);
        cargarHistorial("");
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        UITheme.paintBackground(g, this);
    }

    private void initHistorialUI() {
        JPanel pnlIndex = new JPanel(new BorderLayout(15, 15));
        pnlIndex.setOpaque(false);
        pnlIndex.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setOpaque(false);
        JLabel lblTitle = new JLabel("Historial de Ventas");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        JLabel lblDesc = new JLabel("Registro histórico de las transacciones del punto de venta.");
        lblDesc.setFont(UITheme.FONT_SUBTITLE);
        lblDesc.setForeground(UITheme.TEXT_MUTED);
        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblDesc, BorderLayout.SOUTH);

        // Barra de acciones
        JPanel pnlAcciones = new JPanel(new BorderLayout());
        pnlAcciones.setOpaque(false);

        JPanel pnlFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlFiltros.setOpaque(false);
        pnlFiltros.add(new JLabel("Buscar:"));
        txtBuscarHistorial = UITheme.createTextField();
        txtBuscarHistorial.setPreferredSize(new Dimension(200, 32));
        pnlFiltros.add(txtBuscarHistorial);

        JButton btnBuscar = UITheme.createButton("Buscar", UITheme.COLOR_INDIGO, Color.WHITE, 90, 32);
        btnBuscar.addActionListener(e -> cargarHistorial(txtBuscarHistorial.getText().trim()));
        pnlFiltros.add(btnBuscar);

        JButton btnNuevaVenta = UITheme.createButton("Nueva Venta ➕", UITheme.COLOR_SUCCESS, Color.WHITE, 140, 32);
        btnNuevaVenta.addActionListener(e -> {
            vaciarCarrito();
            cargarClientes();
            localCardLayout.show(pnlContenedorPrincipal, "POS");
        });

        pnlAcciones.add(pnlFiltros, BorderLayout.WEST);
        pnlAcciones.add(btnNuevaVenta, BorderLayout.EAST);

        // Card Tabla de Ventas
        JPanel pnlTablaCard = UITheme.createCardPanel();
        modelVentas = new DefaultTableModel(new String[]{"ID", "Cliente", "Fecha / Hora", "Método Pago", "Total", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblVentas = new JTable(modelVentas);
        UITheme.styleTable(tblVentas);
        JScrollPane scroll = UITheme.createScrollPane(tblVentas);
        pnlTablaCard.add(scroll, BorderLayout.CENTER);

        // Botones de acciones del historial abajo
        JPanel pnlBotonesCrud = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        pnlBotonesCrud.setOpaque(false);

        JButton btnVer = UITheme.createButton("Ver Detalle", new Color(243, 244, 246), UITheme.TEXT_PRIMARY, 110, 32);
        btnVer.setBorder(new LineBorder(UITheme.COLOR_BORDER, 1, true));
        btnVer.addActionListener(e -> verDetalleVenta());
        pnlBotonesCrud.add(btnVer);

        JButton btnDevolver = UITheme.createButton("Devolver", new Color(217, 119, 6), Color.WHITE, 100, 32);
        btnDevolver.addActionListener(e -> devolverVentaSeleccionada());
        pnlBotonesCrud.add(btnDevolver);

        JButton btnAnular = UITheme.createButton("Anular Venta", UITheme.COLOR_DANGER, Color.WHITE, 120, 32);
        btnAnular.addActionListener(e -> anularVentaSeleccionada());
        pnlBotonesCrud.add(btnAnular);

        pnlTablaCard.add(pnlBotonesCrud, BorderLayout.SOUTH);

        JPanel pnlIndexGral = new JPanel();
        pnlIndexGral.setOpaque(false);
        pnlIndexGral.setLayout(new BoxLayout(pnlIndexGral, BoxLayout.Y_AXIS));
        pnlIndexGral.add(pnlHeader);
        pnlIndexGral.add(Box.createRigidArea(new Dimension(0, 15)));
        pnlIndexGral.add(pnlAcciones);
        pnlIndexGral.add(Box.createRigidArea(new Dimension(0, 15)));

        pnlIndex.add(pnlIndexGral, BorderLayout.NORTH);
        pnlIndex.add(pnlTablaCard, BorderLayout.CENTER);

        pnlContenedorPrincipal.add(pnlIndex, "HISTORIAL");
    }

    private void initPosUI() {
        JPanel pnlPOS = new JPanel(new BorderLayout(20, 0));
        pnlPOS.setOpaque(false);
        pnlPOS.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Sub-columna Izquierda
        JPanel panelIzquierdo = new JPanel(new BorderLayout(0, 15));
        panelIzquierdo.setOpaque(false);

        // Header del POS con botón Volver
        JPanel pnlHeaderPOS = new JPanel(new BorderLayout());
        pnlHeaderPOS.setOpaque(false);
        
        JButton btnVolver = UITheme.createButton("← Volver al Listado", new Color(243, 244, 246), UITheme.TEXT_PRIMARY, 160, 32);
        btnVolver.setBorder(new LineBorder(UITheme.COLOR_BORDER, 1, true));
        btnVolver.addActionListener(e -> {
            cargarHistorial("");
            localCardLayout.show(pnlContenedorPrincipal, "HISTORIAL");
        });
        pnlHeaderPOS.add(btnVolver, BorderLayout.WEST);

        JLabel lblTitlePOS = new JLabel("Punto de Venta (POS)  ", SwingConstants.RIGHT);
        lblTitlePOS.setFont(UITheme.FONT_TITLE);
        lblTitlePOS.setForeground(UITheme.TEXT_PRIMARY);
        pnlHeaderPOS.add(lblTitlePOS, BorderLayout.EAST);

        panelIzquierdo.add(pnlHeaderPOS, BorderLayout.NORTH);

        // Barra de búsqueda con 2 inputs redondeados
        JPanel panelBusqueda = new JPanel(new GridLayout(1, 2, 15, 0));
        panelBusqueda.setOpaque(false);
        panelBusqueda.setPreferredSize(new Dimension(0, 65));

        JPanel pnlBarCode = new JPanel(new BorderLayout(5, 5));
        pnlBarCode.setOpaque(false);
        pnlBarCode.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(UITheme.COLOR_BORDER, 1, true),
                "Lector Código de Barras", TitledBorder.LEFT, TitledBorder.TOP,
                UITheme.FONT_BOLD_TEXT, UITheme.COLOR_BORDER_HOVER
        ));
        txtCodigoBarras = UITheme.createTextField();
        txtCodigoBarras.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    escanearProducto();
                }
            }
        });
        pnlBarCode.add(txtCodigoBarras, BorderLayout.CENTER);

        JPanel pnlNombreSearch = new JPanel(new BorderLayout(5, 5));
        pnlNombreSearch.setOpaque(false);
        pnlNombreSearch.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(UITheme.COLOR_BORDER, 1, true),
                "Buscar Producto por Nombre", TitledBorder.LEFT, TitledBorder.TOP,
                UITheme.FONT_BOLD_TEXT, UITheme.COLOR_SUCCESS
        ));
        txtBuscarNombre = UITheme.createTextField();
        txtBuscarNombre.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    buscarProductoPorNombre();
                }
            }
        });
        pnlNombreSearch.add(txtBuscarNombre, BorderLayout.CENTER);

        panelBusqueda.add(pnlBarCode);
        panelBusqueda.add(pnlNombreSearch);
        panelIzquierdo.add(panelBusqueda, BorderLayout.CENTER);

        // Contenedor Carrito
        JPanel panelTabla = UITheme.createCardPanel();
        modelCarrito = new DefaultTableModel(new String[]{"ID", "Código", "Producto", "Cant.", "Precio U.", "Importe"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return c == 3; }
        };
        tblCarrito = new JTable(modelCarrito);
        UITheme.styleTable(tblCarrito);
        modelCarrito.addTableModelListener(e -> {
            if (e.getType() == javax.swing.event.TableModelEvent.UPDATE) {
                int row = e.getFirstRow();
                int col = e.getColumn();
                if (col == 3) {
                    actualizarCantidadCelda(row);
                }
            }
        });
        JScrollPane scrollTable = UITheme.createScrollPane(tblCarrito);
        panelTabla.add(scrollTable, BorderLayout.CENTER);

        JPanel panelAccionesTabla = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelAccionesTabla.setOpaque(false);
        JButton btnVaciar = UITheme.createButton("Vaciar Carrito", new Color(254, 242, 242), UITheme.COLOR_DANGER, 130, 32);
        btnVaciar.setBorder(new LineBorder(new Color(252, 165, 165), 1, true));
        btnVaciar.addActionListener(e -> vaciarCarrito());
        panelAccionesTabla.add(btnVaciar);
        panelTabla.add(panelAccionesTabla, BorderLayout.SOUTH);

        JPanel pnlIzquierdoCont = new JPanel(new BorderLayout(0, 15));
        pnlIzquierdoCont.setOpaque(false);
        pnlIzquierdoCont.add(panelIzquierdo, BorderLayout.NORTH);
        pnlIzquierdoCont.add(panelTabla, BorderLayout.CENTER);

        // Sub-columna Derecha
        JPanel panelDerecho = UITheme.createCardPanel();
        panelDerecho.setPreferredSize(new Dimension(380, 0));
        panelDerecho.setLayout(new BoxLayout(panelDerecho, BoxLayout.Y_AXIS));

        JLabel lblCliTitle = new JLabel("Cliente");
        lblCliTitle.setFont(UITheme.FONT_BOLD_TEXT);
        lblCliTitle.setForeground(UITheme.TEXT_MUTED);
        panelDerecho.add(lblCliTitle);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 6)));

        cbClientes = new JComboBox<>();
        UITheme.styleComboBox(cbClientes);
        cbClientes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        panelDerecho.add(cbClientes);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 20)));

        JLabel lblPagoTitle = new JLabel("Método de Pago");
        lblPagoTitle.setFont(UITheme.FONT_BOLD_TEXT);
        lblPagoTitle.setForeground(UITheme.TEXT_MUTED);
        panelDerecho.add(lblPagoTitle);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 6)));

        cbMetodoPago = new JComboBox<>(new String[]{"efectivo", "tarjeta", "transferencia"});
        UITheme.styleComboBox(cbMetodoPago);
        cbMetodoPago.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        panelDerecho.add(cbMetodoPago);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 30)));

        JPanel panelTotales = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(99, 102, 241), getWidth(), getHeight(), new Color(124, 58, 237));
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
        };
        panelTotales.setOpaque(false);
        panelTotales.setBorder(new EmptyBorder(18, 18, 18, 18));
        panelTotales.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        JLabel lblTotalLabel = new JLabel("TOTAL A COBRAR");
        lblTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTotalLabel.setForeground(new Color(224, 231, 239));
        lblTotalVenta = new JLabel("S/ 0.00");
        lblTotalVenta.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblTotalVenta.setForeground(Color.WHITE);
        panelTotales.add(lblTotalLabel, BorderLayout.NORTH);
        panelTotales.add(lblTotalVenta, BorderLayout.SOUTH);
        panelDerecho.add(panelTotales);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 35)));

        btnCobrar = UITheme.createButton("Completar Cobro ✓", UITheme.COLOR_SUCCESS, Color.WHITE, Integer.MAX_VALUE, 45);
        btnCobrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnCobrar.addActionListener(e -> procesarVenta(false));
        panelDerecho.add(btnCobrar);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 10)));

        btnCobrarImprimir = UITheme.createButton("Cobrar e Imprimir Ticket 🖨️", UITheme.COLOR_BORDER_HOVER, Color.WHITE, Integer.MAX_VALUE, 45);
        btnCobrarImprimir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnCobrarImprimir.addActionListener(e -> procesarVenta(true));
        panelDerecho.add(btnCobrarImprimir);

        pnlPOS.add(pnlIzquierdoCont, BorderLayout.CENTER);
        pnlPOS.add(panelDerecho, BorderLayout.EAST);

        pnlContenedorPrincipal.add(pnlPOS, "POS");
    }

    private void cargarHistorial(String query) {
        new Thread(() -> {
            try {
                // CORRECCIÓN DE PAGINACIÓN: pagina = 1, porPagina = 100
                List<VentaDTO> lista = ventaService.listar(query, null, null, null, 1, 100);
                SwingUtilities.invokeLater(() -> {
                    modelVentas.setRowCount(0);
                    for (VentaDTO v : lista) {
                        modelVentas.addRow(new Object[]{
                                v.getId(),
                                v.getCliente() != null ? v.getCliente().getNombre() : "Cliente General",
                                v.getFecha(),
                                v.getMetodoPago(),
                                String.format("S/ %.2f", v.getTotal()),
                                v.getEstado()
                        });
                    }
                });
            } catch (Exception ignore) {}
        }).start();
    }

    private void verDetalleVenta() {
        int row = tblVentas.getSelectedRow();
        if (row == -1) return;
        Integer id = (Integer) tblVentas.getValueAt(row, 0);

        new Thread(() -> {
            try {
                VentaDTO v = ventaService.findById(id).orElse(null);
                if (v == null) return;
                
                SwingUtilities.invokeLater(() -> {
                    JDialog dlg = new JDialog((Frame) null, "Detalle de Venta #" + v.getId(), true);
                    dlg.setSize(550, 400);
                    dlg.setLocationRelativeTo(this);
                    dlg.setLayout(new BorderLayout(10, 10));

                    DefaultTableModel modelDet = new DefaultTableModel(new String[]{"Producto", "Cant.", "Precio Unit.", "Importe"}, 0);
                    JTable tblDet = new JTable(modelDet);
                    UITheme.styleTable(tblDet);

                    if (v.getDetalles() != null) {
                        for (DetalleVentaDTO d : v.getDetalles()) {
                            modelDet.addRow(new Object[]{
                                    d.getProducto() != null ? d.getProducto().getNombre() : "—",
                                    d.getCantidad(),
                                    String.format("S/ %.2f", d.getPrecioUnitario()),
                                    String.format("S/ %.2f", d.getSubtotal())
                            });
                        }
                    }

                    JPanel pnlHeader = new JPanel(new GridLayout(2, 2, 10, 5));
                    pnlHeader.setBorder(new EmptyBorder(15, 15, 10, 15));
                    pnlHeader.add(new JLabel("Cliente: " + (v.getCliente() != null ? v.getCliente().getNombre() : "Cliente General")));
                    pnlHeader.add(new JLabel("Fecha: " + v.getFecha()));
                    pnlHeader.add(new JLabel("Método de Pago: " + v.getMetodoPago()));
                    pnlHeader.add(new JLabel("Total General: S/ " + v.getTotal()));

                    dlg.add(pnlHeader, BorderLayout.NORTH);
                    dlg.add(new JScrollPane(tblDet), BorderLayout.CENTER);
                    dlg.setVisible(true);
                });
            } catch (Exception ignore) {}
        }).start();
    }

    /**
     * Abre el diálogo de devolución para la venta seleccionada en la tabla.
     * Fiel al flujo de Laravel: devolucion/create/{venta}.
     */
    private void devolverVentaSeleccionada() {
        int row = tblVentas.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona una venta de la tabla para realizar la devolución.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Integer ventaId = (Integer) tblVentas.getValueAt(row, 0);
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        DevolucionVentaDialog dlg = new DevolucionVentaDialog(parentFrame, ventaId, usuarioId);
        dlg.setVisible(true);
        // Refrescar historial por si hubo cambios de stock
        cargarHistorial("");
    }

    private void anularVentaSeleccionada() {
        int row = tblVentas.getSelectedRow();
        if (row == -1) return;
        Integer id = (Integer) tblVentas.getValueAt(row, 0);

        int opt = JOptionPane.showConfirmDialog(this, "¿Está seguro de anular la venta #" + id + "?", "Anular", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            new Thread(() -> {
                try {
                    ventaService.anular(id);
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this, "Venta anulada correctamente.");
                        cargarHistorial("");
                    });
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Error al anular: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
                }
            }).start();
        }
    }

    private void cargarClientes() {
        new Thread(() -> {
            try {
                List<ClienteDTO> lista = catalogoService.listarClientes(null, 1, 100);
                SwingUtilities.invokeLater(() -> {
                    cbClientes.removeAllItems();
                    cbClientes.addItem(new ClienteItem(null, "Cliente General (Venta Rápida)"));
                    for (ClienteDTO c : lista) {
                        cbClientes.addItem(new ClienteItem(c.getId(), c.getNombre() + " (" + c.getDocumento() + ")"));
                    }
                });
            } catch (Exception ignore) {}
        }).start();
    }

    private void escanearProducto() {
        String codigo = txtCodigoBarras.getText().trim();
        if (codigo.isEmpty()) return;

        txtCodigoBarras.setEnabled(false);
        new Thread(() -> {
            try {
                ProductoDTO p = productoService.findByCodigoBarras(codigo).orElse(null);
                SwingUtilities.invokeLater(() -> {
                    if (p != null) {
                        agregarAlCarrito(p);
                    } else {
                        JOptionPane.showMessageDialog(this, "Producto no encontrado.", "Código de Barras", JOptionPane.WARNING_MESSAGE);
                    }
                    txtCodigoBarras.setText("");
                    txtCodigoBarras.setEnabled(true);
                    txtCodigoBarras.requestFocus();
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Error de base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
                    txtCodigoBarras.setEnabled(true);
                });
            }
        }).start();
    }

    private void buscarProductoPorNombre() {
        String termino = txtBuscarNombre.getText().trim();
        if (termino.length() < 2) {
            JOptionPane.showMessageDialog(this, "Ingrese al menos 2 caracteres.", "Buscar", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new Thread(() -> {
            try {
                List<ProductoDTO> lista = productoService.buscar(termino, 15);
                SwingUtilities.invokeLater(() -> {
                    if (lista.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "No se encontraron productos.", "Búsqueda", JOptionPane.INFORMATION_MESSAGE);
                    } else if (lista.size() == 1) {
                        // Resultado único: agregar directo al carrito sin mostrar modal
                        agregarAlCarrito(lista.get(0));
                        txtBuscarNombre.setText("");
                    } else {
                        // Múltiples resultados: mostrar modal con navegación por teclado
                        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(VentaPanel.this);
                        ProductoDTO seleccionado = BusquedaSelectorDialog.seleccionar(parentFrame, lista);
                        if (seleccionado != null) {
                            agregarAlCarrito(seleccionado);
                            txtBuscarNombre.setText("");
                        }
                    }
                });
            } catch (Exception ignore) {}
        }).start();
    }

    private void agregarAlCarrito(ProductoDTO p) {
        if (p.getStock().compareTo(BigDecimal.ZERO) <= 0) {
            JOptionPane.showMessageDialog(this, "El producto no cuenta con stock disponible.", "Sin Stock", JOptionPane.WARNING_MESSAGE);
            return;
        }

        CartItem exist = null;
        for (CartItem item : cart) {
            if (item.id.equals(p.getId())) {
                exist = item;
                break;
            }
        }

        if (exist != null) {
            BigDecimal nuevaCant = exist.cantidad.add(BigDecimal.ONE);
            if (nuevaCant.compareTo(p.getStock()) > 0) {
                JOptionPane.showMessageDialog(this, "No puedes exceder el stock disponible (" + p.getStock() + ").", "Stock Insuficiente", JOptionPane.WARNING_MESSAGE);
                return;
            }
            exist.cantidad = nuevaCant;
        } else {
            cart.add(new CartItem(p.getId(), p.getCodigoBarras(), p.getNombre(), BigDecimal.ONE, p.getPrecio()));
        }

        actualizarTablaVisual();
    }

    private void actualizarCantidadCelda(int row) {
        try {
            BigDecimal cant = new BigDecimal(tblCarrito.getValueAt(row, 3).toString());
            CartItem item = cart.get(row);
            if (cant.compareTo(BigDecimal.ZERO) <= 0) {
                cart.remove(row);
            } else {
                item.cantidad = cant;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ingrese una cantidad válida.", "Cantidad Incorrecta", JOptionPane.WARNING_MESSAGE);
        }
        actualizarTablaVisual();
    }

    private void vaciarCarrito() {
        cart.clear();
        actualizarTablaVisual();
    }

    private void actualizarTablaVisual() {
        modelCarrito.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cart) {
            BigDecimal importe = item.cantidad.multiply(item.precio);
            total = total.add(importe);
            modelCarrito.addRow(new Object[]{
                    item.id,
                    item.codigo,
                    item.nombre,
                    item.cantidad,
                    item.precio,
                    String.format("%.2f", importe)
            });
        }

        lblTotalVenta.setText(String.format("S/ %.2f", total));
    }

    private void procesarVenta(boolean imprimirTicket) {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El carrito de compras está vacío.", "Carrito Vacío", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ClienteItem cli = (ClienteItem) cbClientes.getSelectedItem();
        String metodo = cbMetodoPago.getSelectedItem().toString();

        List<Map<String, Object>> items = new ArrayList<>();
        BigDecimal totalVal = BigDecimal.ZERO;
        for (CartItem item : cart) {
            Map<String, Object> map = new HashMap<>();
            map.put("producto_id", item.id);
            map.put("cantidad", item.cantidad);
            map.put("precio_unitario", item.precio);
            items.add(map);

            totalVal = totalVal.add(item.cantidad.multiply(item.precio));
        }

        btnCobrar.setEnabled(false);
        btnCobrarImprimir.setEnabled(false);
        BigDecimal finalTotalVal = totalVal;

        new Thread(() -> {
            try {
                Integer ventaId = ventaService.registrar(1, cli != null ? cli.id : null, metodo, finalTotalVal, items);
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "¡Venta registrada con éxito!\nVenta #" + ventaId, "Venta Exitosa", JOptionPane.INFORMATION_MESSAGE);
                    if (imprimirTicket) {
                        JOptionPane.showMessageDialog(this, "Simulando impresión de ticket para Venta #" + ventaId, "Impresora", JOptionPane.INFORMATION_MESSAGE);
                    }
                    vaciarCarrito();
                    btnCobrar.setEnabled(true);
                    btnCobrarImprimir.setEnabled(true);
                    
                    // Volver al listado
                    cargarHistorial("");
                    localCardLayout.show(pnlContenedorPrincipal, "HISTORIAL");
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Error al guardar la venta: " + e.getMessage(), "Error Venta", JOptionPane.ERROR_MESSAGE);
                    btnCobrar.setEnabled(true);
                    btnCobrarImprimir.setEnabled(true);
                });
            }
        }).start();
    }
}
