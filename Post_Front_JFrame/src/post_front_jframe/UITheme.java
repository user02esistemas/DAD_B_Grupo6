package post_front_jframe;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Clase centralizada de diseño UI para el sistema POS.
 * Corrige problemas de repintado, tamaños enormes de botones, estilos de tablas,
 * campos de texto y componentes comunes de Swing.
 */
public class UITheme {

    // Paleta principal
    public static final Color NAV_PRIMARY_START = new Color(12, 74, 96);
    public static final Color NAV_PRIMARY_END = new Color(30, 58, 138);

    public static final Color BG_MAIN_START = new Color(249, 250, 251);
    public static final Color BG_MAIN_END = new Color(243, 244, 246);

    public static final Color COLOR_CARD_BG = Color.WHITE;
    public static final Color COLOR_BORDER = new Color(229, 231, 235);
    public static final Color COLOR_BORDER_HOVER = new Color(59, 130, 246);

    public static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    public static final Color TEXT_MUTED = new Color(107, 114, 128);

    public static final Color COLOR_SUCCESS = new Color(16, 185, 129);
    public static final Color COLOR_PURPLE = new Color(139, 92, 246);
    public static final Color COLOR_CYAN = new Color(6, 182, 212);
    public static final Color COLOR_INDIGO = new Color(99, 102, 241);
    public static final Color COLOR_AMBER = new Color(245, 158, 11);
    public static final Color COLOR_ROSE = new Color(244, 63, 94);
    public static final Color COLOR_SLATE = new Color(100, 116, 139);
    public static final Color COLOR_DANGER = new Color(239, 68, 68);

    // Fuentes
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BOLD_TEXT = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_REGULAR_TEXT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 13);

    private static final Color FIELD_BORDER = new Color(209, 213, 219);
    private static final Color FIELD_FOCUS = COLOR_BORDER_HOVER;
    private static final Color TABLE_SELECTION_BG = new Color(219, 234, 254);
    private static final Color TABLE_SELECTION_FG = TEXT_PRIMARY;

    private UITheme() {
        // Utility class
    }

    /**
     * Aplica el degradado de fondo principal sin contaminar el Graphics original.
     */
    public static void paintBackground(Graphics g, JComponent c) {
        Graphics2D g2d = (Graphics2D) g.create();
        try {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint gp = new GradientPaint(0, 0, BG_MAIN_START, 0, c.getHeight(), BG_MAIN_END);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, c.getWidth(), c.getHeight());
        } finally {
            g2d.dispose();
        }
    }

    /**
     * Card blanco con borde y padding consistente.
     */
    public static JPanel createCardPanel() {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setOpaque(true);
        pnl.setBackground(COLOR_CARD_BG);
        pnl.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));
        return pnl;
    }

    /**
     * Crea botón consistente. Soporta ancho flexible cuando width es muy grande
     * evitando preferredSize con Integer.MAX_VALUE.
     */
    public static JButton createButton(String text, Color bg, Color fg, int width, int height) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD_TEXT);
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(6, 12, 6, 12));
        btn.setBorder(new EmptyBorder(6, 12, 6, 12));

        if (height <= 0) height = 32;

        if (width > 0 && width < 10000) {
            Dimension fixed = new Dimension(width, height);
            btn.setPreferredSize(fixed);
            btn.setMinimumSize(fixed);
            btn.setMaximumSize(fixed);
        } else {
            Dimension pref = new Dimension(160, height);
            btn.setPreferredSize(pref);
            btn.setMinimumSize(new Dimension(120, height));
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        }

        Color hover = hoverColor(bg);
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(hover);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });

        return btn;
    }

    public static JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setFont(FONT_REGULAR_TEXT);
        tf.setForeground(TEXT_PRIMARY);
        tf.setBackground(Color.WHITE);
        tf.setCaretColor(TEXT_PRIMARY);
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(FIELD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        tf.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(FIELD_FOCUS, 1, true),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(FIELD_BORDER, 1, true),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)
                ));
            }
        });

        return tf;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setFont(FONT_REGULAR_TEXT);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setGridColor(new Color(243, 244, 246));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(TABLE_SELECTION_BG);
        table.setSelectionForeground(TABLE_SELECTION_FG);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setAutoCreateRowSorter(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD_TEXT);
        header.setBackground(new Color(243, 244, 246));
        header.setForeground(TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setReorderingAllowed(false);
        header.setBorder(new LineBorder(COLOR_BORDER));

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setBorder(new EmptyBorder(0, 10, 0, 10));
        table.setDefaultRenderer(Object.class, renderer);
    }

    public static JScrollPane createScrollPane(Component component) {
        JScrollPane scroll = new JScrollPane(component);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBackground(Color.WHITE);
        return scroll;
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(FONT_REGULAR_TEXT);
        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(TEXT_PRIMARY);
        comboBox.setBorder(new LineBorder(FIELD_BORDER, 1, true));
    }

    public static JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BOLD_TEXT);
        label.setForeground(new Color(55, 65, 81));
        return label;
    }

    public static JPanel createActionsRightPanel(Component component) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panel.setOpaque(false);
        panel.add(component);
        return panel;
    }

    public static Color hoverColor(Color bg) {
        if (isLight(bg)) {
            return new Color(
                    Math.max(bg.getRed() - 10, 0),
                    Math.max(bg.getGreen() - 10, 0),
                    Math.max(bg.getBlue() - 10, 0)
            );
        }
        return new Color(
                Math.min(bg.getRed() + 18, 255),
                Math.min(bg.getGreen() + 18, 255),
                Math.min(bg.getBlue() + 18, 255)
        );
    }

    private static boolean isLight(Color color) {
        double luminance = (0.299 * color.getRed()) + (0.587 * color.getGreen()) + (0.114 * color.getBlue());
        return luminance > 180;
    }
}
