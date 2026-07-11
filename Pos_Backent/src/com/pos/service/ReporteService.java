package com.pos.service;

import com.pos.dao.*;
import com.pos.dto.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Servicio de Reportes y Dashboard.
 */
public class ReporteService {

    private final VentaDAO ventaDAO;
    private final CompraDAO compraDAO;
    private final DetalleVentaDAO detalleVentaDAO;
    private final DetalleCompraDAO detalleCompraDAO;
    private final DevolucionDAO devolucionDAO;
    private final ProductoDAO productoDAO;
    private final ClienteDAO clienteDAO;
    private final UsuarioDAO usuarioDAO;

    public ReporteService() {
        this.ventaDAO = DAOFactory.get(VentaDAO.class);
        this.compraDAO = DAOFactory.get(CompraDAO.class);
        this.detalleVentaDAO = DAOFactory.get(DetalleVentaDAO.class);
        this.detalleCompraDAO = DAOFactory.get(DetalleCompraDAO.class);
        this.devolucionDAO = DAOFactory.get(DevolucionDAO.class);
        this.productoDAO = DAOFactory.get(ProductoDAO.class);
        this.clienteDAO = DAOFactory.get(ClienteDAO.class);
        this.usuarioDAO = DAOFactory.get(UsuarioDAO.class);
    }

