package com.pos.service;

import com.pos.config.ConexionBD;
import com.pos.dao.*;
import com.pos.dto.*;
import com.pos.exception.NotFoundException;
import com.pos.exception.ServiceException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Servicio de Devoluciones.
 */
public class DevolucionService {

    private final DevolucionDAO devolucionDAO;
    private final DetalleDevolucionDAO detalleDAO;
    private final VentaDAO ventaDAO;
    private final DetalleVentaDAO detalleVentaDAO;
    private final ProductoDAO productoDAO;

    public DevolucionService() {
        this.devolucionDAO = DAOFactory.get(DevolucionDAO.class);
        this.detalleDAO = DAOFactory.get(DetalleDevolucionDAO.class);
        this.ventaDAO = DAOFactory.get(VentaDAO.class);
        this.detalleVentaDAO = DAOFactory.get(DetalleVentaDAO.class);
        this.productoDAO = DAOFactory.get(ProductoDAO.class);
    }

    public Optional<DevolucionDTO> findById(Integer id) {
        Optional<DevolucionDTO> opt = devolucionDAO.findById(id);
        opt.ifPresent(d -> {
            d.setDetalles(detalleDAO.findByDevolucionId(id));
        });
        return opt;
    }

    public List<DevolucionDTO> listar(int pagina, int porPagina) {
        int offset = (pagina - 1) * porPagina;
        return devolucionDAO.findAll(porPagina, offset);
    }

    public Map<String, Object> cargarFormularioDevolucion(Integer ventaId) {
        VentaDTO venta = ventaDAO.findById(ventaId)
            .orElseThrow(() -> new NotFoundException("Venta no encontrada"));

        if (venta.getEstado() == com.pos.enums.EstadoVenta.ANULADA) {
            throw new ServiceException("No se pueden realizar devoluciones de una venta anulada");
        }

        List<DetalleVentaDTO> detalles = detalleVentaDAO.findByVentaId(ventaId);
        // Calcular cantidad devuelta para cada producto
        for (DetalleVentaDTO d : detalles) {
            BigDecimal devuelto = detalleVentaDAO.cantidadDevuelta(ventaId, d.getProductoId());
            d.setCantidadDevuelta(devuelto);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("venta", venta);
        data.put("detalles", detalles);
        return data;
    }

    /**
     * Procesa la devolución. productos es un Map<Integer productoId, Integer cantidad>
     */
    public Integer procesar(Integer userId, Integer ventaId, Map<Integer, Integer> productos, String motivo) {
        if (productos == null || productos.isEmpty()) {
            throw new ServiceException("Debes especificar una cantidad para al menos un producto");
        }
        VentaDTO venta = ventaDAO.findById(ventaId)
            .orElseThrow(() -> new NotFoundException("Venta no encontrada"));

        if (venta.getEstado() == com.pos.enums.EstadoVenta.ANULADA) {
            throw new ServiceException("No se pueden realizar devoluciones de una venta anulada");
        }

        try (Connection cn = ConexionBD.getConnection()) {
            cn.setAutoCommit(false);
            try {
                BigDecimal totalDevuelto = BigDecimal.ZERO;
                // Validar y calcular
                for (Map.Entry<Integer, Integer> entry : productos.entrySet()) {
                    Integer productoId = entry.getKey();
                    Integer cantidad = entry.getValue();
                    if (cantidad == null || cantidad <= 0) continue;

                    DetalleVentaDTO detVenta = detalleVentaDAO.findByVentaYProducto(ventaId, productoId);
                    if (detVenta == null) {
                        throw new ServiceException("El producto con ID " + productoId + " no pertenece a esta venta");
                    }
                    BigDecimal yaDevuelto = detalleVentaDAO.cantidadDevuelta(ventaId, productoId);
                    BigDecimal cantidadVendida = detVenta.getCantidad();
                    if (new BigDecimal(cantidad).compareTo(cantidadVendida.subtract(yaDevuelto)) > 0) {
                        String nombre = detVenta.getProducto() != null ? detVenta.getProducto().getNombre() : "ID " + productoId;
                        throw new ServiceException("La cantidad a devolver para el producto " + nombre + " excede la cantidad permitida");
                    }
                    BigDecimal subtotal = new BigDecimal(cantidad).multiply(detVenta.getPrecioUnitario());
                    totalDevuelto = totalDevuelto.add(subtotal);
                }

                // Crear devolucion
                DevolucionDTO dev = new DevolucionDTO();
                dev.setVentaId(ventaId);
                dev.setUserId(userId);
                dev.setFecha(LocalDateTime.now());
                dev.setMotivo(motivo);
                dev.setTotalDevuelto(totalDevuelto);
                Integer devId = devolucionDAO.insert(dev);

                // Insertar detalles y restaurar stock
                for (Map.Entry<Integer, Integer> entry : productos.entrySet()) {
                    Integer productoId = entry.getKey();
                    Integer cantidad = entry.getValue();
                    if (cantidad == null || cantidad <= 0) continue;

                    DetalleVentaDTO detVenta = detalleVentaDAO.findByVentaYProducto(ventaId, productoId);
                    BigDecimal subtotal = new BigDecimal(cantidad).multiply(detVenta.getPrecioUnitario());

                    DetalleDevolucionDTO dd = new DetalleDevolucionDTO();
                    dd.setDevolucionId(devId);
                    dd.setProductoId(productoId);
                    dd.setCantidad(cantidad);
                    dd.setPrecioUnitario(detVenta.getPrecioUnitario());
                    dd.setSubtotal(subtotal);
                    detalleDAO.insert(dd);

                    productoDAO.aumentarStock(productoId, new BigDecimal(cantidad));
                }

                cn.commit();
                return devId;
            } catch (Exception e) {
                cn.rollback();
                throw e instanceof ServiceException ? (ServiceException) e : new ServiceException("Error al procesar devolucion: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new ServiceException("Error de conexion: " + e.getMessage(), e);
        }
    }
}