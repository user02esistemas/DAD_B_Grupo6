package com.pos.web.servlet;

import com.pos.dto.*;
import com.pos.service.CatalogoService;
import com.pos.service.ProductoService;
import com.pos.service.VentaService;
import com.pos.web.helper.JsonHelper;
import com.pos.web.helper.WebHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servlet para endpoints API/AJAX del sistema.
 */
@WebServlet(name = "ApiServlet", urlPatterns = "/api/*")
public class ApiServlet extends HttpServlet {

    private final ProductoService productoService = new ProductoService();
    private final VentaService ventaService = new VentaService();
    private final CatalogoService catalogoService = new CatalogoService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        try {
            switch (path) {
                case "/pos/buscar-producto" -> buscarProductoPorCodigo(req, resp);
                case "/pos/buscar-productos" -> buscarProductos(req, resp);
                case "/pos/buscar-cliente" -> buscarCliente(req, resp);
                case "/pos/registrar-cliente" -> JsonHelper.enviarError(resp, 405, "Use POST");
                case "/compras/buscar-producto" -> buscarProductoCompra(req, resp);
                case "/compras/buscar-proveedor" -> buscarProveedorCompra(req, resp);
                case "/categorias" -> apiCategorias(resp);
                case "/unidades" -> apiUnidades(resp);
                case "/productos/sin-stock" -> apiProductosSinStock(resp);
                case "/productos/bajo-stock" -> apiProductosBajoStock(resp);
                default -> JsonHelper.enviarError(resp, 404, "Endpoint no encontrado: " + path);
            }

        } catch (Exception e) {
            JsonHelper.enviarError(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        try {
            if ("/pos/registrar-cliente".equals(path)) {
                registrarCliente(req, resp);
            } else {
                JsonHelper.enviarError(resp, 404, "Endpoint no encontrado: " + path);
            }
        } catch (Exception e) {
            JsonHelper.enviarError(resp, 500, e.getMessage());
        }
    }

    private void buscarProductoPorCodigo(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String codigo = WebHelper.param(req, "codigo");
        if (codigo == null || codigo.isBlank()) {
            JsonHelper.enviarError(resp, 400, "Código de barras requerido");
            return;
        }
        ProductoDTO p = productoService.findByCodigoBarras(codigo).orElse(null);
        if (p == null) {
            JsonHelper.enviarError(resp, 404, "Producto no encontrado");
            return;
        }
        if (p.getStock() == null || p.getStock().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            JsonHelper.enviarError(resp, 404, "Producto sin stock disponible");
            return;
        }
        if (Boolean.FALSE.equals(p.getEstado())) {
            JsonHelper.enviarError(resp, 404, "Producto no disponible");
            return;
        }
        // Responder con clave 'producto' para que el JSP lea j.producto
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("producto", toJsonProducto(p));
        JsonHelper.enviarJson(resp, result);
    }

    private void buscarProductos(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String termino = WebHelper.param(req, "termino");
        if (termino == null || termino.length() < 2) {
            JsonHelper.enviarError(resp, 400, "Término de búsqueda debe tener al menos 2 caracteres");
            return;
        }
        List<ProductoDTO> productos = productoService.buscar(termino, 10);
        // Responder con clave 'productos' para que el JSP lea j.productos
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("productos", productos.stream().map(this::toJsonProducto).toList());
        JsonHelper.enviarJson(resp, result);
    }

    private void buscarCliente(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String q = WebHelper.param(req, "q");
        List<ClienteDTO> clientes = catalogoService.buscarClientes(q, 10);
        JsonHelper.enviarJson(resp, clientes.stream().map(c -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", c.getId());
            m.put("nombre", c.getNombre());
            m.put("email", c.getEmail());
            m.put("documento", c.getDocumento());
            return m;
        }).toList());
    }

