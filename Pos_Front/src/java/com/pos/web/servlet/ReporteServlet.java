package com.pos.web.servlet;

import com.pos.dto.VentaDTO;
import com.pos.exception.ServiceException;
import com.pos.service.ReporteService;
import com.pos.service.VentaService;
import com.pos.web.helper.WebHelper;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.awt.Color;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Servlet de Reportes con exportacion PDF (OpenPDF).
 * Rutas:
 *   GET /reportes            → menu
 *   GET /reportes?tipo=ventas|compras|ganancias|inventario
 *   GET /reportes?accion=exportar&tipo=ventas|compras|ganancias
 */
@WebServlet(name = "ReporteServlet", urlPatterns = "/reportes")
public class ReporteServlet extends HttpServlet {

    private final ReporteService reporteService = new ReporteService();
    private final VentaService ventaService = new VentaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tipo = WebHelper.param(req, "tipo", "");
        String accion = WebHelper.param(req, "accion", "");

        if ("exportar".equals(accion)) {
            exportar(req, resp, tipo);
            return;
        }

        if ("ventas".equals(tipo) || "compras".equals(tipo) || "ganancias".equals(tipo) || "inventario".equals(tipo)) {
            mostrarReporte(req, resp, tipo);
            return;
        }

        req.getRequestDispatcher("/WEB-INF/views/reporte/index.jsp").forward(req, resp);
    }

    private void mostrarReporte(HttpServletRequest req, HttpServletResponse resp, String tipo) throws ServletException, IOException {
        LocalDateTime desde = parseFecha(req.getParameter("fecha_inicio"), true);
        LocalDateTime hasta = parseFecha(req.getParameter("fecha_fin"), false);
        String periodo = WebHelper.param(req, "periodo", "diario");

        Map<String, Object> data;
        switch (tipo) {
            case "ventas" -> data = reporteService.reporteVentas(desde, hasta, periodo);
            case "compras" -> data = reporteService.reporteCompras(desde, hasta, periodo);
            case "ganancias" -> data = reporteService.reporteGanancias(desde, hasta, periodo);
            case "inventario" -> {
                data = reporteService.reporteInventario();
                req.setAttribute("data", data);
                req.getRequestDispatcher("/WEB-INF/views/reporte/inventario.jsp").forward(req, resp);
                return;
            }
            default -> { resp.sendError(400); return; }
        }
        req.setAttribute("data", data);
        req.getRequestDispatcher("/WEB-INF/views/reporte/" + tipo + ".jsp").forward(req, resp);
    }

    private void exportar(HttpServletRequest req, HttpServletResponse resp, String tipo) throws IOException {
        LocalDateTime desde = parseFecha(req.getParameter("fecha_inicio"), true);
        LocalDateTime hasta = parseFecha(req.getParameter("fecha_fin"), false);

        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition", "attachment; filename=reporte-" + tipo + "-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf");

        try {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, resp.getOutputStream());
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.BLACK);
            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);

            Paragraph titulo = new Paragraph("Reporte de " + tipo.toUpperCase(), titleFont);
            titulo.setAlignment(Element.ALIGN_CENTER);
            doc.add(titulo);
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Período: " + desde.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) +
                    " - " + hasta.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
            doc.add(new Paragraph(" "));

            switch (tipo) {
                case "ventas" -> exportarVentas(doc, headFont, bodyFont);
                case "compras" -> exportarCompras(doc, headFont, bodyFont);
                case "ganancias" -> exportarGanancias(doc, headFont, bodyFont);
                default -> doc.add(new Paragraph("Tipo de reporte no soportado para exportacion"));
            }

            doc.close();
        } catch (Exception e) {
            throw new IOException("Error al generar PDF: " + e.getMessage(), e);
        }
    }

    private void exportarVentas(Document doc, Font headFont, Font bodyFont) throws DocumentException {
        Map<String, Object> data = reporteService.reporteVentas(parseFecha(null, true), parseFecha(null, false), "diario");
        @SuppressWarnings("unchecked")
        List<VentaDTO> ventas = (List<VentaDTO>) data.get("ventas");
        BigDecimal total = (BigDecimal) data.get("totalVentas");

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        String[] headers = {"ID", "Fecha", "Cliente", "Vendedor", "Total"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headFont));
            cell.setBackgroundColor(new Color(52, 73, 94));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }
        for (VentaDTO v : ventas) {
            table.addCell(new Phrase(String.valueOf(v.getId()), bodyFont));
            table.addCell(new Phrase(v.getFecha() == null ? "" : v.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), bodyFont));
            table.addCell(new Phrase(v.getCliente() == null ? "—" : v.getCliente().getNombre(), bodyFont));
            table.addCell(new Phrase(v.getVendedor() == null ? "—" : v.getVendedor().getName(), bodyFont));
            table.addCell(new Phrase("S/ " + (v.getTotal() == null ? "0.00" : v.getTotal().toPlainString()), bodyFont));
        }
        doc.add(table);
        doc.add(new Paragraph(" "));
        doc.add(new Paragraph("TOTAL: S/ " + (total == null ? "0.00" : total.toPlainString()), headFont));
    }

    private void exportarCompras(Document doc, Font headFont, Font bodyFont) throws DocumentException {
        Map<String, Object> data = reporteService.reporteCompras(parseFecha(null, true), parseFecha(null, false), "diario");
        @SuppressWarnings("unchecked")
        List<com.pos.dto.CompraDTO> compras = (List<com.pos.dto.CompraDTO>) data.get("compras");
        BigDecimal total = (BigDecimal) data.get("totalCompras");

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        String[] headers = {"ID", "Fecha", "Proveedor", "Usuario", "Total"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headFont));
            cell.setBackgroundColor(new Color(52, 73, 94));
            table.addCell(cell);
        }
        for (com.pos.dto.CompraDTO c : compras) {
            table.addCell(new Phrase(String.valueOf(c.getId()), bodyFont));
            table.addCell(new Phrase(c.getFecha() == null ? "" : c.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), bodyFont));
            table.addCell(new Phrase(c.getProveedor() == null ? "—" : c.getProveedor().getNombre(), bodyFont));
            table.addCell(new Phrase(c.getUsuario() == null ? "—" : c.getUsuario().getName(), bodyFont));
            table.addCell(new Phrase("S/ " + (c.getTotal() == null ? "0.00" : c.getTotal().toPlainString()), bodyFont));
        }
        doc.add(table);
        doc.add(new Paragraph(" "));
        doc.add(new Paragraph("TOTAL: S/ " + (total == null ? "0.00" : total.toPlainString()), headFont));
    }

    private void exportarGanancias(Document doc, Font headFont, Font bodyFont) throws DocumentException {
        Map<String, Object> data = reporteService.reporteGanancias(parseFecha(null, true), parseFecha(null, false), "diario");
        BigDecimal ingresos = (BigDecimal) data.get("ingresos");
        BigDecimal costos = (BigDecimal) data.get("costos");
        BigDecimal ganancia = (BigDecimal) data.get("gananciaBruta");
        BigDecimal margen = (BigDecimal) data.get("margenGanancia");

        Font label = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
        Font value = FontFactory.getFont(FontFactory.HELVETICA, 11);

        doc.add(new Paragraph("Ingresos (Ventas):  S/ " + ingresos.toPlainString(), label));
        doc.add(new Paragraph("Costos (Compras):    S/ " + costos.toPlainString(), label));
        doc.add(new Paragraph("Ganancia Bruta:      S/ " + ganancia.toPlainString(), label));
        doc.add(new Paragraph("Margen:              " + margen.toPlainString() + "%", label));
    }

    private LocalDateTime parseFecha(String s, boolean inicio) {
        if (s == null || s.isBlank()) {
            return inicio ? LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0)
                          : LocalDateTime.now();
        }
        try {
            return LocalDateTime.parse(s.replace("T", " ") + (s.contains("T") ? "" : (inicio ? " 00:00:00" : " 23:59:59")),
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception e) {
            return inicio ? LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0)
                          : LocalDateTime.now();
        }
    }
}