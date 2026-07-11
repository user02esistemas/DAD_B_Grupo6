package com.pos.web.filter;

import com.pos.web.config.PermisosMap;
import com.pos.dto.UsuarioDTO;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Filtro de autenticacion: verifica que el usuario tenga sesion activa.
 * Redirige a /auth?accion=login si no esta autenticado.
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = {"/*"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);

        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String relative = uri.substring(contextPath.length());

        // Rutas publicas que no requieren sesion
        boolean esPublica = relative.startsWith("/auth")
                || relative.equals("/")
                || relative.equals("/index.jsp")
                || relative.startsWith("/assets/")
                || relative.startsWith("/api/login")
                || relative.equals("/logout");

        if (esPublica) {
            chain.doFilter(req, res);
            return;
        }

        UsuarioDTO usuario = (session != null) ? (UsuarioDTO) session.getAttribute("usuario") : null;
        if (usuario == null) {
            if (!relative.startsWith("/api/")) {
                response.sendRedirect(contextPath + "/auth?accion=login");
                return;
            }
            // Para endpoints de la API (AJAX/Fetch)
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"success\":false,\"message\":\"No autenticado\"}");
            return;
        }

        chain.doFilter(req, res);
    }
}