    private void registrarCliente(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        ClienteDTO c = new ClienteDTO();
        c.setNombre(WebHelper.param(req, "nombre"));
        c.setEmail(WebHelper.param(req, "email"));
        c.setDocumento(WebHelper.param(req, "documento"));
        c.setTelefono(WebHelper.param(req, "telefono"));
        c.setDireccion(WebHelper.param(req, "direccion"));
        try {
            Integer id = catalogoService.crearCliente(c);
            Map<String, Object> clienteData = new HashMap<>();
            clienteData.put("id", id);
            clienteData.put("nombre", c.getNombre());
            clienteData.put("email", c.getEmail());
            clienteData.put("documento", c.getDocumento());
            // Responder con clave 'cliente' para que el JSP lea j.cliente
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("cliente", clienteData);
            JsonHelper.enviarJson(resp, result);
        } catch (Exception e) {
            JsonHelper.enviarError(resp, 422, e.getMessage());
        }
    }

    private void buscarProductoCompra(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String q = WebHelper.param(req, "q");
        boolean exact = "true".equals(req.getParameter("exact"));
        List<ProductoDTO> productos;
        if (exact && q != null && !q.isBlank()) {
            ProductoDTO p = productoService.findByCodigoBarras(q).orElse(null);
            productos = p == null ? List.of() : List.of(p);
        } else {
            productos = productoService.buscar(q == null ? "" : q, 20);
        }
        JsonHelper.enviarJson(resp, productos.stream().map(p -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", p.getId());
            m.put("nombre", p.getNombre());
            m.put("codigo", p.getCodigoBarras());
            m.put("precio_compra", p.getPrecioCompra());
            m.put("stock", p.getStock());
            m.put("permite_decimales", p.getUnidadMedida() != null && Boolean.TRUE.equals(p.getUnidadMedida().getPermiteDecimales()));
            m.put("unidad_abreviatura", p.getUnidadMedida() == null ? "und" : p.getUnidadMedida().getAbreviatura());
            return m;
        }).toList());
    }

    private void buscarProveedorCompra(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String q = WebHelper.param(req, "q");
        List<ProveedorDTO> proveedores = catalogoService.buscarProveedores(q, 10);
        JsonHelper.enviarJson(resp, proveedores.stream().map(p -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", p.getId());
            m.put("nombre", p.getNombre());
            m.put("ruc", p.getRucDni());
            m.put("telefono", p.getTelefono());
            return m;
        }).toList());
    }

    private void apiCategorias(HttpServletResponse resp) throws IOException {
        JsonHelper.enviarJson(resp, catalogoService.categoriasActivas().stream().map(c -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", c.getId());
            m.put("nombre", c.getNombre());
            return m;
        }).toList());
    }

    private void apiUnidades(HttpServletResponse resp) throws IOException {
        JsonHelper.enviarJson(resp, catalogoService.listarUnidades(null, 1, 100).stream().map(u -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", u.getId());
            m.put("nombre", u.getNombre());
            m.put("abreviatura", u.getAbreviatura());
            m.put("permite_decimales", u.getPermiteDecimales());
            return m;
        }).toList());
    }

    private void apiProductosSinStock(HttpServletResponse resp) throws IOException {
        List<ProductoDTO> lista = productoService.sinStock();
        JsonHelper.enviarJson(resp, lista.stream().map(p -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", p.getId());
            m.put("nombre", p.getNombre());
            m.put("stock", p.getStock());
            return m;
        }).toList());
    }

    private void apiProductosBajoStock(HttpServletResponse resp) throws IOException {
        List<ProductoDTO> lista = productoService.bajoStock(10);
        JsonHelper.enviarJson(resp, lista.stream().map(p -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", p.getId());
            m.put("nombre", p.getNombre());
            m.put("stock", p.getStock());
            return m;
        }).toList());
    }


    private Map<String, Object> toJsonProducto(ProductoDTO p) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", p.getId());
        m.put("nombre", p.getNombre());
        m.put("codigo_barras", p.getCodigoBarras());
        m.put("precio", p.getPrecio());
        m.put("precio_formateado", p.getPrecioFormateado());
        m.put("stock", p.getStock());
        m.put("categoria", p.getCategoria() == null ? "Sin categoría" : p.getCategoria().getNombre());
        m.put("descripcion", p.getDescripcion());
        m.put("permite_decimales", p.getUnidadMedida() != null && Boolean.TRUE.equals(p.getUnidadMedida().getPermiteDecimales()));
        m.put("unidad_abreviatura", p.getUnidadMedida() == null ? "und" : p.getUnidadMedida().getAbreviatura());
        return m;
    }

}