package post_front_jframe;

import com.pos.dto.ProveedorDTO;
import com.pos.service.CatalogoService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel para la consulta y administración (CRUD) de Proveedores.
 */
public class ProveedorPanel extends javax.swing.JPanel {

    private final CatalogoService catalogoService = new CatalogoService();

    private JTable tblProveedores;
    private DefaultTableModel modelProveedores;
    private JTextField txtBuscar;

    public ProveedorPanel() {
        initUI();
        cargarProveedores("");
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

        JLabel lblTitle = new JLabel("Directorio de Proveedores");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        
        JLabel lblDesc = new JLabel("Administración y directorio de proveedores de mercadería.");
        lblDesc.setFont(UITheme.FONT_SUBTITLE);
        lblDesc.setForeground(UITheme.TEXT_MUTED);

        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblDesc, BorderLayout.SOUTH);

        // Barra de búsqueda e inserción
        JPanel panelAcciones = new JPanel(new BorderLayout());
        panelAcciones.setOpaque(false);

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelFiltros.setOpaque(false);
        panelFiltros.add(new JLabel("Buscador:"));
        txtBuscar = UITheme.createTextField();
        txtBuscar.setPreferredSize(new Dimension(200, 32));
        panelFiltros.add(txtBuscar);

        JButton btnBuscar = UITheme.createButton("Buscar", UITheme.COLOR_AMBER, Color.WHITE, 90, 32);
        btnBuscar.addActionListener(e -> cargarProveedores(txtBuscar.getText().trim()));
        panelFiltros.add(btnBuscar);

        JButton btnNuevo = UITheme.createButton("Nuevo Proveedor", UITheme.COLOR_SUCCESS, Color.WHITE, 140, 32);
        btnNuevo.addActionListener(e -> abrirFormularioProveedor(null));
        
        panelAcciones.add(panelFiltros, BorderLayout.WEST);
        panelAcciones.add(UITheme.createActionsRightPanel(btnNuevo), BorderLayout.EAST);

