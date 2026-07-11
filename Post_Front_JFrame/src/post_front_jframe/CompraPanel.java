package post_front_jframe;

import com.pos.dto.ProveedorDTO;
import com.pos.dto.ProductoDTO;
import com.pos.dto.CompraDTO;
import com.pos.dto.DetalleCompraDTO;
import com.pos.service.CatalogoService;
import com.pos.service.ProductoService;
import com.pos.service.CompraService;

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
 * Panel para la consulta de Historial de Compras e ingreso al registro de mercadería.
 */
public class CompraPanel extends javax.swing.JPanel {

    private final ProductoService productoService = new ProductoService();
    private final CatalogoService catalogoService = new CatalogoService();
    private final CompraService compraService = new CompraService();

    private final CardLayout localCardLayout = new CardLayout();
    private final JPanel pnlContenedorPrincipal = new JPanel(localCardLayout);

    // Componentes del Historial (INDEX)
    private JTable tblCompras;
    private DefaultTableModel modelCompras;
    private JTextField txtBuscarHistorial;

    // Componentes del Registro de Compras (CREATE)
    private final List<CartCompraItem> cart = new ArrayList<>();
    private JTextField txtBuscarNombre;
    private JTable tblCarrito;
    private DefaultTableModel modelCarrito;
    private JComboBox<ProveedorItem> cbProveedores;
    private JLabel lblTotalCompra;
    private JButton btnRegistrar;

    public CompraPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        pnlContenedorPrincipal.setOpaque(false);

        initHistorialUI();
        initRegistroUI();

