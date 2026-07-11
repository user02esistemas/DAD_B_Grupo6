package com.pos.web.filter;

import com.pos.dto.UsuarioDTO;
import com.pos.web.config.PermisosMap;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Filtro de permisos: valida que el usuario tenga el permiso requerido para la URL.
 */
@WebFilter(filterName = "PermissionFilter", urlPatterns = {"/*"})
public class PermissionFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);

        if (session == null) {
            chain.doFilter(req, res);
            return;
        }

        UsuarioDTO usuario = (UsuarioDTO) session.getAttribute("usuario");
        if (usuario == null) {
            chain.doFilter(req, res);
            return;
        }

        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String relative = uri.substring(contextPath.length());

        String permisoRequerido = PermisosMap.getPermisoRequerido(relative);
        if (permisoRequerido == null || usuario.tienePermiso(permisoRequerido)) {
            chain.doFilter(req, res);
            return;
        }

        // Sin permiso
        if (relative.endsWith(".jsp") || relative.startsWith("/dashboard") || relative.equals("/")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "No tiene permiso para acceder a esta sección");
            return;
        }
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.getWriter().write("{\"success\":false,\"message\":\"No tiene permisos\"}");
    }
}