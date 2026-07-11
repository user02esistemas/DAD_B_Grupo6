package com.pos.web.servlet;

import com.pos.dto.*;
import com.pos.enums.MetodoPago;
import com.pos.exception.ServiceException;
import com.pos.service.CatalogoService;
import com.pos.service.VentaService;
import com.pos.web.helper.JsonHelper;
import com.pos.web.helper.WebHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Servlet de Ventas.
 * Rutas:
 *   GET  /ventas?accion=listar  → listado
 *   GET  /ventas?accion=crear   → POS
 *   GET  /ventas?accion=ver&id= → ver detalle
 *   POST /ventas?accion=registrar
 *   POST /ventas?accion=anular
 *   POST /ventas?accion=eliminar
 */
@WebServlet(name = "VentaServlet", urlPatterns = "/ventas")
public class VentaServlet extends HttpServlet {

    private final VentaService ventaService = new VentaService();
    private final CatalogoService catalogoService = new CatalogoService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = WebHelper.param(req, "accion", "listar");
        try {
            switch (accion) {
                case "listar" -> listar(req, resp);
                case "crear" -> crear(req, resp);
                case "ver" -> ver(req, resp);
                case "resumen" -> resumen(resp);
                default -> listar(req, resp);
            }
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            listar(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = WebHelper.param(req, "accion", "");
        boolean ajax = "XMLHttpRequest".equals(req.getHeader("X-Requested-With"));
        try {
            switch (accion) {
                case "registrar" -> registrar(req, resp, ajax);
                case "anular" -> anular(req, resp, ajax);
                case "eliminar" -> eliminar(req, resp, ajax);
                case "actualizar" -> actualizar(req, resp, ajax);
                default -> resp.sendError(400);
            }
        } catch (ServiceException e) {
            if (ajax) JsonHelper.enviarError(resp, 400, e.getMessage());
            else { req.setAttribute("error", e.getMessage()); listar(req, resp); }
        }
    }

    private void listar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int pagina = WebHelper.pagina(req);
        int porPagina = WebHelper.porPagina(req);
        String search = WebHelper.param(req, "search");
        String estado = WebHelper.param(req, "status");
        LocalDateTime desde = parseFecha(req.getParameter("date_from"));
        LocalDateTime hasta = parseFecha(req.getParameter("date_to"));

        List<VentaDTO> ventas = ventaService.listar(search, estado, desde, hasta, pagina, porPagina);
        int total = ventaService.contar(search, estado, desde, hasta);

        req.setAttribute("ventas", ventas);
        req.setAttribute("total", total);
        req.setAttribute("metodosPago", MetodoPago.getTodos());
        req.getRequestDispatcher("/WEB-INF/views/venta/index.jsp").forward(req, resp);
    }

    private void crear(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("clientes", catalogoService.listarClientes(null, 1, 100));
        req.setAttribute("metodosPago", MetodoPago.getTodos());
        req.getRequestDispatcher("/WEB-INF/views/venta/create.jsp").forward(req, resp);
    }

    private void ver(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = WebHelper.paramInt(req, "id");
        if (id == null) { resp.sendError(400); return; }
        VentaDTO v = ventaService.findById(id).orElse(null);
        req.setAttribute("venta", v);
        req.getRequestDispatcher("/WEB-INF/views/venta/show.jsp").forward(req, resp);
    }

    private void resumen(HttpServletResponse resp) throws IOException {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("ventas_hoy", 0); // simplificado
        r.put("total_hoy", "0.00");
        r.put("ventas_pendientes", 0);
        r.put("productos_bajo_stock", 0);
        JsonHelper.enviarOk(resp, r);
    }

