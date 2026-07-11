package post_front_jframe;

import com.pos.service.ReporteService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Vista de Dashboard combinando métricas y tarjetas premium de acceso rápido estilo Laravel.
 */
public class DashboardPanel extends javax.swing.JPanel {

    private final ReporteService reporteService = new ReporteService();

    private JLabel lblVentasHoy;
    private JLabel lblComprasHoy;
    private JLabel lblVentasPendientes;
    private JLabel lblBajoStock;
    private JPanel panelActividad;

    public DashboardPanel() {
        initUI();
        cargarDatos();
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

        // 1. PANEL SUPERIOR: Saludo de bienvenida
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setOpaque(false);

        JLabel lblBienvenida = new JLabel("Bienvenido de vuelta, Administrador");
        lblBienvenida.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblBienvenida.setForeground(new Color(30, 41, 59)); // slate-800

        JLabel lblSub = new JLabel("Aquí puedes administrar todas las funciones de tu negocio");
        lblSub.setFont(UITheme.FONT_SUBTITLE);
        lblSub.setForeground(UITheme.TEXT_MUTED);

        pnlHeader.add(lblBienvenida, BorderLayout.NORTH);
        pnlHeader.add(lblSub, BorderLayout.SOUTH);

        // 2. GRID DE MÉTRICAS (Fila de 4 tarjetas arriba)
        JPanel pnlMetrics = new JPanel(new GridLayout(1, 4, 15, 0));
        pnlMetrics.setOpaque(false);

        JPanel cardVentas = crearCardEstadistica("VENTAS DE HOY", "S/ 0.00", new Color(239, 246, 255), UITheme.COLOR_BORDER_HOVER, "🛍️");
        lblVentasHoy = (JLabel) ((JPanel) cardVentas.getComponent(0)).getComponent(2);

        JPanel cardCompras = crearCardEstadistica("COMPRAS DE HOY", "S/ 0.00", new Color(240, 253, 244), UITheme.COLOR_SUCCESS, "📥");
        lblComprasHoy = (JLabel) ((JPanel) cardCompras.getComponent(0)).getComponent(2);

        JPanel cardPendientes = crearCardEstadistica("VENTAS PENDIENTES", "0", new Color(254, 243, 199), UITheme.COLOR_AMBER, "⏳");
        lblVentasPendientes = (JLabel) ((JPanel) cardPendientes.getComponent(0)).getComponent(2);

        JPanel cardStock = crearCardEstadistica("STOCK CRÍTICO", "0", new Color(254, 242, 242), UITheme.COLOR_DANGER, "⚠️");
        lblBajoStock = (JLabel) ((JPanel) cardStock.getComponent(0)).getComponent(2);

        pnlMetrics.add(cardVentas);
        pnlMetrics.add(cardCompras);
        pnlMetrics.add(cardPendientes);
        pnlMetrics.add(cardStock);

        // 3. PANEL CENTRAL: GRID DE ACCESOS RÁPIDOS Y ACTIVIDAD RECIENTE (Dividido en 2 columnas)
        JPanel pnlCentral = new JPanel(new GridLayout(1, 2, 20, 0));
        pnlCentral.setOpaque(false);

        // Columna Izquierda: Actividad Reciente
        JPanel pnlActividadCont = UITheme.createCardPanel();
        JLabel lblActTitulo = new JLabel("Actividad Reciente");
        lblActTitulo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblActTitulo.setForeground(UITheme.TEXT_PRIMARY);
        pnlActividadCont.add(lblActTitulo, BorderLayout.NORTH);

        panelActividad = new JPanel();
        panelActividad.setBackground(Color.WHITE);
        panelActividad.setLayout(new BoxLayout(panelActividad, BoxLayout.Y_AXIS));
        panelActividad.setBorder(new EmptyBorder(10, 0, 0, 0));

        JScrollPane scrollAct = UITheme.createScrollPane(panelActividad);
        pnlActividadCont.add(scrollAct, BorderLayout.CENTER);

        // Columna Derecha: Tarjetas de Accesos Rápidos
        JPanel pnlAccesos = new JPanel(new GridLayout(2, 2, 15, 15));
        pnlAccesos.setOpaque(false);

        pnlAccesos.add(crearCardAcceso("Nueva Venta", "Registrar cobros en caja", UITheme.COLOR_SUCCESS, "🛍️"));
        pnlAccesos.add(crearCardAcceso("Inventario", "Ver y editar productos", UITheme.COLOR_CYAN, "📦"));
        pnlAccesos.add(crearCardAcceso("Clientes", "Registrar y buscar clientes", UITheme.COLOR_INDIGO, "👥"));
        pnlAccesos.add(crearCardAcceso("Reportes", "Exportar estadísticas PDF", UITheme.COLOR_ROSE, "📊"));

        pnlCentral.add(pnlActividadCont);
        pnlCentral.add(pnlAccesos);

        // Contenedor general vertical
        JPanel pnlContenidoGral = new JPanel();
        pnlContenidoGral.setOpaque(false);
        pnlContenidoGral.setLayout(new BoxLayout(pnlContenidoGral, BoxLayout.Y_AXIS));
        
        pnlContenidoGral.add(pnlHeader);
        pnlContenidoGral.add(Box.createRigidArea(new Dimension(0, 15)));
        pnlContenidoGral.add(pnlMetrics);
        pnlContenidoGral.add(Box.createRigidArea(new Dimension(0, 20)));
        pnlContenidoGral.add(pnlCentral);

        add(pnlContenidoGral, BorderLayout.CENTER);
    }

