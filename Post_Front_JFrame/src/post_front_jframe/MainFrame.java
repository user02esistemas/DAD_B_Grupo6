package post_front_jframe;

import com.pos.dto.UsuarioDTO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;

/**
 * Ventana Principal de la Aplicación POS.
 * Navbar superior horizontal corregido para evitar errores visuales de repintado.
 */
public class MainFrame extends javax.swing.JFrame {

    private UsuarioDTO usuario;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pnlContenido = new JPanel(cardLayout);

    private JPanel selectedButton = null;
    private final Map<String, JPanel> navbarButtons = new HashMap<>();

    public MainFrame(UsuarioDTO usuario) {
        this.usuario = usuario;
        initUI();
    }

    private void initUI() {
        setTitle("Sistema POS");
        setSize(1320, 840);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 750));

        JPanel panelRaiz = new JPanel(new BorderLayout());
        panelRaiz.setBackground(new Color(243, 244, 246));

        // =========================
        // NAVBAR SUPERIOR
        // =========================
        JPanel pnlNavBar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                GradientPaint gp = new GradientPaint(
                        0,
                        0,
                        UITheme.NAV_PRIMARY_START,
                        getWidth(),
                        0,
                        UITheme.NAV_PRIMARY_END
                );

                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };

        pnlNavBar.setPreferredSize(new Dimension(0, 70));
        pnlNavBar.setLayout(new BorderLayout());
        pnlNavBar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, new Color(30, 58, 138)),
                new EmptyBorder(0, 20, 0, 20)
        ));

        // =========================
        // LOGO / TÍTULO
        // =========================
        JLabel lblLogo = new JLabel("Sistema POS");
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JPanel pnlIzquierdoLogo = new JPanel(new GridBagLayout());
        pnlIzquierdoLogo.setOpaque(false);
        pnlIzquierdoLogo.setPreferredSize(new Dimension(230, 70));
        pnlIzquierdoLogo.add(lblLogo);

        pnlNavBar.add(pnlIzquierdoLogo, BorderLayout.WEST);

        // =========================
        // MENÚ CENTRAL
        // =========================
        JPanel pnlMenuCentral = new JPanel();
        pnlMenuCentral.setLayout(new BoxLayout(pnlMenuCentral, BoxLayout.X_AXIS));
        pnlMenuCentral.setOpaque(false);

        pnlMenuCentral.add(Box.createHorizontalGlue());

        agregarBotonMenu(pnlMenuCentral, "Dashboard", "DASHBOARD");
        pnlMenuCentral.add(Box.createHorizontalStrut(3));
        agregarBotonMenu(pnlMenuCentral, "Ventas", "VENTAS");
        pnlMenuCentral.add(Box.createHorizontalStrut(3));
        agregarBotonMenu(pnlMenuCentral, "Devoluciones", "DEVOLUCIONES");
        pnlMenuCentral.add(Box.createHorizontalStrut(3));

        if (usuario.tieneRol("Administrador") || usuario.tieneRol("Manager")) {
            agregarBotonMenu(pnlMenuCentral, "Compras", "COMPRAS");
            pnlMenuCentral.add(Box.createHorizontalStrut(3));
        }
        agregarBotonMenu(pnlMenuCentral, "Inventario", "PRODUCTOS");
        pnlMenuCentral.add(Box.createHorizontalStrut(3));
        agregarBotonMenu(pnlMenuCentral, "Clientes", "CLIENTES");
        pnlMenuCentral.add(Box.createHorizontalStrut(3));

        if (usuario.tieneRol("Administrador") || usuario.tieneRol("Manager")) {
            agregarBotonMenu(pnlMenuCentral, "Proveedores", "PROVEEDORES");
            pnlMenuCentral.add(Box.createHorizontalStrut(3));
            agregarBotonMenu(pnlMenuCentral, "Reportes", "REPORTES");
            pnlMenuCentral.add(Box.createHorizontalStrut(3));
        }
        if (usuario.tieneRol("Administrador")) {
            agregarBotonMenu(pnlMenuCentral, "Configuración", "CONFIG");
        }

        pnlMenuCentral.add(Box.createHorizontalGlue());

        pnlNavBar.add(pnlMenuCentral, BorderLayout.CENTER);

        // =========================
        // BOTÓN CERRAR SESIÓN
        // =========================
        JPanel pnlDerecha = new JPanel(new GridBagLayout());
        pnlDerecha.setOpaque(false);
        pnlDerecha.setPreferredSize(new Dimension(170, 70));

        JButton btnLogout = new JButton("Cerrar Sesión");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setForeground(new Color(254, 226, 226));
        btnLogout.setContentAreaFilled(false);
        btnLogout.setBorderPainted(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnLogout.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnLogout.setForeground(new Color(248, 113, 113));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnLogout.setForeground(new Color(254, 226, 226));
            }
        });

        btnLogout.addActionListener(e -> confirmarCerrarSesion());

        pnlDerecha.add(btnLogout);
        pnlNavBar.add(pnlDerecha, BorderLayout.EAST);

        // =========================
        // CONTENIDO PRINCIPAL
        // =========================
        pnlContenido.setBackground(new Color(243, 244, 246));
        pnlContenido.setBorder(new EmptyBorder(15, 15, 15, 15));

        pnlContenido.add(new DashboardPanel(), "DASHBOARD");
        pnlContenido.add(new VentaPanel(usuario.getId()), "VENTAS");
        pnlContenido.add(new DevolucionPanel(usuario.getId()), "DEVOLUCIONES");

        if (usuario.tieneRol("Administrador") || usuario.tieneRol("Manager")) {
            pnlContenido.add(new CompraPanel(), "COMPRAS");
        }

        pnlContenido.add(new ProductoPanel(), "PRODUCTOS");
        pnlContenido.add(new ClientePanel(), "CLIENTES");

        if (usuario.tieneRol("Administrador") || usuario.tieneRol("Manager")) {
            pnlContenido.add(new ProveedorPanel(), "PROVEEDORES");
            pnlContenido.add(new ReportePanel(), "REPORTES");
        }

        if (usuario.tieneRol("Administrador")) {
            pnlContenido.add(new ConfiguracionPanel(), "CONFIG");
        }

        panelRaiz.add(pnlNavBar, BorderLayout.NORTH);
        panelRaiz.add(pnlContenido, BorderLayout.CENTER);

        setContentPane(panelRaiz);

        seleccionarItem("DASHBOARD", navbarButtons.get("DASHBOARD"));
    }

    private void agregarBotonMenu(JPanel panelContainer, String label, String cardName) {
        JPanel btnPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                if (selectedButton == this) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(
                            RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON
                    );

                    g2d.setColor(new Color(56, 189, 248));
                    g2d.fillRect(0, getHeight() - 4, getWidth(), 4);

                    g2d.dispose();
                }
            }
        };

        btnPanel.setOpaque(false);
        btnPanel.setBorder(new EmptyBorder(4, 8, 4, 8));
        btnPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Dimension btnSize = new Dimension(100, 54);
        btnPanel.setPreferredSize(btnSize);
        btnPanel.setMinimumSize(btnSize);
        btnPanel.setMaximumSize(btnSize);

        JLabel lblLabel = new JLabel(label);
        lblLabel.setForeground(new Color(224, 231, 239));
        lblLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        btnPanel.add(lblLabel);

        btnPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                seleccionarItem(cardName, btnPanel);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (selectedButton != btnPanel) {
                    btnPanel.setOpaque(true);

                    // Color sólido, sin transparencia.
                    // Esto evita que Swing deje manchas o textos duplicados.
                    btnPanel.setBackground(new Color(37, 99, 235));

                    lblLabel.setForeground(Color.WHITE);
                    btnPanel.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (selectedButton != btnPanel) {
                    btnPanel.setOpaque(false);
                    lblLabel.setForeground(new Color(224, 231, 239));
                    btnPanel.repaint();
                }
            }
        });

        panelContainer.add(btnPanel);
        navbarButtons.put(cardName, btnPanel);
    }

    private void seleccionarItem(String cardName, JPanel btnPanel) {
        if (btnPanel == null) {
            return;
        }

        if (selectedButton != null) {
            selectedButton.setOpaque(false);

            JLabel oldLabel = (JLabel) selectedButton.getComponent(0);
            oldLabel.setForeground(new Color(224, 231, 239));

            selectedButton.repaint();
        }

        selectedButton = btnPanel;

        selectedButton.setOpaque(true);

        // Color sólido, sin canal alpha.
        // Antes usabas new Color(30, 58, 138, 80), eso generaba el error visual.
        selectedButton.setBackground(new Color(30, 58, 138));

        JLabel newLabel = (JLabel) selectedButton.getComponent(0);
        newLabel.setForeground(Color.WHITE);

        selectedButton.repaint();

        cardLayout.show(pnlContenido, cardName);
    }

    private void confirmarCerrarSesion() {
        int opt = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea cerrar la sesión actual?",
                "Cerrar Sesión",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (opt == JOptionPane.YES_OPTION) {
            dispose();

            LoginDialog dialog = new LoginDialog();
            dialog.setVisible(true);

            UsuarioDTO user = dialog.getUsuarioAutenticado();

            if (user != null) {
                MainFrame frame = new MainFrame(user);
                frame.setVisible(true);
            }
        }
    }
}