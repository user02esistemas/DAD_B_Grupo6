package post_front_jframe;

import com.pos.dto.ProductoDTO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Diálogo modal para seleccionar un producto coincidente de una búsqueda por nombre.
 * Permite selección por teclado (flechas + Enter) y doble clic.
 */
public class BusquedaSelectorDialog extends javax.swing.JDialog {
    private ProductoDTO seleccionado = null;
    private final JList<ProductoDTO> listProductos;

    public BusquedaSelectorDialog(Frame parent, List<ProductoDTO> productos) {
        super(parent, "Seleccionar Producto", true);
        setSize(480, 320);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        DefaultListModel<ProductoDTO> model = new DefaultListModel<>();
        for (ProductoDTO p : productos) model.addElement(p);

        listProductos = new JList<>(model);
        listProductos.setFont(UITheme.FONT_REGULAR_TEXT);
        listProductos.setBorder(new EmptyBorder(5, 5, 5, 5));
        listProductos.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                ProductoDTO p = (ProductoDTO) value;
                l.setText(p.getNombre() + " (Stock: " + p.getStock() + " - S/ " + p.getPrecio() + ")");
                l.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
                return l;
            }
        });

        // Pre-seleccionar el primer producto
        if (!productos.isEmpty()) {
            listProductos.setSelectedIndex(0);
        }

        // Selección por tecla Enter
        listProductos.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    confirmarSeleccion();
                }
            }
        });

        // Selección por doble clic de mouse
        listProductos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    confirmarSeleccion();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(listProductos);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.COLOR_BORDER, 1));
        add(scroll, BorderLayout.CENTER);

        JButton btnAceptar = UITheme.createButton("Seleccionar", UITheme.COLOR_SUCCESS, Color.WHITE, 120, 35);
        btnAceptar.addActionListener(e -> confirmarSeleccion());

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        pnlBotones.add(btnAceptar);
        add(pnlBotones, BorderLayout.SOUTH);

        // Solicitar el foco en la lista al mostrar la ventana
        SwingUtilities.invokeLater(() -> listProductos.requestFocusInWindow());
    }

    private void confirmarSeleccion() {
        seleccionado = listProductos.getSelectedValue();
        dispose();
    }

    public static ProductoDTO seleccionar(Frame parent, List<ProductoDTO> productos) {
        BusquedaSelectorDialog dialog = new BusquedaSelectorDialog(parent, productos);
        dialog.setVisible(true);
        return dialog.seleccionado;
    }
}
