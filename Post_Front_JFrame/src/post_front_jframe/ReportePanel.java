package post_front_jframe;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;
import com.pos.dto.ProductoDTO;
import com.pos.service.ProductoService;
import com.pos.service.ReporteService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Panel de Reportes.
 * Permite visualizar reportes en tiempo real, exportarlos a PDF real (OpenPDF)
 * e imprimir directamente con el diálogo de impresión del sistema operativo.
 *
 * Nota de imports: se usan nombres calificados para com.lowagie.text.Font
 * para evitar ambigüedad con java.awt.Font.
 */
public class ReportePanel extends javax.swing.JPanel {

    private final ReporteService reporteService = new ReporteService();
    private final ProductoService productoService = new ProductoService();

    public ReportePanel() {
        initUI();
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

        // ---- Encabezado ----
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setOpaque(false);

        JLabel lblTitle = new JLabel("Centro de Reportes");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);

        JLabel lblDesc = new JLabel("Genera, visualiza e imprime reportes analíticos del rendimiento del negocio.");
        lblDesc.setFont(UITheme.FONT_SUBTITLE);
        lblDesc.setForeground(UITheme.TEXT_MUTED);

        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblDesc, BorderLayout.SOUTH);

        // ---- Grid 2x2 de tarjetas ----
        JPanel pnlCentro = new JPanel(new GridLayout(2, 2, 20, 20));
        pnlCentro.setOpaque(false);

        pnlCentro.add(crearCardReporte(
                "Reporte de Ventas",
                "Visualiza la facturación por cajero, métodos de pago e ingresos diarios.",
                UITheme.COLOR_BORDER_HOVER,
                "ventas"
        ));
        pnlCentro.add(crearCardReporte(
                "Reporte de Compras",
                "Monitorea el inventario adquirido de proveedores y las salidas de capital.",
                UITheme.COLOR_PURPLE,
                "compras"
        ));
        pnlCentro.add(crearCardReporte(
                "Margen de Ganancias",
                "Muestra la rentabilidad neta entre el costo de compra y precio de venta.",
                UITheme.COLOR_AMBER,
                "ganancias"
        ));
        pnlCentro.add(crearCardReporte(
                "Alerta de Bajo Stock",
                "Audita los productos con stock crítico por debajo del mínimo de alerta.",
                UITheme.COLOR_DANGER,
                "stock"
        ));

        JPanel pnlGeneral = new JPanel(new BorderLayout(0, 20));
        pnlGeneral.setOpaque(false);
        pnlGeneral.add(pnlHeader, BorderLayout.NORTH);
        pnlGeneral.add(pnlCentro, BorderLayout.CENTER);

        add(pnlGeneral, BorderLayout.CENTER);
    }

    /**
     * Construye una tarjeta de reporte con botones: Visualizar, Imprimir, PDF.
     */
    private JPanel crearCardReporte(String titulo, String desc, Color colorBorde, String tipo) {
        JPanel card = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(colorBorde);
                g2d.fillRect(0, getHeight() - 4, getWidth(), 4);
                g2d.dispose();
            }
        };
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UITheme.COLOR_BORDER, 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));

        // Texto descriptivo
        JPanel pnlTexto = new JPanel();
        pnlTexto.setOpaque(false);
        pnlTexto.setLayout(new BoxLayout(pnlTexto, BoxLayout.Y_AXIS));

        // java.awt.Font sin ambigüedad porque com.lowagie.text.Font no está importado sin calificar
        JLabel lblCardTitle = new JLabel(titulo);
        lblCardTitle.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 16));
        lblCardTitle.setForeground(UITheme.TEXT_PRIMARY);

        JLabel lblCardDesc = new JLabel("<html>" + desc + "</html>");
        lblCardDesc.setFont(UITheme.FONT_REGULAR_TEXT);
        lblCardDesc.setForeground(UITheme.TEXT_MUTED);

        pnlTexto.add(lblCardTitle);
        pnlTexto.add(Box.createRigidArea(new Dimension(0, 8)));
        pnlTexto.add(lblCardDesc);

        // Botones de acción
        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlBotones.setOpaque(false);

        JButton btnVer = UITheme.createButton("Visualizar", new Color(243, 244, 246), UITheme.TEXT_PRIMARY, 95, 30);
        btnVer.setBorder(new LineBorder(UITheme.COLOR_BORDER, 1, true));
        btnVer.addActionListener(e -> visualizarReporte(tipo, titulo));

        JButton btnImprimir = UITheme.createButton("Imprimir", new Color(37, 99, 235), Color.WHITE, 90, 30);
        btnImprimir.addActionListener(e -> imprimirReporte(tipo, titulo));

        JButton btnPDF = UITheme.createButton("PDF", UITheme.COLOR_DANGER, Color.WHITE, 70, 30);
        btnPDF.addActionListener(e -> exportarPDF(tipo, titulo));

        pnlBotones.add(btnVer);
        pnlBotones.add(btnImprimir);
        pnlBotones.add(btnPDF);

        card.add(pnlTexto, BorderLayout.CENTER);
        card.add(pnlBotones, BorderLayout.SOUTH);

        // Efecto hover del borde
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(colorBorde, 1, true),
                        new EmptyBorder(20, 20, 20, 20)
                ));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(UITheme.COLOR_BORDER, 1, true),
                        new EmptyBorder(20, 20, 20, 20)
                ));
            }
        });

        return card;
    }

    // =====================================================================
    // VISUALIZAR REPORTE EN APP
    // =====================================================================

    /**
     * Carga y muestra los datos del reporte seleccionado en un JDialog con JTable.
     */
    private void visualizarReporte(String tipo, String titulo) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Reporte: " + titulo, true);
        dlg.setSize(700, 480);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout(10, 10));

        DefaultTableModel model = new DefaultTableModel();
        JTable table = new JTable(model);
        UITheme.styleTable(table);

        new Thread(() -> cargarDatosEnModelo(tipo, model)).start();

        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        pnlFooter.setOpaque(false);

        JButton btnImprimir = UITheme.createButton("Imprimir", new Color(37, 99, 235), Color.WHITE, 100, 32);
        btnImprimir.addActionListener(e -> imprimirTabla(table, titulo));

        JButton btnPDF = UITheme.createButton("Exportar PDF", UITheme.COLOR_DANGER, Color.WHITE, 120, 32);
        btnPDF.addActionListener(e -> exportarTablaAPDF(table, tipo, titulo, dlg));

        JButton btnCerrar = UITheme.createButton("Cerrar", new Color(243, 244, 246), UITheme.TEXT_PRIMARY, 90, 32);
        btnCerrar.setBorder(new LineBorder(UITheme.COLOR_BORDER, 1, true));
        btnCerrar.addActionListener(e -> dlg.dispose());

        pnlFooter.add(btnImprimir);
        pnlFooter.add(btnPDF);
        pnlFooter.add(btnCerrar);

        dlg.add(UITheme.createScrollPane(table), BorderLayout.CENTER);
        dlg.add(pnlFooter, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    /**
     * Llena el DefaultTableModel con los datos del reporte indicado por tipo.
     */
    @SuppressWarnings("unchecked")
    private void cargarDatosEnModelo(String tipo, DefaultTableModel model) {
        try {
            if ("stock".equals(tipo)) {
                SwingUtilities.invokeLater(() ->
                        model.setColumnIdentifiers(new String[]{"ID", "Código", "Producto", "Precio", "Stock Actual"})
                );
                List<ProductoDTO> lista = productoService.listar(null, null, null, 1, 500);
                SwingUtilities.invokeLater(() -> {
                    for (ProductoDTO p : lista) {
                        if (p.getStock().compareTo(new BigDecimal("15")) <= 0) {
                            model.addRow(new Object[]{
                                    p.getId(), p.getCodigoBarras(), p.getNombre(),
                                    "S/ " + p.getPrecio(), p.getStock()
                            });
                        }
                    }
                });

            } else if ("ventas".equals(tipo)) {
                SwingUtilities.invokeLater(() ->
                        model.setColumnIdentifiers(new String[]{"Indicador", "Valor"})
                );
                Map<String, Object> data = reporteService.dashboardData();
                SwingUtilities.invokeLater(() -> {
                    model.addRow(new Object[]{"Ventas Hoy", "S/ " + data.getOrDefault("ventasHoy", "0.00")});
                    model.addRow(new Object[]{"Total Ventas Registradas", data.getOrDefault("totalVentas", 0)});
                    model.addRow(new Object[]{"Ventas Pendientes", data.getOrDefault("ventasPendientes", 0)});
                });

            } else if ("compras".equals(tipo)) {
                SwingUtilities.invokeLater(() ->
                        model.setColumnIdentifiers(new String[]{"Indicador", "Valor"})
                );
                Map<String, Object> data = reporteService.dashboardData();
                SwingUtilities.invokeLater(() -> {
                    model.addRow(new Object[]{"Compras Hoy", "S/ " + data.getOrDefault("comprasHoy", "0.00")});
                    model.addRow(new Object[]{"Total Compras Registradas", data.getOrDefault("totalCompras", 0)});
                });

            } else { // ganancias
                SwingUtilities.invokeLater(() ->
                        model.setColumnIdentifiers(new String[]{"Indicador", "Valor"})
                );
                Map<String, Object> data = reporteService.dashboardData();
                SwingUtilities.invokeLater(() -> {
                    model.addRow(new Object[]{"Ventas del Día", "S/ " + data.getOrDefault("ventasHoy", "0.00")});
                    model.addRow(new Object[]{"Compras del Día", "S/ " + data.getOrDefault("comprasHoy", "0.00")});
                    model.addRow(new Object[]{"Productos Bajo Stock", data.getOrDefault("productosBajoStock", 0)});
                    model.addRow(new Object[]{"Total Clientes", data.getOrDefault("totalClientes", 0)});
                });
            }
        } catch (Exception ignore) {}
    }

    // =====================================================================
    // IMPRIMIR CON DIÁLOGO DEL SISTEMA (PrinterJob)
    // =====================================================================

    /**
     * Carga los datos del reporte y abre el diálogo de impresión nativo del OS.
     */
    private void imprimirReporte(String tipo, String titulo) {
        DefaultTableModel model = new DefaultTableModel();
        JTable table = new JTable(model);
        UITheme.styleTable(table);

        new Thread(() -> {
            cargarDatosEnModelo(tipo, model);
            // Esperar brevemente a que el modelo se llene en el EDT
            try { Thread.sleep(900); } catch (InterruptedException ignored) {}
            SwingUtilities.invokeLater(() -> imprimirTabla(table, titulo));
        }).start();
    }

    /**
     * Abre el diálogo de impresión nativo del sistema para imprimir una JTable.
     * Usa JTable.print() que internamente abre PrinterJob con diálogo.
     */
    private void imprimirTabla(JTable table, String titulo) {
        try {
            // messageFormat para header y footer de impresión
            java.text.MessageFormat headerFmt = new java.text.MessageFormat("Sistema POS — " + titulo);
            java.text.MessageFormat footerFmt = new java.text.MessageFormat("Página {0}");

            boolean printed = table.print(
                    JTable.PrintMode.FIT_WIDTH,
                    headerFmt,
                    footerFmt,
                    true,    // showPrintDialog: abre el diálogo nativo de impresión
                    null,    // PrintRequestAttributeSet (null = default)
                    true     // interactive: bloquea mientras imprime
            );

            if (!printed) {
                JOptionPane.showMessageDialog(this,
                        "Impresión cancelada.", "Imprimir", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al imprimir: " + ex.getMessage(), "Error de Impresión", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =====================================================================
    // EXPORTAR PDF REAL CON OPENPDF
    // =====================================================================

    /**
     * Carga los datos del reporte y los exporta a PDF con OpenPDF.
     */
    private void exportarPDF(String tipo, String titulo) {
        DefaultTableModel model = new DefaultTableModel();
        JTable table = new JTable(model);

        new Thread(() -> {
            cargarDatosEnModelo(tipo, model);
            try { Thread.sleep(900); } catch (InterruptedException ignored) {}
            SwingUtilities.invokeLater(() -> exportarTablaAPDF(table, tipo, titulo, ReportePanel.this));
        }).start();
    }

    /**
     * Exporta una JTable a PDF real con OpenPDF.
     * Abre JFileChooser para que el usuario elija dónde guardar.
     * Usa nombres calificados de com.lowagie.text.Font para evitar ambigüedad con java.awt.Font.
     *
     * @param table  Tabla con datos del reporte
     * @param tipo   Tipo de reporte (ventas, compras, etc.)
     * @param titulo Título del reporte
     * @param parent Componente padre para el JFileChooser
     */
    private void exportarTablaAPDF(JTable table, String tipo, String titulo, Component parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar reporte como PDF");
        String nombreDefault = "Reporte_" + tipo + "_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".pdf";
        chooser.setSelectedFile(new File(nombreDefault));
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos PDF (*.pdf)", "pdf"));

        int result = chooser.showSaveDialog(parent);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File archivo = chooser.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
            archivo = new File(archivo.getAbsolutePath() + ".pdf");
        }
        final File archivoFinal = archivo;

        new Thread(() -> {
            try {
                Document document = new Document(PageSize.A4.rotate());
                PdfWriter.getInstance(document, new FileOutputStream(archivoFinal));
                document.open();

                // ---- Título (com.lowagie.text.Font calificado explícitamente) ----
                com.lowagie.text.Font fontTitulo = new com.lowagie.text.Font(
                        com.lowagie.text.Font.HELVETICA, 18,
                        com.lowagie.text.Font.BOLD,
                        new Color(30, 58, 138)
                );
                Paragraph paraTitulo = new Paragraph("Sistema POS — " + titulo, fontTitulo);
                paraTitulo.setAlignment(Element.ALIGN_CENTER);
                paraTitulo.setSpacingAfter(6f);
                document.add(paraTitulo);

                // ---- Fecha de generación ----
                com.lowagie.text.Font fontFecha = new com.lowagie.text.Font(
                        com.lowagie.text.Font.HELVETICA, 10,
                        com.lowagie.text.Font.ITALIC,
                        Color.GRAY
                );
                Paragraph paraFecha = new Paragraph(
                        "Generado: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")),
                        fontFecha
                );
                paraFecha.setAlignment(Element.ALIGN_CENTER);
                paraFecha.setSpacingAfter(14f);
                document.add(paraFecha);

                // ---- Separador horizontal ----
                LineSeparator separador = new LineSeparator(1f, 100f, new Color(200, 200, 200), Element.ALIGN_CENTER, -2f);
                document.add(new com.lowagie.text.Chunk(separador));

                // ---- Tabla de datos ----
                int numCols = table.getColumnCount();
                if (numCols == 0) {
                    document.add(new Paragraph("No hay datos disponibles para este reporte."));
                } else {
                    PdfPTable pdfTable = new PdfPTable(numCols);
                    pdfTable.setWidthPercentage(100f);
                    pdfTable.setSpacingBefore(14f);

                    com.lowagie.text.Font fontHeader = new com.lowagie.text.Font(
                            com.lowagie.text.Font.HELVETICA, 11,
                            com.lowagie.text.Font.BOLD,
                            Color.WHITE
                    );
                    com.lowagie.text.Font fontCell = new com.lowagie.text.Font(
                            com.lowagie.text.Font.HELVETICA, 10,
                            com.lowagie.text.Font.NORMAL,
                            Color.DARK_GRAY
                    );

                    // Encabezados de columna con fondo azul
                    for (int col = 0; col < numCols; col++) {
                        PdfPCell cell = new PdfPCell(new Phrase(table.getColumnName(col), fontHeader));
                        cell.setBackgroundColor(new Color(30, 58, 138));
                        cell.setPadding(8f);
                        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                        pdfTable.addCell(cell);
                    }

                    // Filas de datos con filas alternadas
                    for (int row = 0; row < table.getRowCount(); row++) {
                        Color bgColor = (row % 2 == 0) ? Color.WHITE : new Color(241, 245, 249);
                        for (int col = 0; col < numCols; col++) {
                            Object val = table.getValueAt(row, col);
                            String texto = (val != null) ? val.toString() : "";
                            PdfPCell cell = new PdfPCell(new Phrase(texto, fontCell));
                            cell.setBackgroundColor(bgColor);
                            cell.setPadding(6f);
                            pdfTable.addCell(cell);
                        }
                    }
                    document.add(pdfTable);
                }

                document.close();

                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(parent,
                                "PDF generado exitosamente:\n" + archivoFinal.getAbsolutePath(),
                                "PDF Exportado", JOptionPane.INFORMATION_MESSAGE)
                );

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(parent,
                                "Error al generar PDF: " + ex.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE)
                );
            }
        }).start();
    }
}
