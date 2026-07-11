package com.pos.web.servlet;

import com.pos.dto.*;
import com.pos.exception.ServiceException;
import com.pos.service.AuthService;
import com.pos.web.helper.JsonHelper;
import com.pos.web.helper.WebHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.*;

/**
 * Servlet de Configuracion: gestion de usuarios y roles.
 */
@WebServlet(name = "ConfiguracionServlet", urlPatterns = "/configuracion")
public class ConfiguracionServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = WebHelper.param(req, "accion", "listar");
        try {
            switch (accion) {
                case "listar" -> listar(req, resp);
                case "crear" -> mostrarFormulario(req, resp, false);
                case "editar" -> mostrarFormulario(req, resp, true);
                case "eliminar" -> eliminar(req, resp);
                case "api_editar" -> apiEditar(req, resp);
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
        String texto = WebHelper.param(req, "texto");
        List<UsuarioDTO> usuarios = authService.listar(texto, pagina, porPagina);
        req.setAttribute("usuarios", usuarios);
        req.setAttribute("total", authService.contar(texto));
        req.setAttribute("texto", texto);
        req.getRequestDispatcher("/WEB-INF/views/configure/index.jsp").forward(req, resp);
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, boolean editar) throws ServletException, IOException {
        if (editar) {
            Integer id = WebHelper.paramInt(req, "id");
            if (id != null) {
                UsuarioDTO u = authService.findById(id).orElse(null);
                req.setAttribute("usuarioEditar", u);
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/configure/index.jsp").forward(req, resp);
    }

    private void apiEditar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer id = WebHelper.paramInt(req, "id");
        if (id == null) { JsonHelper.enviarError(resp, 400, "ID requerido"); return; }
        UsuarioDTO u = authService.findById(id).orElse(null);
        if (u == null) { JsonHelper.enviarError(resp, 404, "No encontrado"); return; }
        JsonHelper.enviarOk(resp, u);
    }

    private void eliminar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer id = WebHelper.paramInt(req, "id");
        Integer actual = WebHelper.getUsuarioId(req);
        if (id == null) { resp.sendError(400); return; }
        try {
            authService.eliminar(id, actual);
            resp.sendRedirect(req.getContextPath() + "/configuracion?accion=listar&ok=Usuario eliminado");
        } catch (ServiceException e) {
            resp.sendRedirect(req.getContextPath() + "/configuracion?accion=listar&error=" + e.getMessage());
        }
    }

    private void guardar(HttpServletRequest req, HttpServletResponse resp, boolean ajax) throws IOException {
        UsuarioDTO u = new UsuarioDTO();
        u.setName(WebHelper.param(req, "name"));
        u.setEmail(WebHelper.param(req, "email"));
        u.setPassword(WebHelper.param(req, "password"));
        u.setDocumento(WebHelper.param(req, "documento"));
        u.setDireccion(WebHelper.param(req, "direccion"));
        u.setTelefono(WebHelper.param(req, "telefono"));

        List<Integer> rolesIds = new ArrayList<>();
        for (String rolId : req.getParameterValues("roles")) {
            try { rolesIds.add(Integer.parseInt(rolId)); } catch (Exception ignore) {}
        }

        Integer id = authService.crear(u, rolesIds);
        if (ajax) JsonHelper.enviarOk(resp, Map.of("id", id));
        else resp.sendRedirect(req.getContextPath() + "/configuracion?accion=listar&ok=Usuario creado");
    }

    private void actualizar(HttpServletRequest req, HttpServletResponse resp, boolean ajax) throws IOException {
        Integer id = WebHelper.paramInt(req, "id");
        if (id == null) { if (ajax) JsonHelper.enviarError(resp, 400, "ID requerido"); else resp.sendError(400); return; }

        UsuarioDTO u = new UsuarioDTO();
        u.setId(id);
        u.setName(WebHelper.param(req, "name"));
        u.setEmail(WebHelper.param(req, "email"));
        u.setDocumento(WebHelper.param(req, "documento"));
        u.setDireccion(WebHelper.param(req, "direccion"));
        u.setTelefono(WebHelper.param(req, "telefono"));

        String password = WebHelper.param(req, "password");
        List<Integer> rolesIds = new ArrayList<>();
        for (String rolId : req.getParameterValues("roles")) {
            try { rolesIds.add(Integer.parseInt(rolId)); } catch (Exception ignore) {}
        }

        authService.actualizar(u, password, rolesIds);
        if (ajax) JsonHelper.enviarOk(resp, Map.of("updated", true));
        else resp.sendRedirect(req.getContextPath() + "/configuracion?accion=listar&ok=Usuario actualizado");
    }
}