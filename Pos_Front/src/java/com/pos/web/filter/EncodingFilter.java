package com.pos.web.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Filtro que fuerza UTF-8 en todas las peticiones/respuestas.
 */
@WebFilter(filterName = "EncodingFilter", urlPatterns = {"/*"})
public class EncodingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        if (res instanceof HttpServletResponse hr) {
            hr.setCharacterEncoding("UTF-8");
        }
        chain.doFilter(req, res);
    }
}