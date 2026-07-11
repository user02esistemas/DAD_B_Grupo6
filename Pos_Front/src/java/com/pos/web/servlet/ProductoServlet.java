package com.pos.web.servlet;

import com.pos.dto.*;
import com.pos.exception.ServiceException;
import com.pos.service.ProductoService;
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
 * Servlet para gestion de Productos.
 */
@WebServlet(name = "ProductoServlet", urlPatterns = "/productos")
public class ProductoServlet extends HttpServlet {

    private final ProductoService productoService = new ProductoService();
    private final CatalogoService catalogoService = new CatalogoService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = WebHelper.param(req, "accion", "listar");
        try {
            switch (accion) {
                case "listar" -> listar(req, resp);
                case "crear" -> mostrarCrear(req, resp);
                case "editar" -> mostrarEditar(req, resp);
                case "eliminar" -> eliminar(req, resp);
                case "api_editar" -> apiEditar(req, resp);
                default -> resp.sendError(400, "Accion no valida");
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
                case "eliminar" -> eliminarPost(req, resp, ajax);
                default -> resp.sendError(400, "Accion no valida");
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
        Integer categoriaId = WebHelper.paramInt(req, "categoria_id");
        Boolean estado = req.getParameter("estado") == null || req.getParameter("estado").isBlank()
                ? null : "1".equals(req.getParameter("estado"));

        List<ProductoDTO> lista = productoService.listar(texto, categoriaId, estado, pagina, porPagina);
        int total = productoService.contar(texto, categoriaId, estado);

        req.setAttribute("registros", lista);
        req.setAttribute("total", total);
        req.setAttribute("texto", texto);
        req.setAttribute("categoria_id", categoriaId);
        req.setAttribute("estado", estado);
        req.setAttribute("categorias", catalogoService.categoriasActivas());
        req.setAttribute("unidadesMedida", catalogoService.listarUnidades(null, 1, 100));
        req.getRequestDispatcher("/WEB-INF/views/producto/index.jsp").forward(req, resp);
    }

    private void mostrarCrear(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("categorias", catalogoService.categoriasActivas());
        req.setAttribute("unidadesMedida", catalogoService.listarUnidades(null, 1, 100));
        req.getRequestDispatcher("/WEB-INF/views/producto/create.jsp").forward(req, resp);
    }

    private void mostrarEditar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = WebHelper.paramInt(req, "id");
        if (id == null) { resp.sendError(400); return; }
        ProductoDTO p = productoService.findById(id).orElse(null);
        req.setAttribute("producto", p);
        req.setAttribute("categorias", catalogoService.categoriasActivas());
        req.setAttribute("unidadesMedida", catalogoService.listarUnidades(null, 1, 100));
        req.getRequestDispatcher("/WEB-INF/views/producto/edit.jsp").forward(req, resp);
    }

    private void apiEditar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Integer id = WebHelper.paramInt(req, "id");
            if (id == null) { JsonHelper.enviarError(resp, 400, "ID requerido"); return; }
            ProductoDTO p = productoService.findById(id).orElse(null);
            if (p == null) { JsonHelper.enviarError(resp, 404, "No encontrado"); return; }
            JsonHelper.enviarOk(resp, p);
        } catch (Exception e) {
            e.printStackTrace();
            try { JsonHelper.enviarError(resp, 500, "Error: " + e.getMessage()); }
            catch (Exception ignored) {}
        }
    }

    private void eliminar(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        Integer id = WebHelper.paramInt(req, "id");
        if (id == null) { resp.sendError(400); return; }
        try {
            productoService.eliminar(id);
            resp.sendRedirect(req.getContextPath() + "/productos?accion=listar&ok=Producto eliminado correctamente");
        } catch (ServiceException e) {
            resp.sendRedirect(req.getContextPath() + "/productos?accion=listar&error=" + e.getMessage());
        }
    }

    private void guardar(HttpServletRequest req, HttpServletResponse resp, boolean ajax) throws IOException {
        ProductoDTO p = new ProductoDTO();
        p.setNombre(WebHelper.param(req, "nombre"));
        p.setCodigoBarras(WebHelper.param(req, "codigo_barras"));
        p.setDescripcion(WebHelper.param(req, "descripcion"));
        String precio = WebHelper.param(req, "precio");
        String precioC = WebHelper.param(req, "precio_compra", "0");
        if (precio != null) p.setPrecio(new BigDecimal(precio));
        if (precioC != null) p.setPrecioCompra(new BigDecimal(precioC));
        p.setEstado("1".equals(WebHelper.param(req, "estado", "1")));
        p.setCategoriaId(WebHelper.paramInt(req, "categoria_id"));
        p.setUnidadMedidaId(WebHelper.paramInt(req, "unidad_medida_id"));
        Integer id = productoService.crear(p);
        if (ajax) JsonHelper.enviarOk(resp, Map.of("id", id));
        else resp.sendRedirect(req.getContextPath() + "/productos?accion=listar&ok=Producto creado correctamente");
    }

    private void actualizar(HttpServletRequest req, HttpServletResponse resp, boolean ajax) throws IOException {
        Integer id = WebHelper.paramInt(req, "id");
        if (id == null) { if (ajax) JsonHelper.enviarError(resp, 400, "ID requerido"); else resp.sendError(400); return; }
        ProductoDTO p = new ProductoDTO();
        p.setId(id);
        p.setNombre(WebHelper.param(req, "nombre"));
        p.setCodigoBarras(WebHelper.param(req, "codigo_barras"));
        p.setDescripcion(WebHelper.param(req, "descripcion"));
        String precio = WebHelper.param(req, "precio");
        String precioC = WebHelper.param(req, "precio_compra", "0");
        if (precio != null) p.setPrecio(new BigDecimal(precio));
        if (precioC != null) p.setPrecioCompra(new BigDecimal(precioC));
        p.setEstado("1".equals(WebHelper.param(req, "estado", "1")));
        p.setCategoriaId(WebHelper.paramInt(req, "categoria_id"));
        p.setUnidadMedidaId(WebHelper.paramInt(req, "unidad_medida_id"));
        boolean ok = productoService.actualizar(p);
        if (ajax) JsonHelper.enviarOk(resp, Map.of("ok", ok));
        else resp.sendRedirect(req.getContextPath() + "/productos?accion=listar&ok=Producto actualizado correctamente");
    }

    private void eliminarPost(HttpServletRequest req, HttpServletResponse resp, boolean ajax) throws IOException {
        Integer id = WebHelper.paramInt(req, "id");
        if (id == null) { if (ajax) JsonHelper.enviarError(resp, 400, "ID requerido"); else resp.sendError(400); return; }
        try {
            productoService.eliminar(id);
            if (ajax) JsonHelper.enviarOk(resp, Map.of("deleted", true));
            else resp.sendRedirect(req.getContextPath() + "/productos?accion=listar&ok=Producto eliminado");
        } catch (ServiceException e) {
            if (ajax) JsonHelper.enviarError(resp, 400, e.getMessage());
            else resp.sendRedirect(req.getContextPath() + "/productos?accion=listar&error=" + e.getMessage());
        }
    }
}