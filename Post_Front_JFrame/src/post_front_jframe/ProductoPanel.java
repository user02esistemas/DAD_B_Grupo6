package post_front_jframe;

import com.pos.dto.CategoriaDTO;
import com.pos.dto.ProductoDTO;
import com.pos.dto.UnidadMedidaDTO;
import com.pos.service.CatalogoService;
import com.pos.service.ProductoService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Panel de Inventario con CRUD completo y Gestión de Categorías.
 */
public class ProductoPanel extends javax.swing.JPanel {

    private final ProductoService productoService = new ProductoService();
    private final CatalogoService catalogoService = new CatalogoService();

    private JTable tblProductos;
    private DefaultTableModel modelProductos;
    private JTextField txtBuscar;

    public ProductoPanel() {
        initUI();
        cargarProductos("");
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        UITheme.paintBackground(g, this);
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setOpaque(false);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // Header descriptivo
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setOpaque(false);

        JLabel lblTitle = new JLabel("Inventario de Productos");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        
        JLabel lblDesc = new JLabel("Mantenimiento de productos, control de stock y parametrización de categorías.");
        lblDesc.setFont(UITheme.FONT_SUBTITLE);
        lblDesc.setForeground(UITheme.TEXT_MUTED);

        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblDesc, BorderLayout.SOUTH);

        // Barra de herramientas (Buscador y acciones principales)
        JPanel panelAcciones = new JPanel(new BorderLayout());
        panelAcciones.setOpaque(false);

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelFiltros.setOpaque(false);
        panelFiltros.add(new JLabel("Buscador:"));
        txtBuscar = UITheme.createTextField();
        txtBuscar.setPreferredSize(new Dimension(200, 32));
        panelFiltros.add(txtBuscar);

        JButton btnBuscar = UITheme.createButton("Buscar", UITheme.COLOR_BORDER_HOVER, Color.WHITE, 90, 32);
        btnBuscar.addActionListener(e -> cargarProductos(txtBuscar.getText().trim()));
        panelFiltros.add(btnBuscar);

        JPanel pnlRightAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlRightAcciones.setOpaque(false);

        JButton btnCategorias = UITheme.createButton("Categorías", UITheme.COLOR_PURPLE, Color.WHITE, 120, 32);
        btnCategorias.addActionListener(e -> abrirGestionCategorias());
        pnlRightAcciones.add(btnCategorias);

        JButton btnNuevo = UITheme.createButton("Nuevo Producto", UITheme.COLOR_SUCCESS, Color.WHITE, 140, 32);
        btnNuevo.addActionListener(e -> abrirFormularioProducto(null));
        pnlRightAcciones.add(btnNuevo);

        panelAcciones.add(panelFiltros, BorderLayout.WEST);
        panelAcciones.add(pnlRightAcciones, BorderLayout.EAST);

