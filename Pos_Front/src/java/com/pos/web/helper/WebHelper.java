package com.pos.web.helper;

import com.pos.dto.UsuarioDTO;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Helpers para obtener informacion comun de request/sesion.
 */
public final class WebHelper {

    private WebHelper() {}

    public static UsuarioDTO getUsuarioActual(HttpServletRequest request) {
        return (UsuarioDTO) request.getSession().getAttribute("usuario");
    }

    public static Integer getUsuarioId(HttpServletRequest request) {
        UsuarioDTO u = getUsuarioActual(request);
        return u == null ? null : u.getId();
    }

    public static String param(HttpServletRequest req, String name) {
        return req.getParameter(name);
    }

    public static String param(HttpServletRequest req, String name, String defaultValue) {
        String v = req.getParameter(name);
        return (v == null || v.isBlank()) ? defaultValue : v;
    }

    public static Integer paramInt(HttpServletRequest req, String name) {
        try {
            String v = req.getParameter(name);
            return v == null || v.isBlank() ? null : Integer.parseInt(v);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer paramInt(HttpServletRequest req, String name, int defaultValue) {
        Integer v = paramInt(req, name);
        return v == null ? defaultValue : v;
    }

    public static int pagina(HttpServletRequest req) {
        return Math.max(1, paramInt(req, "pagina", 1));
    }

    public static int porPagina(HttpServletRequest req) {
        return Math.max(1, Math.min(100, paramInt(req, "por_pagina", 10)));
    }

    public static String getCsrfToken(HttpServletRequest req) {
        Object t = req.getSession().getAttribute("csrfToken");
        return t == null ? "" : t.toString();
    }

    public static String redirectUrl(HttpServletRequest req, String path) {
        return req.getContextPath() + path;
    }
}