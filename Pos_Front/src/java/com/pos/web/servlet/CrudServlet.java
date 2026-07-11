package com.pos.web.servlet;

import com.pos.dto.*;
import com.pos.exception.ServiceException;
import com.pos.exception.ValidationException;
import com.pos.service.CatalogoService;
import com.pos.web.helper.JsonHelper;
import com.pos.web.helper.WebHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servlet CRUD generico para catalogos simples: categoria, cliente, proveedor, unidad_medida.
 *
 * Parametros:
 *   accion=listar|crear|editar|eliminar|api_buscar|api_categorias|api_unidades
 *   tipo=categoria|cliente|proveedor|unidad   (define que catalogo)
 */
@WebServlet(name = "CrudServlet", urlPatterns = "/crud")
public class CrudServlet extends HttpServlet {

    private final CatalogoService service = new CatalogoService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = WebHelper.param(req, "accion", "listar");
        String tipo = WebHelper.param(req, "tipo", "");

        try {
            switch (accion) {
                case "listar" -> listar(req, resp, tipo);
                case "crear" -> mostrarFormulario(req, resp, tipo, null);
                case "editar" -> mostrarFormulario(req, resp, tipo, WebHelper.paramInt(req, "id"));
                case "eliminar" -> eliminar(req, resp, tipo);
                case "api_buscar" -> apiBuscar(req, resp, tipo);
                case "api_categorias" -> apiCategorias(resp);
                case "api_unidades" -> apiUnidades(resp);
                case "api_proveedores_select" -> apiProveedoresSelect(req, resp);
                default -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Accion no valida");
            }
        } catch (ServiceException | ValidationException e) {
            req.setAttribute("error", e.getMessage());
            listar(req, resp, tipo);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = WebHelper.param(req, "accion", "");
        String tipo = WebHelper.param(req, "tipo", "");
        boolean ajax = "XMLHttpRequest".equals(req.getHeader("X-Requested-With"));

        try {
            switch (accion) {
                case "guardar" -> guardar(req, resp, tipo, ajax);
                case "actualizar" -> actualizar(req, resp, tipo, ajax);
                case "eliminar" -> eliminarPost(req, resp, tipo, ajax);
                case "api_registrar_cliente" -> apiRegistrarCliente(req, resp, ajax);
                default -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Accion no valida");
            }
        } catch (ValidationException e) {
            if (ajax) {
                JsonHelper.enviarError(resp, 422, e.getMessage());
            } else {
                req.setAttribute("error", e.getMessage());
                req.getRequestDispatcher(obtenerVistaFormulario(tipo)).forward(req, resp);
            }
        } catch (ServiceException e) {
            if (ajax) {
                JsonHelper.enviarError(resp, 500, e.getMessage());
            } else {
                req.setAttribute("error", e.getMessage());
                req.getRequestDispatcher(obtenerVistaFormulario(tipo)).forward(req, resp);
            }
        }
    }

