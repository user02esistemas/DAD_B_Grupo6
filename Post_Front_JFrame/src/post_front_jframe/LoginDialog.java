package post_front_jframe;

import com.pos.dto.UsuarioDTO;
import com.pos.exception.ServiceException;
import com.pos.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Diálogo de Autenticación de Usuario (Login) con layout estable y sin posiciones absolutas.
 */
public class LoginDialog extends javax.swing.JDialog {

    private final AuthService authService = new AuthService();
    private UsuarioDTO usuarioAutenticado = null;

    private JTextField txtEmail;
    private JPasswordField txtPassword;
    private JButton btnIngresar;
    private JButton btnCancelar;
    private JLabel lblMensajeError;

    public LoginDialog() {
        super((Frame) null, "Acceso al Sistema POS", true);
        initUI();
    }

    private void initUI() {
        setSize(780, 440);
        setMinimumSize(new Dimension(760, 430));
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true);

        JPanel panelPrincipal = new JPanel(new GridLayout(1, 2));
        panelPrincipal.setBorder(new LineBorder(new Color(209, 213, 219), 1));
        panelPrincipal.setBackground(Color.WHITE);

        panelPrincipal.add(crearPanelBanner());
        panelPrincipal.add(crearPanelFormulario());

        setContentPane(panelPrincipal);
        getRootPane().setDefaultButton(btnIngresar);
    }

    private JPanel crearPanelBanner() {
        JPanel panelBanner = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(240, 253, 244),
                        0, getHeight(), new Color(209, 250, 229)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        panelBanner.setLayout(new BoxLayout(panelBanner, BoxLayout.Y_AXIS));
        panelBanner.setBorder(new EmptyBorder(40, 30, 40, 30));

        JPanel pnlLogoCircle = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(Color.WHITE);
                g2d.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2d.setColor(new Color(167, 243, 208));
                g2d.drawOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2d.dispose();
            }
        };
        pnlLogoCircle.setOpaque(false);
        pnlLogoCircle.setPreferredSize(new Dimension(110, 110));
        pnlLogoCircle.setMaximumSize(new Dimension(110, 110));
        pnlLogoCircle.setMinimumSize(new Dimension(110, 110));
        pnlLogoCircle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblLogoIcon = new JLabel("🏪", SwingConstants.CENTER);
        lblLogoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        pnlLogoCircle.add(lblLogoIcon, BorderLayout.CENTER);

        JLabel lblLogo = new JLabel("Sistema POS");
        lblLogo.setForeground(new Color(6, 95, 70));
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Gestión profesional de ventas");
        lblSub.setForeground(new Color(5, 150, 105));
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel pnlFeatures = new JPanel();
        pnlFeatures.setOpaque(false);
        pnlFeatures.setLayout(new BoxLayout(pnlFeatures, BoxLayout.Y_AXIS));
        pnlFeatures.setAlignmentX(Component.CENTER_ALIGNMENT);
        pnlFeatures.add(crearFilaFeature("✓ Control de inventario en tiempo real"));
        pnlFeatures.add(Box.createRigidArea(new Dimension(0, 8)));
        pnlFeatures.add(crearFilaFeature("✓ Reportes financieros detallados"));
        pnlFeatures.add(Box.createRigidArea(new Dimension(0, 8)));
        pnlFeatures.add(crearFilaFeature("✓ Múltiples métodos de pago"));

        panelBanner.add(Box.createVerticalGlue());
        panelBanner.add(pnlLogoCircle);
        panelBanner.add(Box.createRigidArea(new Dimension(0, 20)));
        panelBanner.add(lblLogo);
        panelBanner.add(Box.createRigidArea(new Dimension(0, 5)));
        panelBanner.add(lblSub);
        panelBanner.add(Box.createRigidArea(new Dimension(0, 30)));
        panelBanner.add(pnlFeatures);
        panelBanner.add(Box.createVerticalGlue());

        return panelBanner;
    }

    private JPanel crearPanelFormulario() {
        JPanel panelForm = new JPanel(new BorderLayout());
        panelForm.setBackground(Color.WHITE);
        panelForm.setBorder(new EmptyBorder(10, 35, 30, 35));

        JPanel pnlTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pnlTop.setBackground(Color.WHITE);

        JButton btnCerrarIcono = new JButton("×");
        btnCerrarIcono.setPreferredSize(new Dimension(36, 36));
        btnCerrarIcono.setFont(new Font("Segoe UI", Font.BOLD, 24));
        btnCerrarIcono.setForeground(new Color(156, 163, 175));
        btnCerrarIcono.setContentAreaFilled(false);
        btnCerrarIcono.setBorderPainted(false);
        btnCerrarIcono.setFocusPainted(false);
        btnCerrarIcono.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCerrarIcono.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnCerrarIcono.setForeground(new Color(107, 114, 128));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnCerrarIcono.setForeground(new Color(156, 163, 175));
            }
        });
        btnCerrarIcono.addActionListener(e -> System.exit(0));
        pnlTop.add(btnCerrarIcono);
        panelForm.add(pnlTop, BorderLayout.NORTH);

        JPanel pnlCampos = new JPanel();
        pnlCampos.setBackground(Color.WHITE);
        pnlCampos.setLayout(new BoxLayout(pnlCampos, BoxLayout.Y_AXIS));

        JLabel lblTitulo = new JLabel("Bienvenido de vuelta");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(31, 41, 55));
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblIndicacion = new JLabel("Ingresa tus credenciales para acceder al sistema");
        lblIndicacion.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblIndicacion.setForeground(UITheme.TEXT_MUTED);
        lblIndicacion.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtEmail = UITheme.createTextField();
        txtEmail.setText("admin@prueba.com");
        txtEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtEmail.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtPassword = new JPasswordField("admin");
        txtPassword.setFont(UITheme.FONT_REGULAR_TEXT);
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(209, 213, 219), 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblMensajeError = new JLabel(" ");
        lblMensajeError.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblMensajeError.setForeground(UITheme.COLOR_DANGER);
        lblMensajeError.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnIngresar = UITheme.createButton("Ingresar", UITheme.COLOR_SUCCESS, Color.WHITE, Integer.MAX_VALUE, 42);
        btnIngresar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnIngresar.addActionListener(e -> procesarLogin());

        btnCancelar = UITheme.createButton("Salir", new Color(243, 244, 246), new Color(107, 114, 128), Integer.MAX_VALUE, 38);
        btnCancelar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnCancelar.addActionListener(e -> System.exit(0));

        KeyAdapter enterSubmit = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    procesarLogin();
                }
            }
        };
        txtEmail.addKeyListener(enterSubmit);
        txtPassword.addKeyListener(enterSubmit);

        pnlCampos.add(Box.createVerticalGlue());
        pnlCampos.add(lblTitulo);
        pnlCampos.add(Box.createRigidArea(new Dimension(0, 4)));
        pnlCampos.add(lblIndicacion);
        pnlCampos.add(Box.createRigidArea(new Dimension(0, 25)));
        pnlCampos.add(UITheme.createFormLabel("Correo electrónico"));
        pnlCampos.add(Box.createRigidArea(new Dimension(0, 6)));
        pnlCampos.add(txtEmail);
        pnlCampos.add(Box.createRigidArea(new Dimension(0, 16)));
        pnlCampos.add(UITheme.createFormLabel("Contraseña"));
        pnlCampos.add(Box.createRigidArea(new Dimension(0, 6)));
        pnlCampos.add(txtPassword);
        pnlCampos.add(Box.createRigidArea(new Dimension(0, 8)));
        pnlCampos.add(lblMensajeError);
        pnlCampos.add(Box.createRigidArea(new Dimension(0, 10)));
        pnlCampos.add(btnIngresar);
        pnlCampos.add(Box.createRigidArea(new Dimension(0, 10)));
        pnlCampos.add(btnCancelar);
        pnlCampos.add(Box.createVerticalGlue());

        panelForm.add(pnlCampos, BorderLayout.CENTER);

        return panelForm;
    }

    private JPanel crearFilaFeature(String text) {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnl.setOpaque(false);
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(4, 120, 87));
        pnl.add(lbl);
        return pnl;
    }

    private void procesarLogin() {
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (email.isEmpty() || password.isEmpty()) {
            lblMensajeError.setText("Por favor, rellene todos los campos.");
            return;
        }

        btnIngresar.setEnabled(false);
        btnIngresar.setText("Iniciando sesión...");
        lblMensajeError.setText(" ");

        new Thread(() -> {
            try {
                UsuarioDTO user = authService.login(email, password);
                SwingUtilities.invokeLater(() -> {
                    usuarioAutenticado = user;
                    dispose();
                });
            } catch (ServiceException e) {
                SwingUtilities.invokeLater(() -> {
                    lblMensajeError.setText(e.getMessage());
                    btnIngresar.setEnabled(true);
                    btnIngresar.setText("Ingresar");
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    lblMensajeError.setText("Error de conexión con el servidor.");
                    btnIngresar.setEnabled(true);
                    btnIngresar.setText("Ingresar");
                });
            }
        }).start();
    }

    public UsuarioDTO getUsuarioAutenticado() {
        return usuarioAutenticado;
    }
}
