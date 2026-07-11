<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // Redirigir según autenticación
    com.pos.dto.UsuarioDTO usuario = (com.pos.dto.UsuarioDTO) session.getAttribute("usuario");
    if (usuario != null) {
        response.sendRedirect(request.getContextPath() + "/dashboard");
    } else {
        response.sendRedirect(request.getContextPath() + "/auth?accion=login");
    }
%>