    // =========== LISTAR ===========
    private void listar(HttpServletRequest req, HttpServletResponse resp, String tipo) throws ServletException, IOException {
        int pagina = WebHelper.pagina(req);
        int porPagina = WebHelper.porPagina(req);
        String texto = WebHelper.param(req, "texto");
        Boolean estado = req.getParameter("estado") == null || req.getParameter("estado").isBlank()
                ? null : "1".equals(req.getParameter("estado"));

        String vista;
        switch (tipo) {
            case "categoria" -> {
                List<CategoriaDTO> lista = service.listarCategorias(texto, estado, pagina, porPagina);
                int total = service.contarCategorias(texto, estado);
                req.setAttribute("registros", lista);
                req.setAttribute("total", total);
                vista = "/WEB-INF/views/categoria/index.jsp";
            }
            case "cliente" -> {
                List<ClienteDTO> lista = service.listarClientes(texto, pagina, porPagina);
                int total = service.contarClientes(texto);
                req.setAttribute("registros", lista);
                req.setAttribute("total", total);
                vista = "/WEB-INF/views/cliente/index.jsp";
            }
            case "proveedor" -> {
                Integer tipoId = WebHelper.paramInt(req, "TipoProveedor_id");
                List<ProveedorDTO> lista = service.listarProveedores(texto, tipoId, pagina, porPagina);
                int total = service.contarProveedores(texto, tipoId);
                req.setAttribute("registros", lista);
                req.setAttribute("tipos_proveedor", service.tiposProveedor());
                req.setAttribute("total", total);
                vista = "/WEB-INF/views/proveedor/index.jsp";
            }
            case "unidad" -> {
                List<UnidadMedidaDTO> lista = service.listarUnidades(texto, pagina, porPagina);
                int total = service.contarUnidades(texto);
                req.setAttribute("unidades", lista);
                req.setAttribute("total", total);
                vista = "/WEB-INF/views/unidad_medida/index.jsp";
            }
            default -> {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Tipo no valido");
                return;
            }
        }
        req.getRequestDispatcher(vista).forward(req, resp);
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, String tipo, Integer id) throws ServletException, IOException {
        String vista = obtenerVistaFormulario(tipo);
        req.getRequestDispatcher(vista).forward(req, resp);
    }

    private String obtenerVistaFormulario(String tipo) {
        return switch (tipo) {
            case "categoria" -> "/WEB-INF/views/categoria/index.jsp";
            case "cliente" -> "/WEB-INF/views/cliente/index.jsp";
            case "proveedor" -> "/WEB-INF/views/proveedor/index.jsp";
            case "unidad" -> "/WEB-INF/views/unidad_medida/index.jsp";
            default -> "/WEB-INF/views/errors/404.jsp";
        };
    }