        // Card Contenedor de la Tabla
        JPanel pnlTabla = UITheme.createCardPanel();
        modelProveedores = new DefaultTableModel(new String[]{"ID", "Razón Social / Nombre", "RUC / DNI", "Teléfono", "Email", "Dirección"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblProveedores = new JTable(modelProveedores);
        UITheme.styleTable(tblProveedores);

        JScrollPane scroll = UITheme.createScrollPane(tblProveedores);
        pnlTabla.add(scroll, BorderLayout.CENTER);

        // Botones CRUD abajo
        JPanel pnlBotonesCrud = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        pnlBotonesCrud.setOpaque(false);

        JButton btnVer = UITheme.createButton("Ver Detalle", new Color(243, 244, 246), UITheme.TEXT_PRIMARY, 110, 32);
        btnVer.setBorder(new LineBorder(UITheme.COLOR_BORDER, 1, true));
        btnVer.addActionListener(e -> verDetalleProveedor());
        pnlBotonesCrud.add(btnVer);

        JButton btnEditar = UITheme.createButton("Editar", UITheme.COLOR_AMBER, Color.WHITE, 90, 32);
        btnEditar.addActionListener(e -> editarProveedorSeleccionado());
        pnlBotonesCrud.add(btnEditar);

        JButton btnEliminar = UITheme.createButton("Eliminar", UITheme.COLOR_DANGER, Color.WHITE, 95, 32);
        btnDelAction(btnEliminar);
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

    private void cargarProveedores(String query) {
        new Thread(() -> {
            try {
                // CORRECCIÓN DE PAGINACIÓN: pagina = 1, porPagina = 100
                List<ProveedorDTO> lista = catalogoService.listarProveedores(query, null, 1, 100);
                SwingUtilities.invokeLater(() -> {
                    modelProveedores.setRowCount(0);
                    for (ProveedorDTO p : lista) {
                        modelProveedores.addRow(new Object[]{
                                p.getId(),
                                p.getNombre(),
                                p.getRucDni(),
                                p.getTelefono(),
                                p.getCorreo(),
                                p.getDireccion()
                        });
                    }
                });
            } catch (Exception ignore) {}
        }).start();
    }

    private ProveedorDTO obtenerSeleccionado() {
        int row = tblProveedores.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un proveedor de la tabla.", "Operación", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        Integer id = (Integer) tblProveedores.getValueAt(row, 0);
        
        // Buscar el proveedor completo por ID llamando a la base de datos
        try {
            List<ProveedorDTO> todos = catalogoService.listarProveedores(null, null, 1, 500);
            for (ProveedorDTO p : todos) {
                if (p.getId().equals(id)) return p;
            }
        } catch (Exception ignore) {}
        return null;
    }

    private void verDetalleProveedor() {
        ProveedorDTO p = obtenerSeleccionado();
        if (p == null) return;

        String msg = String.format(
                "ID: %d\nRazón Social: %s\nRUC / DNI: %s\nTeléfono: %s\nEmail: %s\nDirección: %s\nObservaciones: %s",
                p.getId(), p.getNombre(), p.getRucDni(), p.getTelefono(), p.getCorreo(), p.getDireccion(),
                p.getObservaciones() != null ? p.getObservaciones() : ""
        );
        JOptionPane.showMessageDialog(this, msg, "Detalle de Proveedor", JOptionPane.INFORMATION_MESSAGE);
    }

    private void editarProveedorSeleccionado() {
        ProveedorDTO p = obtenerSeleccionado();
        if (p != null) {
            abrirFormularioProveedor(p);
        }
    }

    private void btnDelAction(JButton btn) {
        btn.addActionListener(e -> {
            ProveedorDTO p = obtenerSeleccionado();
            if (p == null) return;

            int opt = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar el proveedor " + p.getNombre() + "?", "Eliminar", JOptionPane.YES_NO_OPTION);
            if (opt == JOptionPane.YES_OPTION) {
                new Thread(() -> {
                    try {
                        catalogoService.eliminarProveedor(p.getId());
                        SwingUtilities.invokeLater(() -> {
                            JOptionPane.showMessageDialog(this, "Proveedor eliminado correctamente.");
                            cargarProveedores("");
                        });
                    } catch (Exception ex) {
                        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
                    }
                }).start();
            }
        });
    }

    private void abrirFormularioProveedor(ProveedorDTO prov) {
        JDialog dlg = new JDialog((Frame) null, prov == null ? "Nuevo Proveedor" : "Editar Proveedor", true);
        dlg.setSize(400, 440);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel pnlCampos = new JPanel(new GridLayout(6, 2, 10, 15));
        pnlCampos.setBackground(Color.WHITE);
        pnlCampos.setBorder(new EmptyBorder(20, 20, 20, 20));

        JTextField tfNombre = UITheme.createTextField();
        JTextField tfDoc = UITheme.createTextField();
        JTextField tfTel = UITheme.createTextField();
        JTextField tfEmail = UITheme.createTextField();
        JTextField tfDir = UITheme.createTextField();
        JTextField tfObs = UITheme.createTextField();

        if (prov != null) {
            tfNombre.setText(prov.getNombre());
            tfDoc.setText(prov.getRucDni());
            tfTel.setText(prov.getTelefono());
            tfEmail.setText(prov.getCorreo());
            tfDir.setText(prov.getDireccion());
            tfObs.setText(prov.getObservaciones());
        }

        pnlCampos.add(new JLabel("Nombre / R. Social:")); pnlCampos.add(tfNombre);
        pnlCampos.add(new JLabel("RUC / DNI:")); pnlCampos.add(tfDoc);
        pnlCampos.add(new JLabel("Teléfono:")); pnlCampos.add(tfTel);
        pnlCampos.add(new JLabel("Email:")); pnlCampos.add(tfEmail);
        pnlCampos.add(new JLabel("Dirección:")); pnlCampos.add(tfDir);
        pnlCampos.add(new JLabel("Observaciones:")); pnlCampos.add(tfObs);

        JButton btnGuardar = UITheme.createButton("Guardar", UITheme.COLOR_SUCCESS, Color.WHITE, 120, 36);
        btnGuardar.addActionListener(e -> {
            try {
                ProveedorDTO p = prov == null ? new ProveedorDTO() : prov;
                p.setNombre(tfNombre.getText().trim());
                p.setRucDni(tfDoc.getText().trim());
                p.setTelefono(tfTel.getText().trim());
                p.setCorreo(tfEmail.getText().trim());
                p.setDireccion(tfDir.getText().trim());
                p.setObservaciones(tfObs.getText().trim());
                p.setTipoProveedorId(1); // Default

                if (prov == null) {
                    catalogoService.crearProveedor(p);
                } else {
                    catalogoService.actualizarProveedor(p);
                }

                JOptionPane.showMessageDialog(dlg, "Proveedor guardado correctamente.");
                dlg.dispose();
                cargarProveedores("");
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
}