        // Card Contenedor de la Tabla
        JPanel pnlTabla = UITheme.createCardPanel();
        modelProductos = new DefaultTableModel(new String[]{"ID", "Código", "Nombre", "Descripción", "Precio Venta", "Costo", "Stock"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblProductos = new JTable(modelProductos);
        UITheme.styleTable(tblProductos);

        JScrollPane scroll = UITheme.createScrollPane(tblProductos);
        pnlTabla.add(scroll, BorderLayout.CENTER);

        // Botones de acciones CRUD abajo
        JPanel pnlBotonesCrud = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        pnlBotonesCrud.setOpaque(false);

        JButton btnVer = UITheme.createButton("Ver Detalle", new Color(243, 244, 246), UITheme.TEXT_PRIMARY, 110, 32);
        btnVer.setBorder(new LineBorder(UITheme.COLOR_BORDER, 1, true));
        btnVer.addActionListener(e -> verDetalleProducto());
        pnlBotonesCrud.add(btnVer);

        JButton btnEditar = UITheme.createButton("Editar", UITheme.COLOR_AMBER, Color.WHITE, 90, 32);
        btnEditar.addActionListener(e -> editarProductoSeleccionado());
        pnlBotonesCrud.add(btnEditar);

        JButton btnEliminar = UITheme.createButton("Eliminar", UITheme.COLOR_DANGER, Color.WHITE, 95, 32);
        btnEliminar.addActionListener(e -> eliminarProductoSeleccionado());
        pnlBotonesCrud.add(btnEliminar);

        pnlTabla.add(pnlBotonesCrud, BorderLayout.SOUTH);

        // Armar panel general
        JPanel pnlGral = new JPanel();
        pnlGral.setOpaque(false);
        pnlGral.setLayout(new BoxLayout(pnlGral, BoxLayout.Y_AXIS));

        pnlGral.add(pnlHeader);
        pnlGral.add(Box.createRigidArea(new Dimension(0, 15)));
        pnlGral.add(panelAcciones);
        pnlGral.add(Box.createRigidArea(new Dimension(0, 15)));
        
        setLayout(new BorderLayout());
        add(pnlGral, BorderLayout.NORTH);
        add(pnlTabla, BorderLayout.CENTER);
    }

    private void cargarProductos(String query) {
        new Thread(() -> {
            try {
                // CORRECCIÓN DE PAGINACIÓN: pagina = 1, porPagina = 100
                List<ProductoDTO> lista = productoService.listar(query, null, null, 1, 100);
                SwingUtilities.invokeLater(() -> {
                    modelProductos.setRowCount(0);
                    for (ProductoDTO p : lista) {
                        modelProductos.addRow(new Object[]{
                                p.getId(),
                                p.getCodigoBarras(),
                                p.getNombre(),
                                p.getDescripcion(),
                                String.format("S/ %.2f", p.getPrecio()),
                                String.format("S/ %.2f", p.getPrecioCompra() != null ? p.getPrecioCompra() : 0.00),
                                p.getStock()
                        });
                    }
                });
            } catch (Exception ignore) {}
        }).start();
    }

    private ProductoDTO obtenerSeleccionado() {
        int row = tblProductos.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla.", "Operación", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        Integer id = (Integer) tblProductos.getValueAt(row, 0);
        return productoService.findById(id).orElse(null);
    }

    private void verDetalleProducto() {
        ProductoDTO p = obtenerSeleccionado();
        if (p == null) return;

        String msg = String.format(
                "ID: %d\nCódigo de Barras: %s\nNombre: %s\nDescripción: %s\nPrecio: S/ %.2f\nCosto: S/ %.2f\nStock: %s\nEstado: %s",
                p.getId(), p.getCodigoBarras(), p.getNombre(), p.getDescripcion(),
                p.getPrecio(), p.getPrecioCompra() != null ? p.getPrecioCompra() : BigDecimal.ZERO,
                p.getStock(), p.getEstado() ? "Activo" : "Inactivo"
        );
        JOptionPane.showMessageDialog(this, msg, "Detalle de Producto", JOptionPane.INFORMATION_MESSAGE);
    }

    private void editarProductoSeleccionado() {
        ProductoDTO p = obtenerSeleccionado();
        if (p != null) {
            abrirFormularioProducto(p);
        }
    }

    private void eliminarProductoSeleccionado() {
        ProductoDTO p = obtenerSeleccionado();
        if (p == null) return;

        int opt = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar el producto " + p.getNombre() + "?", "Eliminar", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            new Thread(() -> {
                try {
                    productoService.eliminar(p.getId());
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this, "Producto eliminado correctamente.");
                        cargarProductos("");
                    });
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Error al eliminar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
                }
            }).start();
        }
    }

    private void abrirFormularioProducto(ProductoDTO prod) {
        JDialog dlg = new JDialog((Frame) null, prod == null ? "Nuevo Producto" : "Editar Producto", true);
        dlg.setSize(420, 480);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel pnlCampos = new JPanel(new GridLayout(7, 2, 10, 15));
        pnlCampos.setBackground(Color.WHITE);
        pnlCampos.setBorder(new EmptyBorder(20, 20, 20, 20));

        JTextField tfCodigo = UITheme.createTextField();
        JTextField tfNombre = UITheme.createTextField();
        JTextField tfDesc = UITheme.createTextField();
        JTextField tfPrecio = UITheme.createTextField();
        JTextField tfCosto = UITheme.createTextField();
        JComboBox<CategoriaItem> cbCats = new JComboBox<>();
        JComboBox<UnidadItem> cbUnidades = new JComboBox<>();
        UITheme.styleComboBox(cbCats);
        UITheme.styleComboBox(cbUnidades);

        // Cargar Categorias y Unidades
        try {
            for (CategoriaDTO c : catalogoService.categoriasActivas()) {
                cbCats.addItem(new CategoriaItem(c.getId(), c.getNombre()));
            }
            for (UnidadMedidaDTO u : catalogoService.listarUnidades(null, 1, 100)) {
                cbUnidades.addItem(new UnidadItem(u.getId(), u.getNombre()));
            }
        } catch (Exception ignore) {}

        if (prod != null) {
            tfCodigo.setText(prod.getCodigoBarras());
            tfNombre.setText(prod.getNombre());
            tfDesc.setText(prod.getDescripcion());
            tfPrecio.setText(prod.getPrecio().toString());
            tfCosto.setText(prod.getPrecioCompra() != null ? prod.getPrecioCompra().toString() : "0.00");
            
            // Seleccionar en combos
            for (int i = 0; i < cbCats.getItemCount(); i++) {
                if (cbCats.getItemAt(i).id.equals(prod.getCategoriaId())) {
                    cbCats.setSelectedIndex(i);
                    break;
                }
            }
            for (int i = 0; i < cbUnidades.getItemCount(); i++) {
                if (cbUnidades.getItemAt(i).id.equals(prod.getUnidadMedidaId())) {
                    cbUnidades.setSelectedIndex(i);
                    break;
                }
            }
        }

        pnlCampos.add(new JLabel("Código Barras:")); pnlCampos.add(tfCodigo);
        pnlCampos.add(new JLabel("Nombre:")); pnlCampos.add(tfNombre);
        pnlCampos.add(new JLabel("Descripción:")); pnlCampos.add(tfDesc);
        pnlCampos.add(new JLabel("Precio Venta:")); pnlCampos.add(tfPrecio);
        pnlCampos.add(new JLabel("Costo Compra:")); pnlCampos.add(tfCosto);
        pnlCampos.add(new JLabel("Categoría:")); pnlCampos.add(cbCats);
        pnlCampos.add(new JLabel("Unidad Medida:")); pnlCampos.add(cbUnidades);

        JButton btnGuardar = UITheme.createButton("Guardar", UITheme.COLOR_SUCCESS, Color.WHITE, 120, 36);
        btnGuardar.addActionListener(e -> {
            try {
                ProductoDTO p = prod == null ? new ProductoDTO() : prod;
                p.setCodigoBarras(tfCodigo.getText().trim());
                p.setNombre(tfNombre.getText().trim());
                p.setDescripcion(tfDesc.getText().trim());
                p.setPrecio(new BigDecimal(tfPrecio.getText().trim()));
                p.setPrecioCompra(new BigDecimal(tfCosto.getText().trim()));
                p.setEstado(true);

                CategoriaItem ci = (CategoriaItem) cbCats.getSelectedItem();
                if (ci != null) p.setCategoriaId(ci.id);

                UnidadItem ui = (UnidadItem) cbUnidades.getSelectedItem();
                if (ui != null) p.setUnidadMedidaId(ui.id);

                if (prod == null) {
                    productoService.crear(p);
                } else {
                    productoService.actualizar(p);
                }

                JOptionPane.showMessageDialog(dlg, "Producto guardado correctamente.");
                dlg.dispose();
                cargarProductos("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Error al guardar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        pnlBotones.setBackground(Color.WHITE);
        pnlBotones.add(btnGuardar);

        dlg.add(pnlCampos, BorderLayout.CENTER);
        dlg.add(pnlBotones, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void abrirGestionCategorias() {
        JDialog dlg = new JDialog((Frame) null, "Gestionar Categorías", true);
        dlg.setSize(500, 400);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout(10, 10));

        DefaultTableModel modelCats = new DefaultTableModel(new String[]{"ID", "Nombre", "Descripción"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblCats = new JTable(modelCats);
        UITheme.styleTable(tblCats);

        Runnable recargar = () -> {
            try {
                modelCats.setRowCount(0);
                for (CategoriaDTO c : catalogoService.categoriasActivas()) {
                    modelCats.addRow(new Object[]{c.getId(), c.getNombre(), c.getDescripcion()});
                }
            } catch (Exception ignore) {}
        };
        recargar.run();

        JPanel pnlForm = new JPanel(new GridLayout(3, 2, 5, 10));
        pnlForm.setBackground(Color.WHITE);
        pnlForm.setBorder(new EmptyBorder(10, 10, 10, 10));
        JTextField tfNombre = UITheme.createTextField();
        JTextField tfDesc = UITheme.createTextField();

        pnlForm.add(new JLabel("Nombre:")); pnlForm.add(tfNombre);
        pnlForm.add(new JLabel("Descripción:")); pnlForm.add(tfDesc);

        JButton btnAdd = UITheme.createButton("Agregar Categoria", UITheme.COLOR_SUCCESS, Color.WHITE, 140, 30);
        btnAdd.addActionListener(e -> {
            try {
                CategoriaDTO c = new CategoriaDTO();
                c.setNombre(tfNombre.getText().trim());
                c.setDescripcion(tfDesc.getText().trim());
                c.setEstado(true);
                catalogoService.crearCategoria(c);
                tfNombre.setText("");
                tfDesc.setText("");
                recargar.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Error: " + ex.getMessage());
            }
        });
        pnlForm.add(new JLabel("")); pnlForm.add(btnAdd);

        JPanel pnlAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlAcciones.setBackground(Color.WHITE);
        JButton btnDel = UITheme.createButton("Eliminar Seleccionada", UITheme.COLOR_DANGER, Color.WHITE, 160, 30);
        btnDel.addActionListener(e -> {
            int row = tblCats.getSelectedRow();
            if (row == -1) return;
            Integer id = (Integer) tblCats.getValueAt(row, 0);
            try {
                catalogoService.eliminarCategoria(id);
                recargar.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Error: " + ex.getMessage());
            }
        });
        pnlAcciones.add(btnDel);

        dlg.add(pnlForm, BorderLayout.NORTH);
        dlg.add(UITheme.createScrollPane(tblCats), BorderLayout.CENTER);
        dlg.add(pnlAcciones, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private static class CategoriaItem {
        Integer id;
        String nombre;
        CategoriaItem(Integer id, String nombre) { this.id = id; this.nombre = nombre; }
        @Override public String toString() { return nombre; }
    }

    private static class UnidadItem {
        Integer id;
        String nombre;
        UnidadItem(Integer id, String nombre) { this.id = id; this.nombre = nombre; }
        @Override public String toString() { return nombre; }
    }
}
