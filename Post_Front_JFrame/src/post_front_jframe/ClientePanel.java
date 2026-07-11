package post_front_jframe;

import com.pos.dto.ClienteDTO;
import com.pos.service.CatalogoService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel para la consulta y administración (CRUD) de Clientes.
 */
public class ClientePanel extends javax.swing.JPanel {

    private final CatalogoService catalogoService = new CatalogoService();

    private JTable tblClientes;
    private DefaultTableModel modelClientes;
    private JTextField txtBuscar;

    public ClientePanel() {
        initUI();
        cargarClientes("");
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

        JLabel lblTitle = new JLabel("Directorio de Clientes");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        
        JLabel lblDesc = new JLabel("Mantenimiento y administración de clientes registrados en el sistema.");
        lblDesc.setFont(UITheme.FONT_SUBTITLE);
        lblDesc.setForeground(UITheme.TEXT_MUTED);

        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblDesc, BorderLayout.SOUTH);

        // Barra superior de búsquedas y nuevo cliente
        JPanel panelAcciones = new JPanel(new BorderLayout());
        panelAcciones.setOpaque(false);

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelFiltros.setOpaque(false);
        panelFiltros.add(new JLabel("Buscador:"));
        txtBuscar = UITheme.createTextField();
        txtBuscar.setPreferredSize(new Dimension(200, 32));
        panelFiltros.add(txtBuscar);

        JButton btnBuscar = UITheme.createButton("Buscar", UITheme.COLOR_INDIGO, Color.WHITE, 90, 32);
        btnBuscar.addActionListener(e -> cargarClientes(txtBuscar.getText().trim()));
        panelFiltros.add(btnBuscar);

        JButton btnNuevo = UITheme.createButton("Nuevo Cliente", UITheme.COLOR_SUCCESS, Color.WHITE, 140, 32);
        btnNuevo.addActionListener(e -> abrirFormularioCliente(null));
        
        panelAcciones.add(panelFiltros, BorderLayout.WEST);
        panelAcciones.add(UITheme.createActionsRightPanel(btnNuevo), BorderLayout.EAST);

