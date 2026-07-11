package com.pos.web.servlet;

import com.pos.dto.*;
import com.pos.exception.ServiceException;
import com.pos.service.CatalogoService;
import com.pos.service.CompraService;
import com.pos.service.ProductoService;
import com.pos.web.helper.JsonHelper;
import com.pos.web.helper.WebHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

/**
 * Servlet de Compras.
 */
@WebServlet(name = "CompraServlet", urlPatterns = "/compras")
public class CompraServlet extends HttpServlet {

    private final CompraService compraService = new CompraService();
    private final CatalogoService catalogoService = new CatalogoService();
    private final ProductoService productoService = new ProductoService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = WebHelper.param(req, "accion", "listar");
        try {
            switch (accion) {
                case "listar" -> listar(req, resp);
                case "crear" -> crear(req, resp);
                case "ver" -> ver(req, resp);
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
                case "guardar" -> guardar(req, resp, ajax);
                case "anular" -> anular(req, resp, ajax);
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
        Integer proveedorId = WebHelper.paramInt(req, "proveedor");
        String estado = WebHelper.param(req, "estado");
        LocalDateTime desde = parseFecha(req.getParameter("fecha_desde"));
        LocalDateTime hasta = parseFecha(req.getParameter("fecha_hasta"));

        List<CompraDTO> compras = compraService.listar(proveedorId, estado, desde, hasta, pagina, porPagina);
        int total = compraService.contar(proveedorId, estado, desde, hasta);

        req.setAttribute("compras", compras);
        req.setAttribute("total", total);
        req.setAttribute("proveedores", catalogoService.buscarProveedores(null, 100));
        req.getRequestDispatcher("/WEB-INF/views/compra/index.jsp").forward(req, resp);
    }

    private void crear(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("proveedores", catalogoService.buscarProveedores(null, 100));
        req.setAttribute("productos", productoService.listar(null, null, true, 1, 200));
        req.setAttribute("categorias", catalogoService.categoriasActivas());
        req.setAttribute("unidadesMedida", catalogoService.listarUnidades(null, 1, 100));
        req.getRequestDispatcher("/WEB-INF/views/compra/create.jsp").forward(req, resp);
    }

    private void ver(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = WebHelper.paramInt(req, "id");
        if (id == null) { resp.sendError(400); return; }
        CompraDTO c = compraService.findById(id).orElse(null);
        req.setAttribute("compra", c);
        req.getRequestDispatcher("/WEB-INF/views/compra/show.jsp").forward(req, resp);
    }

    private void guardar(HttpServletRequest req, HttpServletResponse resp, boolean ajax) throws IOException {
        Integer userId = WebHelper.getUsuarioId(req);
        Integer proveedorId = WebHelper.paramInt(req, "proveedor_id");
        String fechaStr = WebHelper.param(req, "fecha");
        LocalDateTime fecha = null;
        if (fechaStr != null && !fechaStr.isBlank()) {
            try {
                LocalDate ld = LocalDate.parse(fechaStr);
                fecha = LocalDateTime.of(ld, LocalTime.now());
            } catch (Exception ignore) {}
        }

        List<Map<String, Object>> productos = parseProductosJson(WebHelper.param(req, "productos_json"));

        Integer id = compraService.registrar(userId, proveedorId, fecha, productos);
        if (ajax) JsonHelper.enviarOk(resp, Map.of("id", id));
        else resp.sendRedirect(req.getContextPath() + "/compras?accion=ver&id=" + id);
    }

    private void anular(HttpServletRequest req, HttpServletResponse resp, boolean ajax) throws IOException {
        Integer id = WebHelper.paramInt(req, "id");
        if (id == null) { if (ajax) JsonHelper.enviarError(resp, 400, "ID requerido"); else resp.sendError(400); return; }
        compraService.anular(id);
        if (ajax) JsonHelper.enviarOk(resp, Map.of("anulada", true));
        else resp.sendRedirect(req.getContextPath() + "/compras?accion=listar&ok=Compra anulada");
    }

    private LocalDateTime parseFecha(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDate.parse(s).atStartOfDay();
        } catch (Exception e) {
            return null;
        }
    }

    private List<Map<String, Object>> parseProductosJson(String json) {
        List<Map<String, Object>> lista = new ArrayList<>();
        if (json == null || json.isBlank()) return lista;
        json = json.trim();
        if (!json.startsWith("[")) return lista;
        json = json.substring(1, json.length() - 1);
        int nivel = 0;
        StringBuilder obj = new StringBuilder();
        for (char c : json.toCharArray()) {
            if (nivel == 0 && c == ',') {
                agregarProducto(lista, obj.toString());
                obj.setLength(0);
                continue;
            }
            if (c == '{') nivel++;
            if (c == '}') nivel--;
            obj.append(c);
        }
        if (obj.length() > 0) agregarProducto(lista, obj.toString());
        return lista;
    }


    private void agregarProducto(List<Map<String, Object>> lista, String obj) {
        Map<String, Object> m = new HashMap<>();
        obj = obj.trim();
        if (obj.startsWith("{")) obj = obj.substring(1);
        if (obj.endsWith("}")) obj = obj.substring(0, obj.length() - 1);
        for (String par : obj.split(",")) {
            int idx = par.indexOf(':');
            if (idx < 0) continue;
            String k = par.substring(0, idx).trim().replaceAll("^\"|\"$", "");
            String v = par.substring(idx + 1).trim().replaceAll("^\"|\"$", "");
            try {
                switch (k) {
                    case "producto_id", "categoria_id", "unidad_medida_id" -> m.put(k, Integer.parseInt(v));
                    case "cantidad", "precio_unitario", "precio" -> m.put(k, new BigDecimal(v));
                    case "es_nuevo" -> m.put(k, Boolean.parseBoolean(v));
                    default -> m.put(k, v);
                }
            } catch (Exception e) { m.put(k, v); }
        }
        if (!m.isEmpty()) lista.add(m);
    }
}