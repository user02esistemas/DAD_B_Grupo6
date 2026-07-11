package post_front_jframe;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Panel para la consulta y administración de Configuración de Usuarios - Diseño Estilo Laravel.
 */
public class ConfiguracionPanel extends javax.swing.JPanel {

    private JTable tblUsuarios;
    private DefaultTableModel modelUsuarios;

    public ConfiguracionPanel() {
        initUI();
        cargarUsuarios();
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

        JLabel lblTitle = new JLabel("Configuración de Usuarios y Control de Accesos ⚙️");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        
        JLabel lblDesc = new JLabel("Mantenimiento y auditoría de perfiles y credenciales de acceso al sistema.");
        lblDesc.setFont(UITheme.FONT_SUBTITLE);
        lblDesc.setForeground(UITheme.TEXT_MUTED);

        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblDesc, BorderLayout.SOUTH);

        // Card Contenedor de la Tabla
        JPanel pnlTabla = UITheme.createCardPanel();
        modelUsuarios = new DefaultTableModel(new String[]{"ID", "Nombre de Empleado", "Email de Usuario", "Rol Asignado", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblUsuarios = new JTable(modelUsuarios);
        UITheme.styleTable(tblUsuarios);

        JScrollPane scroll = UITheme.createScrollPane(tblUsuarios);
        pnlTabla.add(scroll, BorderLayout.CENTER);

        // Armar panel general
        JPanel pnlGral = new JPanel();
        pnlGral.setOpaque(false);
        pnlGral.setLayout(new BoxLayout(pnlGral, BoxLayout.Y_AXIS));

        pnlGral.add(pnlHeader);
        pnlGral.add(Box.createRigidArea(new Dimension(0, 20)));
        
        setLayout(new BorderLayout());
        add(pnlGral, BorderLayout.NORTH);
        add(pnlTabla, BorderLayout.CENTER);
    }

    private void cargarUsuarios() {
        modelUsuarios.setRowCount(0);
        modelUsuarios.addRow(new Object[]{1, "Usuario Administrador", "admin@prueba.com", "Administrador", "Activo"});
        modelUsuarios.addRow(new Object[]{2, "Usuario Manager", "manager@prueba.com", "Manager", "Activo"});
        modelUsuarios.addRow(new Object[]{3, "Usuario Vendedor", "vendedor@prueba.com", "Vendedor", "Activo"});
    }
}