        add(pnlContenedorPrincipal, BorderLayout.CENTER);
        cargarHistorial(null);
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
        JLabel lblTitle = new JLabel("Historial de Compras");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        JLabel lblDesc = new JLabel("Listado de ingresos de inventario registrados de proveedores.");
        lblDesc.setFont(UITheme.FONT_SUBTITLE);
        lblDesc.setForeground(UITheme.TEXT_MUTED);
        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblDesc, BorderLayout.SOUTH);

        // Barra de acciones
        JPanel pnlAcciones = new JPanel(new BorderLayout());
        pnlAcciones.setOpaque(false);

        JPanel pnlFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlFiltros.setOpaque(false);
        pnlFiltros.add(new JLabel("Proveedor:"));
        txtBuscarHistorial = UITheme.createTextField();
        txtBuscarHistorial.setPreferredSize(new Dimension(200, 32));
        pnlFiltros.add(txtBuscarHistorial);

        JButton btnBuscar = UITheme.createButton("Buscar", UITheme.COLOR_PURPLE, Color.WHITE, 90, 32);
        btnBuscar.addActionListener(e -> filtrarHistorialPorProveedor());
        pnlFiltros.add(btnBuscar);

        JButton btnNuevaCompra = UITheme.createButton("Nueva Compra ➕", UITheme.COLOR_SUCCESS, Color.WHITE, 140, 32);
        btnNuevaCompra.addActionListener(e -> {
            cart.clear();
            actualizarTabla();
            cargarProveedores();
            localCardLayout.show(pnlContenedorPrincipal, "REGISTRO");
        });

        pnlAcciones.add(pnlFiltros, BorderLayout.WEST);
        pnlAcciones.add(btnNuevaCompra, BorderLayout.EAST);

        // Card Tabla de Compras
        JPanel pnlTablaCard = UITheme.createCardPanel();
        modelCompras = new DefaultTableModel(new String[]{"ID", "Proveedor", "Fecha", "Total", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCompras = new JTable(modelCompras);
        UITheme.styleTable(tblCompras);
        JScrollPane scroll = UITheme.createScrollPane(tblCompras);
        pnlTablaCard.add(scroll, BorderLayout.CENTER);

        // Botones CRUD abajo
        JPanel pnlBotonesCrud = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        pnlBotonesCrud.setOpaque(false);

        JButton btnVer = UITheme.createButton("Ver Detalle", new Color(243, 244, 246), UITheme.TEXT_PRIMARY, 110, 32);
        btnVer.setBorder(new LineBorder(UITheme.COLOR_BORDER, 1, true));
        btnVer.addActionListener(e -> verDetalleCompra());
        pnlBotonesCrud.add(btnVer);

        JButton btnAnular = UITheme.createButton("Anular Compra", UITheme.COLOR_DANGER, Color.WHITE, 120, 32);
        btnAnular.addActionListener(e -> anularCompraSeleccionada());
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

    private void initRegistroUI() {
        JPanel pnlRegistro = new JPanel(new BorderLayout(20, 0));
        pnlRegistro.setOpaque(false);
        pnlRegistro.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Sub-columna Izquierda
        JPanel panelIzquierdo = new JPanel(new BorderLayout(0, 15));
        panelIzquierdo.setOpaque(false);

        // Header del Registro con botón Volver
        JPanel pnlHeaderReg = new JPanel(new BorderLayout());
        pnlHeaderReg.setOpaque(false);
        
        JButton btnVolver = UITheme.createButton("← Volver al Listado", new Color(243, 244, 246), UITheme.TEXT_PRIMARY, 160, 32);
        btnVolver.setBorder(new LineBorder(UITheme.COLOR_BORDER, 1, true));
        btnVolver.addActionListener(e -> {
            cargarHistorial(null);
            localCardLayout.show(pnlContenedorPrincipal, "HISTORIAL");
        });
        pnlHeaderReg.add(btnVolver, BorderLayout.WEST);

        JLabel lblTitleReg = new JLabel("Registrar Ingreso de Inventario  ", SwingConstants.RIGHT);
        lblTitleReg.setFont(UITheme.FONT_TITLE);
        lblTitleReg.setForeground(UITheme.TEXT_PRIMARY);
        pnlHeaderReg.add(lblTitleReg, BorderLayout.EAST);

        panelIzquierdo.add(pnlHeaderReg, BorderLayout.NORTH);

        // Input de búsqueda
        JPanel pnlNombreSearch = new JPanel(new BorderLayout(5, 5));
        pnlNombreSearch.setOpaque(false);
        pnlNombreSearch.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(UITheme.COLOR_BORDER, 1, true),
                "Buscar Producto para Compra (Enter)", TitledBorder.LEFT, TitledBorder.TOP,
                UITheme.FONT_BOLD_TEXT, UITheme.COLOR_PURPLE
        ));
        pnlNombreSearch.setPreferredSize(new Dimension(0, 60));
        txtBuscarNombre = UITheme.createTextField();
        txtBuscarNombre.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    buscarProducto();
                }
            }
        });
        pnlNombreSearch.add(txtBuscarNombre, BorderLayout.CENTER);
        panelIzquierdo.add(pnlNombreSearch, BorderLayout.CENTER);

        // Card Tabla Carrito
        JPanel panelTabla = UITheme.createCardPanel();
        modelCarrito = new DefaultTableModel(new String[]{"ID", "Código", "Producto", "Cantidad", "Costo U.", "Importe"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return c == 3 || c == 4; }
        };
        tblCarrito = new JTable(modelCarrito);
        UITheme.styleTable(tblCarrito);
        modelCarrito.addTableModelListener(e -> {
            if (e.getType() == javax.swing.event.TableModelEvent.UPDATE) {
                int row = e.getFirstRow();
                int col = e.getColumn();
                if (col == 3 || col == 4) {
                    actualizarCantidadCostoCelda(row);
                }
            }
        });
        JScrollPane scrollTable = UITheme.createScrollPane(tblCarrito);
        panelTabla.add(scrollTable, BorderLayout.CENTER);

        JPanel pnlIzquierdoCont = new JPanel(new BorderLayout(0, 15));
        pnlIzquierdoCont.setOpaque(false);
        pnlIzquierdoCont.add(panelIzquierdo, BorderLayout.NORTH);
        pnlIzquierdoCont.add(panelTabla, BorderLayout.CENTER);

        // Sub-columna Derecha
        JPanel panelDerecho = UITheme.createCardPanel();
        panelDerecho.setPreferredSize(new Dimension(380, 0));
        panelDerecho.setLayout(new BoxLayout(panelDerecho, BoxLayout.Y_AXIS));

        JLabel lblProv = new JLabel("Proveedor");
        lblProv.setFont(UITheme.FONT_BOLD_TEXT);
        lblProv.setForeground(UITheme.TEXT_MUTED);
        panelDerecho.add(lblProv);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 6)));

        cbProveedores = new JComboBox<>();
        UITheme.styleComboBox(cbProveedores);
        cbProveedores.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        panelDerecho.add(cbProveedores);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 30)));

        JPanel panelTotales = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(245, 158, 11), getWidth(), getHeight(), new Color(217, 119, 6));
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2d.dispose();
            }
        };
        panelTotales.setOpaque(false);
        panelTotales.setBorder(new EmptyBorder(18, 18, 18, 18));
        panelTotales.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        JLabel lblT = new JLabel("TOTAL INVERSIÓN");
        lblT.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblT.setForeground(new Color(254, 243, 199));
        lblTotalCompra = new JLabel("S/ 0.00");
        lblTotalCompra.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblTotalCompra.setForeground(Color.WHITE);
        panelTotales.add(lblT, BorderLayout.NORTH);
        panelTotales.add(lblTotalCompra, BorderLayout.SOUTH);
        panelDerecho.add(panelTotales);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 35)));

        btnRegistrar = UITheme.createButton("Registrar Compra 📥", UITheme.COLOR_PURPLE, Color.WHITE, Integer.MAX_VALUE, 45);
        btnRegistrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnRegistrar.addActionListener(e -> registrarCompra());
        panelDerecho.add(btnRegistrar);

        pnlRegistro.add(pnlIzquierdoCont, BorderLayout.CENTER);
        pnlRegistro.add(panelDerecho, BorderLayout.EAST);

        pnlContenedorPrincipal.add(pnlRegistro, "REGISTRO");
    }

    private void cargarHistorial(Integer proveedorId) {
        new Thread(() -> {
            try {
                // CORRECCIÓN DE PAGINACIÓN: pagina = 1, porPagina = 100
                List<CompraDTO> lista = compraService.listar(proveedorId, null, null, null, 1, 100);
                SwingUtilities.invokeLater(() -> {
                    modelCompras.setRowCount(0);
                    for (CompraDTO c : lista) {
                        modelCompras.addRow(new Object[]{
                                c.getId(),
                                c.getProveedor() != null ? c.getProveedor().getNombre() : "S/P",
                                c.getFecha(),
                                String.format("S/ %.2f", c.getTotal()),
                                c.getEstado()
                        });
                    }
                });
            } catch (Exception ignore) {}
        }).start();
    }

    private void filtrarHistorialPorProveedor() {
        String texto = txtBuscarHistorial.getText().trim();
        if (texto.isEmpty()) {
            cargarHistorial(null);
            return;
        }

        new Thread(() -> {
            try {
                List<ProveedorDTO> provs = catalogoService.listarProveedores(texto, null, 1, 50);
                SwingUtilities.invokeLater(() -> {
                    if (provs.isEmpty()) {
                        modelCompras.setRowCount(0);
                    } else {
                        cargarHistorial(provs.get(0).getId());
                    }
                });
            } catch (Exception ignore) {}
        }).start();
    }

    private void verDetalleCompra() {
        int row = tblCompras.getSelectedRow();
        if (row == -1) return;
        Integer id = (Integer) tblCompras.getValueAt(row, 0);

        new Thread(() -> {
            try {
                CompraDTO c = compraService.findById(id).orElse(null);
                if (c == null) return;

                SwingUtilities.invokeLater(() -> {
                    JDialog dlg = new JDialog((Frame) null, "Detalle de Compra #" + c.getId(), true);
                    dlg.setSize(550, 400);
                    dlg.setLocationRelativeTo(this);
                    dlg.setLayout(new BorderLayout(10, 10));

                    DefaultTableModel modelDet = new DefaultTableModel(new String[]{"Producto", "Cant.", "Costo Unit.", "Importe"}, 0);
                    JTable tblDet = new JTable(modelDet);
                    UITheme.styleTable(tblDet);

                    if (c.getDetalles() != null) {
                        for (DetalleCompraDTO d : c.getDetalles()) {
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
                    pnlHeader.add(new JLabel("Proveedor: " + (c.getProveedor() != null ? c.getProveedor().getNombre() : "S/P")));
                    pnlHeader.add(new JLabel("Fecha: " + c.getFecha()));
                    pnlHeader.add(new JLabel("Estado: " + c.getEstado()));
                    pnlHeader.add(new JLabel("Total General: S/ " + c.getTotal()));

                    dlg.add(pnlHeader, BorderLayout.NORTH);
                    dlg.add(new JScrollPane(tblDet), BorderLayout.CENTER);
                    dlg.setVisible(true);
                });
            } catch (Exception ignore) {}
        }).start();
    }

    private void anularCompraSeleccionada() {
        int row = tblCompras.getSelectedRow();
        if (row == -1) return;
        Integer id = (Integer) tblCompras.getValueAt(row, 0);

        int opt = JOptionPane.showConfirmDialog(this, "¿Está seguro de anular la compra #" + id + "?", "Anular", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            new Thread(() -> {
                try {
                    compraService.anular(id);
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this, "Compra anulada e inventario rebajado correctamente.");
                        cargarHistorial(null);
                    });
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Error al anular: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
                }
            }).start();
        }
    }

    private void cargarProveedores() {
        new Thread(() -> {
            try {
                List<ProveedorDTO> lista = catalogoService.listarProveedores(null, null, 1, 100);
                SwingUtilities.invokeLater(() -> {
                    cbProveedores.removeAllItems();
                    for (ProveedorDTO p : lista) {
                        cbProveedores.addItem(new ProveedorItem(p.getId(), p.getNombre()));
                    }
                });
            } catch (Exception ignore) {}
        }).start();
    }

    private void buscarProducto() {
        String t = txtBuscarNombre.getText().trim();
        if (t.isEmpty()) return;
        new Thread(() -> {
            try {
                List<ProductoDTO> lista = productoService.buscar(t, 10);
                SwingUtilities.invokeLater(() -> {
                    if (lista.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Producto no encontrado.", "Búsqueda", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        ProductoDTO p = BusquedaSelectorDialog.seleccionar(null, lista);
                        if (p != null) {
                            cart.add(new CartCompraItem(p.getId(), p.getCodigoBarras(), p.getNombre(), BigDecimal.ONE, p.getPrecioCompra()));
                            actualizarTabla();
                            txtBuscarNombre.setText("");
                        }
                    }
                });
            } catch (Exception ignore) {}
        }).start();
    }

    private void actualizarCantidadCostoCelda(int row) {
        try {
            BigDecimal cant = new BigDecimal(tblCarrito.getValueAt(row, 3).toString());
            BigDecimal costo = new BigDecimal(tblCarrito.getValueAt(row, 4).toString());
            CartCompraItem item = cart.get(row);
            if (cant.compareTo(BigDecimal.ZERO) <= 0) {
                cart.remove(row);
            } else {
                item.cantidad = cant;
                item.costo = costo;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ingrese valores numéricos correctos.", "Valores Incorrectos", JOptionPane.WARNING_MESSAGE);
        }
        actualizarTabla();
    }

    private void actualizarTabla() {
        modelCarrito.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (CartCompraItem item : cart) {
            BigDecimal imp = item.cantidad.multiply(item.costo);
            total = total.add(imp);
            modelCarrito.addRow(new Object[]{
                    item.id,
                    item.codigo,
                    item.nombre,
                    item.cantidad,
                    item.costo,
                    String.format("%.2f", imp)
            });
        }
        lblTotalCompra.setText(String.format("S/ %.2f", total));
    }

    private void registrarCompra() {
        if (cart.isEmpty()) return;
        ProveedorItem prov = (ProveedorItem) cbProveedores.getSelectedItem();
        if (prov == null) return;

        btnRegistrar.setEnabled(false);
        btnRegistrar.setText("Registrando...");

        List<Map<String, Object>> items = new ArrayList<>();
        for (CartCompraItem item : cart) {
            Map<String, Object> map = new HashMap<>();
            map.put("producto_id", item.id);
            map.put("cantidad", item.cantidad);
            map.put("precio_unitario", item.costo);
            items.add(map);
        }

        new Thread(() -> {
            try {
                compraService.registrar(1, prov.id, null, items);
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Compra registrada con éxito.", "Ingreso de Mercadería", JOptionPane.INFORMATION_MESSAGE);
                    cart.clear();
                    actualizarTabla();
                    btnRegistrar.setEnabled(true);
                    btnRegistrar.setText("Registrar Compra 📥");
                    
                    // Volver al historial
                    cargarHistorial(null);
                    localCardLayout.show(pnlContenedorPrincipal, "HISTORIAL");
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Error al registrar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    btnRegistrar.setEnabled(true);
                    btnRegistrar.setText("Registrar Compra 📥");
                });
            }
        }).start();
    }
}