    private void registrar(HttpServletRequest req, HttpServletResponse resp, boolean ajax) throws IOException {
        Integer userId = WebHelper.getUsuarioId(req);
        Integer clienteId = WebHelper.paramInt(req, "cliente_id");
        String metodoPago = WebHelper.param(req, "metodo_pago");
        String totalStr = WebHelper.param(req, "total", "0");
        BigDecimal total = new BigDecimal(totalStr);

        // Productos vienen como productos[0][producto_id], productos[0][cantidad], productos[0][precio_unitario]
        List<Map<String, Object>> productos = new ArrayList<>();
        Map<String, String[]> params = req.getParameterMap();
        // El cliente envia como JSON o como inputs multiples; simplificamos parseando parametros planos
        // Si viene productos_json (string JSON), parseamos
        String productosJson = WebHelper.param(req, "productos_json");
        if (productosJson != null && !productosJson.isBlank()) {
            productos = parseProductosJson(productosJson);
        } else {
            // Parsear productos[i][...]
            int i = 0;
            while (true) {
                String id = req.getParameter("productos[" + i + "][producto_id]");
                if (id == null) break;
                Map<String, Object> p = new HashMap<>();
                p.put("producto_id", Integer.parseInt(id));
                p.put("cantidad", req.getParameter("productos[" + i + "][cantidad]"));
                p.put("precio_unitario", req.getParameter("productos[" + i + "][precio_unitario]"));
                productos.add(p);
                i++;
            }
        }

        Integer id = ventaService.registrar(userId, clienteId, metodoPago, total, productos);
        if (ajax) {
            JsonHelper.enviarJson(resp, Map.of(
                "success", true,
                "message", "Venta registrada correctamente",
                "venta_id", id,
                "redirect_url", req.getContextPath() + "/ventas?accion=ver&id=" + id
            ));
        } else {
            resp.sendRedirect(req.getContextPath() + "/ventas?accion=ver&id=" + id);
        }
    }

    private void anular(HttpServletRequest req, HttpServletResponse resp, boolean ajax) throws IOException {
        Integer id = WebHelper.paramInt(req, "id");
        if (id == null) { if (ajax) JsonHelper.enviarError(resp, 400, "ID requerido"); else resp.sendError(400); return; }
        ventaService.anular(id);
        if (ajax) JsonHelper.enviarOk(resp, Map.of("anulada", true));
        else resp.sendRedirect(req.getContextPath() + "/ventas?accion=listar&ok=Venta anulada correctamente");
    }

    private void eliminar(HttpServletRequest req, HttpServletResponse resp, boolean ajax) throws IOException {
        Integer id = WebHelper.paramInt(req, "id");
        if (id == null) { if (ajax) JsonHelper.enviarError(resp, 400, "ID requerido"); else resp.sendError(400); return; }
        ventaService.eliminarPendiente(id);
        if (ajax) JsonHelper.enviarOk(resp, Map.of("deleted", true));
        else resp.sendRedirect(req.getContextPath() + "/ventas?accion=listar&ok=Venta eliminada");
    }

    private void actualizar(HttpServletRequest req, HttpServletResponse resp, boolean ajax) throws IOException {
        // Simplificado: ventas editables no son parte del MVP
        if (ajax) JsonHelper.enviarError(resp, 501, "No implementado");
        else resp.sendError(501);
    }

    private LocalDateTime parseFecha(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDateTime.parse(s, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception e) {
            try {
                return LocalDateTime.parse(s + " 00:00:00", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            } catch (Exception ex) {
                return null;
            }
        }
    }

    private List<Map<String, Object>> parseProductosJson(String json) {
        // Minimal JSON parser para array de objetos con campos producto_id, cantidad, precio_unitario
        List<Map<String, Object>> lista = new ArrayList<>();
        if (json == null || json.isBlank()) return lista;
        json = json.trim();
        if (!json.startsWith("[")) return lista;
        json = json.substring(1, json.length() - 1);
        int nivel = 0;
        StringBuilder obj = new StringBuilder();
        for (char c : json.toCharArray()) {
            if (nivel == 0 && c == ',') {
                agregarObjeto(lista, obj.toString());
                obj.setLength(0);
                continue;
            }
            if (c == '{') nivel++;
            if (c == '}') nivel--;
            obj.append(c);
        }
        if (obj.length() > 0) agregarObjeto(lista, obj.toString());
        return lista;
    }


    private void agregarObjeto(List<Map<String, Object>> lista, String obj) {
        Map<String, Object> m = new HashMap<>();
        obj = obj.trim();
        if (obj.startsWith("{")) obj = obj.substring(1);
        if (obj.endsWith("}")) obj = obj.substring(0, obj.length() - 1);
        // Split por ","
        for (String par : obj.split(",")) {
            int idx = par.indexOf(':');
            if (idx < 0) continue;
            String k = par.substring(0, idx).trim().replaceAll("^\"|\"$", "");
            String v = par.substring(idx + 1).trim().replaceAll("^\"|\"$", "");
            try {
                if ("producto_id".equals(k)) m.put(k, Integer.parseInt(v));
                else if ("cantidad".equals(k) || "precio_unitario".equals(k)) m.put(k, new BigDecimal(v));
                else m.put(k, v);
            } catch (Exception e) {
                m.put(k, v);
            }
        }
        if (!m.isEmpty()) lista.add(m);
    }
}