    // =========== GUARDAR / ACTUALIZAR ===========
    private void guardar(HttpServletRequest req, HttpServletResponse resp, String tipo, boolean ajax) throws IOException {
        Integer id = null;
        String msg = "";
        switch (tipo) {
            case "categoria" -> {
                CategoriaDTO c = new CategoriaDTO();
                c.setNombre(WebHelper.param(req, "nombre"));
                c.setDescripcion(WebHelper.param(req, "descripcion"));
                c.setEstado("1".equals(WebHelper.param(req, "estado", "1")));
                id = service.crearCategoria(c);
                msg = "Categoría agregada con éxito";
            }
            case "cliente" -> {
                ClienteDTO c = new ClienteDTO();
                c.setNombre(WebHelper.param(req, "nombre"));
                c.setEmail(WebHelper.param(req, "email"));
                c.setDocumento(WebHelper.param(req, "documento"));
                c.setTelefono(WebHelper.param(req, "telefono"));
                c.setDireccion(WebHelper.param(req, "direccion"));
                id = service.crearCliente(c);
                msg = "Cliente creado correctamente";
            }
            case "proveedor" -> {
                ProveedorDTO p = new ProveedorDTO();
                p.setNombre(WebHelper.param(req, "nombre"));
                p.setRucDni(WebHelper.param(req, "ruc_dni"));
                p.setTelefono(WebHelper.param(req, "telefono"));
                p.setDireccion(WebHelper.param(req, "direccion"));
                p.setCorreo(WebHelper.param(req, "correo"));
                p.setObservaciones(WebHelper.param(req, "observaciones"));
                p.setTipoProveedorId(WebHelper.paramInt(req, "TipoProveedor_id"));
                id = service.crearProveedor(p);
                msg = "Proveedor creado exitosamente";
            }
            case "unidad" -> {
                UnidadMedidaDTO u = new UnidadMedidaDTO();
                u.setNombre(WebHelper.param(req, "nombre"));
                u.setAbreviatura(WebHelper.param(req, "abreviatura"));
                u.setPermiteDecimales("1".equals(WebHelper.param(req, "permite_decimales", "0")));
                id = service.crearUnidad(u);
                msg = "Unidad creada correctamente";
            }
            default -> {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
        }
        if (ajax) {
            JsonHelper.enviarOk(resp, Map.of("id", id));
        } else {
            resp.sendRedirect(req.getContextPath() + "/crud?tipo=" + tipo + "&accion=listar&ok=" + msg);
        }
    }

    private void actualizar(HttpServletRequest req, HttpServletResponse resp, String tipo, boolean ajax) throws IOException {
        Integer id = WebHelper.paramInt(req, "id");
        if (id == null) { resp.sendError(400); return; }
        String msg = "";
        boolean ok = false;
        switch (tipo) {
            case "categoria" -> {
                CategoriaDTO c = new CategoriaDTO();
                c.setId(id);
                c.setNombre(WebHelper.param(req, "nombre"));
                c.setDescripcion(WebHelper.param(req, "descripcion"));
                c.setEstado("1".equals(WebHelper.param(req, "estado", "1")));
                ok = service.actualizarCategoria(c);
                msg = "Categoría actualizada con éxito";
            }
            case "cliente" -> {
                ClienteDTO c = new ClienteDTO();
                c.setId(id);
                c.setNombre(WebHelper.param(req, "nombre"));
                c.setEmail(WebHelper.param(req, "email"));
                c.setDocumento(WebHelper.param(req, "documento"));
                c.setTelefono(WebHelper.param(req, "telefono"));
                c.setDireccion(WebHelper.param(req, "direccion"));
                ok = service.actualizarCliente(c);
                msg = "Cliente actualizado correctamente";
            }
            case "proveedor" -> {
                ProveedorDTO p = new ProveedorDTO();
                p.setId(id);
                p.setNombre(WebHelper.param(req, "nombre"));
                p.setRucDni(WebHelper.param(req, "ruc_dni"));
                p.setTelefono(WebHelper.param(req, "telefono"));
                p.setDireccion(WebHelper.param(req, "direccion"));
                p.setCorreo(WebHelper.param(req, "correo"));
                p.setObservaciones(WebHelper.param(req, "observaciones"));
                p.setTipoProveedorId(WebHelper.paramInt(req, "TipoProveedor_id"));
                ok = service.actualizarProveedor(p);
                msg = "Proveedor actualizado exitosamente";
            }
            case "unidad" -> {
                UnidadMedidaDTO u = new UnidadMedidaDTO();
                u.setId(id);
                u.setNombre(WebHelper.param(req, "nombre"));
                u.setAbreviatura(WebHelper.param(req, "abreviatura"));
                u.setPermiteDecimales("1".equals(WebHelper.param(req, "permite_decimales", "0")));
                ok = service.actualizarUnidad(u);
                msg = "Unidad actualizada correctamente";
            }
            default -> { resp.sendError(400); return; }
        }
        if (ajax) {
            JsonHelper.enviarOk(resp, Map.of("ok", ok));
        } else {
            resp.sendRedirect(req.getContextPath() + "/crud?tipo=" + tipo + "&accion=listar&ok=" + msg);
        }
    }

    private void eliminar(HttpServletRequest req, HttpServletResponse resp, String tipo) throws IOException, ServletException {
        Integer id = WebHelper.paramInt(req, "id");
        if (id == null) { resp.sendError(400); return; }
        try {
            String msg = "";
            switch (tipo) {
                case "categoria" -> { service.eliminarCategoria(id); msg = "Categoría eliminada"; }
                case "cliente" -> { service.eliminarCliente(id); msg = "Cliente eliminado"; }
                case "proveedor" -> { service.eliminarProveedor(id); msg = "Proveedor eliminado"; }
                case "unidad" -> { service.eliminarUnidad(id); msg = "Unidad eliminada"; }
                default -> { resp.sendError(400); return; }
            }
            resp.sendRedirect(req.getContextPath() + "/crud?tipo=" + tipo + "&accion=listar&ok=" + msg);
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            listar(req, resp, tipo);
        }
    }

    private void eliminarPost(HttpServletRequest req, HttpServletResponse resp, String tipo, boolean ajax) throws IOException {
        Integer id = WebHelper.paramInt(req, "id");
        if (id == null) { if (ajax) JsonHelper.enviarError(resp, 400, "ID requerido"); else resp.sendError(400); return; }
        try {
            switch (tipo) {
                case "categoria" -> service.eliminarCategoria(id);
                case "cliente" -> service.eliminarCliente(id);
                case "proveedor" -> service.eliminarProveedor(id);
                case "unidad" -> service.eliminarUnidad(id);
                default -> { resp.sendError(400); return; }
            }
            if (ajax) JsonHelper.enviarOk(resp, Map.of("deleted", true));
            else resp.sendRedirect(req.getContextPath() + "/crud?tipo=" + tipo + "&accion=listar");
        } catch (ServiceException e) {
            if (ajax) JsonHelper.enviarError(resp, 400, e.getMessage());
            else resp.sendRedirect(req.getContextPath() + "/crud?tipo=" + tipo + "&accion=listar&error=" + e.getMessage());
        }
    }

    // =========== APIs JSON ===========
    private void apiBuscar(HttpServletRequest req, HttpServletResponse resp, String tipo) throws IOException {
        String termino = WebHelper.param(req, "q");
        if ("cliente".equals(tipo)) {
            JsonHelper.enviarJson(resp, service.buscarClientes(termino, 10));
        } else if ("proveedor".equals(tipo)) {
            JsonHelper.enviarJson(resp, service.buscarProveedores(termino, 10));
        } else {
            JsonHelper.enviarError(resp, 400, "Tipo no soportado");
        }
    }

    private void apiCategorias(HttpServletResponse resp) throws IOException {
        List<CategoriaDTO> cats = service.categoriasActivas();
        JsonHelper.enviarJson(resp, cats.stream().map(c -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", c.getId());
            m.put("nombre", c.getNombre());
            return m;
        }).toList());
    }