    private JPanel crearCardEstadistica(String titulo, String valorInicial, Color bg, Color textCol, String icono) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(bg);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UITheme.COLOR_BORDER, 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JPanel pnlTexto = new JPanel();
        pnlTexto.setOpaque(false);
        pnlTexto.setLayout(new BoxLayout(pnlTexto, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel(titulo);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(UITheme.TEXT_MUTED);

        JLabel lblVal = new JLabel(valorInicial);
        lblVal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblVal.setForeground(textCol);

        pnlTexto.add(lblTitle);
        pnlTexto.add(Box.createRigidArea(new Dimension(0, 4)));
        pnlTexto.add(lblVal);

        JLabel lblIcon = new JLabel(icono);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        card.add(pnlTexto, BorderLayout.CENTER);
        card.add(lblIcon, BorderLayout.EAST);

        return card;
    }

    private JPanel crearCardAcceso(String titulo, String desc, Color colorBorde, String icono) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Borde inferior estilo Laravel
                g2d.setColor(colorBorde);
                g2d.fillRect(0, getHeight() - 4, getWidth(), 4);
                g2d.dispose();
            }
        };
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UITheme.COLOR_BORDER, 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel pnlIcono = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(colorBorde.getRed(), colorBorde.getGreen(), colorBorde.getBlue(), 30));
                g2d.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2d.dispose();
            }
        };
        pnlIcono.setOpaque(false);
        pnlIcono.setPreferredSize(new Dimension(42, 42));
        pnlIcono.setMaximumSize(new Dimension(42, 42));
        JLabel lblIcon = new JLabel(icono, SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        pnlIcono.add(lblIcon, BorderLayout.CENTER);

        JPanel pnlTexto = new JPanel();
        pnlTexto.setOpaque(false);
        pnlTexto.setLayout(new BoxLayout(pnlTexto, BoxLayout.Y_AXIS));
        pnlTexto.setBorder(new EmptyBorder(0, 10, 0, 0));

        JLabel lblTitle = new JLabel(titulo);
        lblTitle.setFont(UITheme.FONT_BOLD_TEXT);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);

        JLabel lblDesc = new JLabel("<html>" + desc + "</html>");
        lblDesc.setFont(UITheme.FONT_SUBTITLE);
        lblDesc.setForeground(UITheme.TEXT_MUTED);

        pnlTexto.add(lblTitle);
        pnlTexto.add(Box.createRigidArea(new Dimension(0, 4)));
        pnlTexto.add(lblDesc);

        card.add(pnlIcono, BorderLayout.WEST);
        card.add(pnlTexto, BorderLayout.CENTER);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(colorBorde, 1, true),
                        new EmptyBorder(15, 15, 15, 15)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(UITheme.COLOR_BORDER, 1, true),
                        new EmptyBorder(15, 15, 15, 15)
                ));
            }
        });

        return card;
    }

    public void cargarDatos() {
        new Thread(() -> {
            try {
                Map<String, Object> data = reporteService.dashboardData();

                BigDecimal ventasHoy = (BigDecimal) data.getOrDefault("ventasHoy", BigDecimal.ZERO);
                BigDecimal comprasHoy = (BigDecimal) data.getOrDefault("comprasHoy", BigDecimal.ZERO);
                Integer pendientes = (Integer) data.getOrDefault("ventasPendientes", 0);
                Integer bajoStock = (Integer) data.getOrDefault("productosBajoStock", 0);

                SwingUtilities.invokeLater(() -> {
                    lblVentasHoy.setText(String.format("S/ %.2f", ventasHoy));
                    lblComprasHoy.setText(String.format("S/ %.2f", comprasHoy));
                    lblVentasPendientes.setText(pendientes.toString());
                    lblBajoStock.setText(bajoStock.toString());

                    panelActividad.removeAll();
                    List<Map<String, Object>> actividad = (List<Map<String, Object>>) data.get("actividad");
                    if (actividad == null || actividad.isEmpty()) {
                        JLabel lblNoAct = new JLabel("No hay transacciones registradas el día de hoy.");
                        lblNoAct.setFont(UITheme.FONT_REGULAR_TEXT);
                        lblNoAct.setForeground(UITheme.TEXT_MUTED);
                        panelActividad.add(lblNoAct);
                    } else {
                        for (Map<String, Object> item : actividad) {
                            JPanel pnlFila = new JPanel(new BorderLayout());
                            pnlFila.setOpaque(false);
                            pnlFila.setBorder(new EmptyBorder(8, 5, 8, 5));

                            JLabel lblTitulo = new JLabel((String) item.get("title"));
                            lblTitulo.setFont(UITheme.FONT_BOLD_TEXT);
                            lblTitulo.setForeground(UITheme.TEXT_PRIMARY);

                            JLabel lblMeta = new JLabel((String) item.get("meta"));
                            lblMeta.setFont(UITheme.FONT_SUBTITLE);
                            lblMeta.setForeground(UITheme.TEXT_MUTED);

                            JPanel pnlSub = new JPanel();
                            pnlSub.setOpaque(false);
                            pnlSub.setLayout(new BoxLayout(pnlSub, BoxLayout.Y_AXIS));
                            pnlSub.add(lblTitulo);
                            pnlSub.add(lblMeta);

                            JLabel lblRight = new JLabel((String) item.get("right"));
                            lblRight.setFont(UITheme.FONT_BOLD_TEXT);
                            lblRight.setForeground(UITheme.TEXT_PRIMARY);

                            pnlFila.add(pnlSub, BorderLayout.CENTER);
                            pnlFila.add(lblRight, BorderLayout.EAST);

                            JSeparator fSep = new JSeparator();
                            fSep.setForeground(UITheme.COLOR_BORDER);

                            panelActividad.add(pnlFila);
                            panelActividad.add(fSep);
                        }
                    }
                    panelActividad.revalidate();
                    panelActividad.repaint();
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    lblVentasHoy.setText("S/ —");
                    lblComprasHoy.setText("S/ —");
                });
            }
        }).start();
    }
}