        // Card Contenedor de la Tabla
        JPanel pnlTabla = UITheme.createCardPanel();
        modelClientes = new DefaultTableModel(new String[]{"ID", "Nombre / Razón Social", "DNI / RUC", "Teléfono", "Email", "Dirección"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblClientes = new JTable(modelClientes);
        UITheme.styleTable(tblClientes);

        JScrollPane scroll = UITheme.createScrollPane(tblClientes);
        pnlTabla.add(scroll, BorderLayout.CENTER);

        // Botones CRUD abajo
        JPanel pnlBotonesCrud = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        pnlBotonesCrud.setOpaque(false);

        JButton btnVer = UITheme.createButton("Ver Detalle", new Color(243, 244, 246), UITheme.TEXT_PRIMARY, 110, 32);
        btnVer.setBorder(new LineBorder(UITheme.COLOR_BORDER, 1, true));
        btnVer.addActionListener(e -> verDetalleCliente());
        pnlBotonesCrud.add(btnVer);

        JButton btnEditar = UITheme.createButton("Editar", UITheme.COLOR_AMBER, Color.WHITE, 90, 32);
        btnEditar.addActionListener(e -> editarClienteSeleccionado());
        pnlBotonesCrud.add(btnEditar);

        JButton btnEliminar = UITheme.createButton("Eliminar", UITheme.COLOR_DANGER, Color.WHITE, 95, 32);
        btnEliminar.addActionListener(e -> eliminarClienteSeleccionado());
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

    private void cargarClientes(String query) {
        new Thread(() -> {
            try {
                // CORRECCIÓN DE PAGINACIÓN: pagina = 1, porPagina = 100
                List<ClienteDTO> lista = catalogoService.listarClientes(query, 1, 100);
                SwingUtilities.invokeLater(() -> {
                    modelClientes.setRowCount(0);
                    for (ClienteDTO c : lista) {
                        modelClientes.addRow(new Object[]{
                                c.getId(),
                                c.getNombre(),
                                c.getDocumento(),
                                c.getTelefono(),
                                c.getEmail(),
                                c.getDireccion()
                        });
                    }
                });
            } catch (Exception ignore) {}
        }).start();
    }

    private ClienteDTO obtenerSeleccionado() {
        int row = tblClientes.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente de la tabla.", "Operación", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        Integer id = (Integer) tblClientes.getValueAt(row, 0);
        
        // Buscar el cliente completo por ID llamando a la base de datos
        try {
            List<ClienteDTO> todos = catalogoService.listarClientes(null, 1, 500);
            for (ClienteDTO c : todos) {
                if (c.getId().equals(id)) return c;
            }
        } catch (Exception ignore) {}
        return null;
    }

    private void verDetalleCliente() {
        ClienteDTO c = obtenerSeleccionado();
        if (c == null) return;

        String msg = String.format(
                "ID: %d\nNombre: %s\nDocumento (DNI/RUC): %s\nTeléfono: %s\nEmail: %s\nDirección: %s",
                c.getId(), c.getNombre(), c.getDocumento(), c.getTelefono(), c.getEmail(), c.getDireccion()
        );
        JOptionPane.showMessageDialog(this, msg, "Detalle de Cliente", JOptionPane.INFORMATION_MESSAGE);
    }

    private void editarClienteSeleccionado() {
        ClienteDTO c = obtenerSeleccionado();
        if (c != null) {
            abrirFormularioCliente(c);
        }
    }

    private void eliminarClienteSeleccionado() {
        ClienteDTO c = obtenerSeleccionado();
        if (c == null) return;

        int opt = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar el cliente " + c.getNombre() + "?", "Eliminar", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            new Thread(() -> {
                try {
                    catalogoService.eliminarCliente(c.getId());
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this, "Cliente eliminado correctamente.");
                        cargarClientes("");
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
                }
            }).start();
        }
    }

    private void abrirFormularioCliente(ClienteDTO cli) {
        JDialog dlg = new JDialog((Frame) null, cli == null ? "Nuevo Cliente" : "Editar Cliente", true);
        dlg.setSize(400, 400);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel pnlCampos = new JPanel(new GridLayout(5, 2, 10, 15));
        pnlCampos.setBackground(Color.WHITE);
        pnlCampos.setBorder(new EmptyBorder(20, 20, 20, 20));

        JTextField tfNombre = UITheme.createTextField();
        JTextField tfDoc = UITheme.createTextField();
        JTextField tfTel = UITheme.createTextField();
        JTextField tfEmail = UITheme.createTextField();
        JTextField tfDir = UITheme.createTextField();

        if (cli != null) {
            tfNombre.setText(cli.getNombre());
            tfDoc.setText(cli.getDocumento());
            tfTel.setText(cli.getTelefono());
            tfEmail.setText(cli.getEmail());
            tfDir.setText(cli.getDireccion());
        }

        pnlCampos.add(new JLabel("Nombre / R. Social:")); pnlCampos.add(tfNombre);
        pnlCampos.add(new JLabel("DNI / RUC:")); pnlCampos.add(tfDoc);
        pnlCampos.add(new JLabel("Teléfono:")); pnlCampos.add(tfTel);
        pnlCampos.add(new JLabel("Email:")); pnlCampos.add(tfEmail);
        pnlCampos.add(new JLabel("Dirección:")); pnlCampos.add(tfDir);

        JButton btnGuardar = UITheme.createButton("Guardar", UITheme.COLOR_SUCCESS, Color.WHITE, 120, 36);
        btnGuardar.addActionListener(e -> {
            try {
                ClienteDTO c = cli == null ? new ClienteDTO() : cli;
                c.setNombre(tfNombre.getText().trim());
                c.setDocumento(tfDoc.getText().trim());
                c.setTelefono(tfTel.getText().trim());
                c.setEmail(tfEmail.getText().trim());
                c.setDireccion(tfDir.getText().trim());

                if (cli == null) {
                    catalogoService.crearCliente(c);
                } else {
                    catalogoService.actualizarCliente(c);
                }

                JOptionPane.showMessageDialog(dlg, "Cliente guardado correctamente.");
                dlg.dispose();
                cargarClientes("");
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
