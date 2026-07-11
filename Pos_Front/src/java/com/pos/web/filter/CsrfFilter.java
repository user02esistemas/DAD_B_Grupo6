package com.pos.web.filter;

import com.pos.util.TokenUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Filtro CSRF: valida el token CSRF en peticiones POST/PUT/DELETE.
 */
@WebFilter(filterName = "CsrfFilter", urlPatterns = {"/*"})
public class CsrfFilter implements Filter {

    private static final String ATTR_CSRF = "csrfToken";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);

        // Asegurar token CSRF en sesion
        if (session != null) {
            synchronized (session) {
                if (session.getAttribute(ATTR_CSRF) == null) {
                    session.setAttribute(ATTR_CSRF, TokenUtil.generarToken(32));
                }
            }
        }

        String method = request.getMethod();
        if (!("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method))) {
            chain.doFilter(req, res);
            return;
        }

        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String relative = uri.substring(contextPath.length());

        // Excluir login y endpoints publicos
        if (relative.startsWith("/auth") || relative.equals("/logout")) {
            chain.doFilter(req, res);
            return;
        }

        if (session == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Sesion requerida");
            return;
        }

        String tokenSesion = (String) session.getAttribute(ATTR_CSRF);
        String tokenRequest = request.getParameter("csrfToken");

        if (tokenSesion == null || !tokenSesion.equals(tokenRequest)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Token CSRF invalido");
            return;
        }
        chain.doFilter(req, res);
    }
}