    private void apiUnidades(HttpServletResponse resp) throws IOException {
        JsonHelper.enviarJson(resp, service.listarUnidades(null, 1, 100).stream().map(u -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", u.getId());
            m.put("nombre", u.getNombre());
            m.put("abreviatura", u.getAbreviatura());
            m.put("permite_decimales", u.getPermiteDecimales());
            return m;
        }).toList());
    }

    private void apiProveedoresSelect(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String termino = WebHelper.param(req, "q");
        List<ProveedorDTO> lista = service.buscarProveedores(termino, 10);
        JsonHelper.enviarJson(resp, lista.stream().map(p -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", p.getId());
            m.put("nombre", p.getNombre());
            m.put("ruc", p.getRucDni());
            m.put("telefono", p.getTelefono());
            return m;
        }).toList());
    }

    private void apiRegistrarCliente(HttpServletRequest req, HttpServletResponse resp, boolean ajax) throws IOException {
        ClienteDTO c = new ClienteDTO();
        c.setNombre(WebHelper.param(req, "nombre"));
        c.setEmail(WebHelper.param(req, "email"));
        c.setDocumento(WebHelper.param(req, "documento"));
        c.setTelefono(WebHelper.param(req, "telefono"));
        c.setDireccion(WebHelper.param(req, "direccion"));
        try {
            Integer id = service.crearCliente(c);
            c.setId(id);
            Map<String, Object> data = new HashMap<>();
            data.put("id", id);
            data.put("nombre", c.getNombre());
            data.put("email", c.getEmail());
            data.put("documento", c.getDocumento());
            JsonHelper.enviarOk(resp, data);
        } catch (ValidationException e) {
            JsonHelper.enviarError(resp, 422, e.getMessage());
        } catch (ServiceException e) {
            JsonHelper.enviarError(resp, 500, e.getMessage());
        }
    }
}