    public Map<String, Object> reporteVentas(LocalDateTime desde, LocalDateTime hasta, String tipo) {
        List<VentaDTO> ventas = ventaDAO.findByFechaRange(desde, hasta, "completada");
        List<DevolucionDTO> devoluciones = devolucionDAO.findByFechaRange(desde, hasta);

        BigDecimal totalVentas = ventas.stream().map(VentaDTO::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalDevoluciones = devoluciones.stream().map(DevolucionDTO::getTotalDevuelto).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal ventasNetas = totalVentas.subtract(totalDevoluciones);

        Map<String, Object> res = new HashMap<>();
        res.put("ventas", ventas);
        res.put("devoluciones", devoluciones);
        res.put("totalVentas", totalVentas);
        res.put("totalDevoluciones", totalDevoluciones);
        res.put("ventasNetas", ventasNetas);
        res.put("totalTransacciones", ventas.size());
        res.put("totalDevolucionesCount", devoluciones.size());
        res.put("promedioVenta", ventas.isEmpty() ? BigDecimal.ZERO : ventasNetas.divide(new BigDecimal(ventas.size()), 2, java.math.RoundingMode.HALF_UP));
        res.put("ventasPorMetodo", agruparPorMetodoPago(ventas));
        res.put("ventasAgrupadas", agruparPorPeriodo(ventas, tipo));
        res.put("productosMasVendidos", productosMasVendidos(desde, hasta));
        res.put("productosMasDevueltos", productosMasDevueltos(desde, hasta));
        res.put("fechaInicio", desde);
        res.put("fechaFin", hasta);
        res.put("tipo", tipo);
        return res;
    }

    public Map<String, Object> reporteCompras(LocalDateTime desde, LocalDateTime hasta, String tipo) {
        List<CompraDTO> compras = compraDAO.findByFechaRange(desde, hasta);
        BigDecimal totalCompras = compras.stream().map(CompraDTO::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, Object> res = new HashMap<>();
        res.put("compras", compras);
        res.put("totalCompras", totalCompras);
        res.put("totalTransacciones", compras.size());
        res.put("promedioCompra", compras.isEmpty() ? BigDecimal.ZERO : totalCompras.divide(new BigDecimal(compras.size()), 2, java.math.RoundingMode.HALF_UP));
        res.put("comprasPorProveedor", compraDAO.comprasPorProveedor(desde, hasta));
        res.put("comprasAgrupadas", compraDAO.comprasPorDia(desde, hasta));
        res.put("productosMasComprados", productosMasComprados(desde, hasta));
        res.put("fechaInicio", desde);
        res.put("fechaFin", hasta);
        res.put("tipo", tipo);
        return res;
    }

    public Map<String, Object> reporteGanancias(LocalDateTime desde, LocalDateTime hasta, String tipo) {
        List<VentaDTO> ventas = ventaDAO.findByFechaRange(desde, hasta, "completada");
        List<CompraDTO> compras = compraDAO.findByFechaRange(desde, hasta);

        BigDecimal ingresos = ventas.stream().map(VentaDTO::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal costos = compras.stream().map(CompraDTO::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal gananciaBruta = ingresos.subtract(costos);
        BigDecimal margen = ingresos.compareTo(BigDecimal.ZERO) > 0
            ? gananciaBruta.multiply(BigDecimal.valueOf(100)).divide(ingresos, 2, java.math.RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        Map<String, Object> res = new HashMap<>();
        res.put("ingresos", ingresos);
        res.put("costos", costos);
        res.put("gananciaBruta", gananciaBruta);
        res.put("margenGanancia", margen);
        res.put("analisisProductos", analizarGananciaPorProducto(desde, hasta));
        res.put("gananciaPorPeriodo", calcularGananciaPorPeriodo(desde, hasta, tipo));
        res.put("fechaInicio", desde);
        res.put("fechaFin", hasta);
        res.put("tipo", tipo);
        return res;
    }

    public Map<String, Object> reporteInventario() {
        Map<String, Object> res = new HashMap<>();
        res.put("productosSinStock", productoDAO.findSinStock());
        res.put("productosCriticos", productoDAO.findBajoStock(10));
        return res;
    }

    // Dashboard
    public Map<String, Object> dashboardData() {
        Map<String, Object> res = new HashMap<>();
        BigDecimal ventasHoy = ventaDAO.totalVentasHoy();
        BigDecimal ventasAyer = ventaDAO.totalVentasAyer();
        BigDecimal comprasHoy = ventaDAO.totalComprasHoy();
        BigDecimal comprasAyer = ventaDAO.totalComprasAyer();

        res.put("ventasHoy", ventasHoy);
        res.put("ventasAyer", ventasAyer);
        res.put("comprasHoy", comprasHoy);
        res.put("comprasAyer", comprasAyer);
        res.put("ventasPendientes", ventaDAO.countVentasPendientes());
        res.put("productosBajoStock", ventaDAO.countProductosBajoStock(10));
        res.put("ventasUltimos7Dias", ventaDAO.ventasPorDiaUltimos7Dias());

        // actividad reciente
        List<Map<String, Object>> actividad = new ArrayList<>();
        ventaDAO.findAll(null, "completada", null, null, 1, 0).stream().findFirst().ifPresent(v -> {
            Map<String, Object> item = new HashMap<>();
            item.put("title", "Venta #" + v.getId());
            item.put("meta", (v.getEstado() == null ? "—" : v.getEstado().getValor()) + " • " + (v.getCreatedAt() != null ? v.getCreatedAt().toLocalTime().toString() : ""));
            item.put("right", v.getTotalFormateado());
            item.put("icon", "fa-cart-shopping");
            actividad.add(item);
        });
        compraDAO.findAll(null, null, null, null, 1, 0).stream().findFirst().ifPresent(c -> {
            Map<String, Object> item = new HashMap<>();
            String prov = c.getProveedor() != null ? c.getProveedor().getNombre() : "Proveedor";
            item.put("title", "Compra #" + c.getId());
            item.put("meta", prov + " • " + (c.getCreatedAt() != null ? c.getCreatedAt().toLocalTime().toString() : ""));
            item.put("right", c.getTotalFormateado());
            item.put("icon", "fa-truck");
            actividad.add(item);
        });
        productoDAO.findBajoStock(1).stream().findFirst().ifPresent(p -> {
            Map<String, Object> item = new HashMap<>();
            item.put("title", "Stock bajo");
            item.put("meta", p.getNombre());
            item.put("right", p.getStock() == null ? "0" : p.getStock().toString());
            item.put("icon", "fa-triangle-exclamation");
            actividad.add(item);
        });
        clienteDAO.findAll(null, 1, 0).stream().findFirst().ifPresent(c -> {
            Map<String, Object> item = new HashMap<>();
            item.put("title", "Nuevo cliente");
            item.put("meta", c.getNombre());
            item.put("right", "—");
            item.put("icon", "fa-user-plus");
            actividad.add(item);
        });
        res.put("actividad", actividad);
        return res;
    }

    // ===== Privados =====
    private Map<String, Object> agruparPorMetodoPago(List<VentaDTO> ventas) {
        Map<String, Map<String, Object>> map = new LinkedHashMap<>();
        String[] metodos = {"efectivo", "tarjeta", "transferencia", "yape", "plin"};
        for (String m : metodos) {
            Map<String, Object> v = new HashMap<>();
            v.put("total", BigDecimal.ZERO);
            v.put("cantidad", 0);
            map.put(m, v);
        }
        for (VentaDTO v : ventas) {
            String m = v.getMetodoPago() == null ? "efectivo" : v.getMetodoPago().getValor();
            Map<String, Object> entry = map.computeIfAbsent(m, k -> {
                Map<String, Object> e = new HashMap<>();
                e.put("total", BigDecimal.ZERO);
                e.put("cantidad", 0);
                return e;
            });
            entry.put("total", ((BigDecimal) entry.get("total")).add(v.getTotal()));
            entry.put("cantidad", (Integer) entry.get("cantidad") + 1);
        }
        return new LinkedHashMap<>(map);
    }

    private Map<String, BigDecimal> agruparPorPeriodo(List<VentaDTO> ventas, String tipo) {
        Map<String, BigDecimal> map = new TreeMap<>();
        for (VentaDTO v : ventas) {
            String key = formatearPeriodo(v.getFecha(), tipo);
            map.merge(key, v.getTotal(), BigDecimal::add);
        }
        return map;
    }

    private String formatearPeriodo(LocalDateTime fecha, String tipo) {
        if (fecha == null) return "—";
        return switch (tipo == null ? "diario" : tipo) {
            case "semanal" -> String.format("%d-W%02d", fecha.getYear(), fecha.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear()));
            case "mensual" -> String.format("%d-%02d", fecha.getYear(), fecha.getMonthValue());
            default -> fecha.toLocalDate().toString();
        };
    }

    private List<Map<String, Object>> productosMasVendidos(LocalDateTime desde, LocalDateTime hasta) {
        List<Map<String, Object>> res = new ArrayList<>();
        for (Object[] row : detalleVentaDAO.productosMasVendidos(desde, hasta, 10)) {
            Integer pid = (Integer) row[0];
            BigDecimal total = (BigDecimal) row[1];
            BigDecimal ingresos = (BigDecimal) row[2];
            Map<String, Object> item = new HashMap<>();
            item.put("producto", productoDAO.findById(pid).orElse(null));
            item.put("totalVendido", total);
            item.put("totalIngresos", ingresos);
            res.add(item);
        }
        return res;
    }

    private List<Map<String, Object>> productosMasComprados(LocalDateTime desde, LocalDateTime hasta) {
        List<Map<String, Object>> res = new ArrayList<>();
        for (Object[] row : detalleCompraDAO.productosMasComprados(desde, hasta, 10)) {
            Integer pid = (Integer) row[0];
            BigDecimal total = (BigDecimal) row[1];
            Map<String, Object> item = new HashMap<>();
            item.put("producto", productoDAO.findById(pid).orElse(null));
            item.put("totalComprado", total);
            res.add(item);
        }
        return res;
    }

    private List<Map<String, Object>> productosMasDevueltos(LocalDateTime desde, LocalDateTime hasta) {
        List<Map<String, Object>> res = new ArrayList<>();
        for (Object[] row : devolucionDAO.productosMasDevueltos(desde, hasta, 10)) {
            Integer pid = (Integer) row[0];
            BigDecimal cantidad = (BigDecimal) row[1];
            BigDecimal monto = (BigDecimal) row[2];
            Map<String, Object> item = new HashMap<>();
            item.put("producto", productoDAO.findById(pid).orElse(null));
            item.put("totalDevuelto", cantidad);
            item.put("totalMonto", monto);
            res.add(item);
        }
        return res;
    }

    private List<Map<String, Object>> analizarGananciaPorProducto(LocalDateTime desde, LocalDateTime hasta) {
        List<Map<String, Object>> res = new ArrayList<>();
        for (Object[] row : detalleVentaDAO.ventasPorProducto(desde, hasta)) {
            Integer pid = (Integer) row[0];
            BigDecimal cantidadVendida = (BigDecimal) row[1];
            BigDecimal ingresos = (BigDecimal) row[2];
            ProductoDTO prod = productoDAO.findById(pid).orElse(null);
            if (prod == null) continue;
            BigDecimal precioCompra = prod.getPrecioCompra() == null ? BigDecimal.ZERO : prod.getPrecioCompra();
            BigDecimal costos = cantidadVendida.multiply(precioCompra);
            BigDecimal ganancia = ingresos.subtract(costos);
            BigDecimal margen = ingresos.compareTo(BigDecimal.ZERO) > 0
                ? ganancia.multiply(BigDecimal.valueOf(100)).divide(ingresos, 2, java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

            Map<String, Object> item = new HashMap<>();
            item.put("producto", prod);
            item.put("cantidadVendida", cantidadVendida);
            item.put("ingresos", ingresos);
            item.put("costos", costos);
            item.put("ganancia", ganancia);
            item.put("margen", margen);
            res.add(item);
        }
        res.sort((a, b) -> ((BigDecimal) b.get("ganancia")).compareTo((BigDecimal) a.get("ganancia")));
        return res;
    }

    private Map<String, Map<String, BigDecimal>> calcularGananciaPorPeriodo(LocalDateTime desde, LocalDateTime hasta, String tipo) {
        Map<String, BigDecimal> ventasMap = new TreeMap<>();
        Map<String, BigDecimal> comprasMap = new TreeMap<>();
        for (VentaDTO v : ventaDAO.findByFechaRange(desde, hasta, "completada")) {
            String k = formatearPeriodo(v.getFecha(), tipo);
            ventasMap.merge(k, v.getTotal(), BigDecimal::add);
        }
        for (CompraDTO c : compraDAO.findByFechaRange(desde, hasta)) {
            String k = formatearPeriodo(c.getFecha(), tipo);
            comprasMap.merge(k, c.getTotal(), BigDecimal::add);
        }
        Set<String> keys = new TreeSet<>();
        keys.addAll(ventasMap.keySet());
        keys.addAll(comprasMap.keySet());

        Map<String, Map<String, BigDecimal>> res = new LinkedHashMap<>();
        for (String k : keys) {
            BigDecimal i = ventasMap.getOrDefault(k, BigDecimal.ZERO);
            BigDecimal co = comprasMap.getOrDefault(k, BigDecimal.ZERO);
            Map<String, BigDecimal> v = new LinkedHashMap<>();
            v.put("ingresos", i);
            v.put("costos", co);
            v.put("ganancia", i.subtract(co));
            res.put(k, v);
        }
        return res;
    }
}