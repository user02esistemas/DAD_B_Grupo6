package com.pos.web.servlet;

import com.pos.dto.*;
import com.pos.exception.NotFoundException;
import com.pos.exception.ServiceException;
import com.pos.service.DevolucionService;
import com.pos.service.VentaService;
import com.pos.web.helper.JsonHelper;
import com.pos.web.helper.WebHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Servlet de Devoluciones.
 */
@WebServlet(name = "DevolucionServlet", urlPatterns = "/devoluciones")
public class DevolucionServlet extends HttpServlet {

    private final DevolucionService devolucionService = new DevolucionService();
    private final VentaService ventaService = new VentaService();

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
        req.setAttribute("devoluciones", devolucionService.listar(pagina, porPagina));
        req.getRequestDispatcher("/WEB-INF/views/devolucion/index.jsp").forward(req, resp);
    }

    private void crear(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer ventaId = WebHelper.paramInt(req, "venta_id");
        if (ventaId == null) { resp.sendError(400); return; }
        try {
            Map<String, Object> data = devolucionService.cargarFormularioDevolucion(ventaId);
            req.setAttribute("venta", data.get("venta"));
            req.setAttribute("detalles", data.get("detalles"));
            req.getRequestDispatcher("/WEB-INF/views/devolucion/create.jsp").forward(req, resp);
        } catch (ServiceException | NotFoundException e) {
            resp.sendRedirect(req.getContextPath() + "/ventas?accion=listar&error=" + e.getMessage());
        }
    }

    private void ver(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = WebHelper.paramInt(req, "id");
        if (id == null) { resp.sendError(400); return; }
        DevolucionDTO d = devolucionService.findById(id).orElse(null);
        req.setAttribute("devolucion", d);
        req.getRequestDispatcher("/WEB-INF/views/devolucion/show.jsp").forward(req, resp);
    }

    private void guardar(HttpServletRequest req, HttpServletResponse resp, boolean ajax) throws IOException {
        Integer userId = WebHelper.getUsuarioId(req);
        Integer ventaId = WebHelper.paramInt(req, "venta_id");
        String motivo = WebHelper.param(req, "motivo");

        Map<Integer, Integer> productos = new HashMap<>();
        // productos[i][producto_id] y productos[i][cantidad]
        int i = 0;
        while (true) {
            String pid = req.getParameter("productos[" + i + "][producto_id]");
            if (pid == null) break;
            String cant = req.getParameter("productos[" + i + "][cantidad]");
            try {
                int cantInt = Integer.parseInt(cant);
                if (cantInt > 0) productos.put(Integer.parseInt(pid), cantInt);
            } catch (Exception ignore) {}
            i++;
        }

        Integer id = devolucionService.procesar(userId, ventaId, productos, motivo);
        if (ajax) JsonHelper.enviarOk(resp, Map.of("id", id));
        else resp.sendRedirect(req.getContextPath() + "/ventas?accion=ver&id=" + ventaId + "&ok=Devolución registrada");
    }
}