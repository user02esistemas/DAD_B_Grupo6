package com.pos.web.servlet;

import com.pos.dto.UsuarioDTO;
import com.pos.exception.ServiceException;
import com.pos.service.AuthService;
import com.pos.util.TokenUtil;
import com.pos.web.helper.JsonHelper;
import com.pos.web.helper.WebHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * Servlet para autenticacion: login y logout.
 * Rutas:
 *   GET  /auth?accion=login  → formulario login.jsp
 *   POST /auth?accion=login  → procesar login
 *   GET  /auth?accion=logout → cerrar sesion
 */
@WebServlet(name = "AuthServlet", urlPatterns = "/auth")
public class AuthServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = WebHelper.param(req, "accion", "");
        if ("logout".equals(accion)) {
            logout(req, resp);
            return;
        }
        // Por defecto mostrar login
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = WebHelper.param(req, "accion", "");
        if ("login".equals(accion)) {
            login(req, resp);
            return;
        }
        resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Accion no valida");
    }

    private void login(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = WebHelper.param(req, "email");
        String password = WebHelper.param(req, "password");
        boolean esAjax = "XMLHttpRequest".equals(req.getHeader("X-Requested-With"));

        try {
            UsuarioDTO usuario = authService.login(email, password);
            HttpSession session = req.getSession(true);
            session.setAttribute("usuario", usuario);
            session.setAttribute("csrfToken", TokenUtil.generarToken(32));

            String redirect = "/dashboard";
            if (usuario.tieneRol("Vendedor")) {
                redirect = "/ventas?accion=listar";
            }

            if (esAjax) {
                resp.setContentType("application/json");
                resp.getWriter().write("{\"success\":true,\"redirect\":\"" + req.getContextPath() + redirect + "\"}");
            } else {
                resp.sendRedirect(req.getContextPath() + redirect);
            }
        } catch (ServiceException e) {
            if (esAjax) {
                JsonHelper.enviarError(resp, 422, e.getMessage());
            } else {
                req.setAttribute("error", e.getMessage());
                req.setAttribute("email", email);
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            }
        }
    }

    private void logout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) session.invalidate();
        resp.sendRedirect(req.getContextPath() + "/auth?accion=login");
    }
}