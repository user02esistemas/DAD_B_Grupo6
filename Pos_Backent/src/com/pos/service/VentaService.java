package com.pos.service;

import com.pos.config.ConexionBD;
import com.pos.dao.*;
import com.pos.dto.*;
import com.pos.enums.EstadoVenta;
import com.pos.enums.MetodoPago;
import com.pos.exception.NotFoundException;
import com.pos.exception.ServiceException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Servicio de Ventas con manejo transaccional.
 */
public class VentaService {

    private final VentaDAO ventaDAO;
    private final DetalleVentaDAO detalleDAO;
    private final ProductoDAO productoDAO;
    private final ClienteDAO clienteDAO;
    private final DevolucionDAO devolucionDAO;

    public VentaService() {
        this.ventaDAO = DAOFactory.get(VentaDAO.class);
        this.detalleDAO = DAOFactory.get(DetalleVentaDAO.class);
        this.productoDAO = DAOFactory.get(ProductoDAO.class);
        this.clienteDAO = DAOFactory.get(ClienteDAO.class);
        this.devolucionDAO = DAOFactory.get(DevolucionDAO.class);
    }

    public Optional<VentaDTO> findById(Integer id) {
        Optional<VentaDTO> opt = ventaDAO.findById(id);
        opt.ifPresent(v -> {
            v.setDetalles(detalleDAO.findByVentaId(id));
            v.setDevoluciones(devolucionDAO.findByVentaId(id));
        });
        return opt;
    }

    public List<VentaDTO> listar(String search, String estado, LocalDateTime desde, LocalDateTime hasta, int pagina, int porPagina) {
        int offset = (pagina - 1) * porPagina;
        return ventaDAO.findAll(search, estado, desde, hasta, porPagina, offset);
    }

    public int contar(String search, String estado, LocalDateTime desde, LocalDateTime hasta) {
        return ventaDAO.countAll(search, estado, desde, hasta);
    }

    /**
     * Registra una venta nueva. Transacción atómica:
     *  1. Inserta venta
     *  2. Inserta detalles
     *  3. Reduce stock
     */
    public Integer registrar(Integer userId, Integer clienteId, String metodoPago,
                             BigDecimal total, List<Map<String, Object>> productos) {
        if (productos == null || productos.isEmpty()) {
            throw new ServiceException("Debe agregar al menos un producto");
        }
        if (metodoPago == null || metodoPago.isBlank()) {
            throw new ServiceException("Debe seleccionar un método de pago");
        }
        MetodoPago mp = MetodoPago.fromString(metodoPago);

        try (Connection cn = ConexionBD.getConnection()) {
            cn.setAutoCommit(false);
            try {
                // Validar cliente si se proporciona
                if (clienteId != null && clienteDAO.findById(clienteId).isEmpty()) {
                    throw new ServiceException("El cliente seleccionado no existe");
                }

                // 1. Insertar venta
                VentaDTO venta = new VentaDTO();
                venta.setUserId(userId);
                venta.setClienteId(clienteId);
                venta.setFecha(LocalDateTime.now());
                venta.setMetodoPago(mp);
                venta.setTotal(total);
                venta.setEstado(EstadoVenta.COMPLETADA);

                Integer ventaId = ventaDAO.insert(venta);

                // 2. Insertar detalles y reducir stock
                for (Map<String, Object> p : productos) {
                    Integer productoId = (Integer) p.get("producto_id");
                    BigDecimal cantidad = new BigDecimal(p.get("cantidad").toString());
                    BigDecimal precioUnitario = new BigDecimal(p.get("precio_unitario").toString());

                    Optional<ProductoDTO> prodOpt = productoDAO.findById(productoId);
                    if (prodOpt.isEmpty()) {
                        throw new ServiceException("Producto no encontrado ID: " + productoId);
                    }
                    ProductoDTO prod = prodOpt.get();
                    if (!prod.tieneStock(cantidad)) {
                        throw new ServiceException("Stock insuficiente para el producto: " + prod.getNombre());
                    }
                    if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
                        throw new ServiceException("La cantidad debe ser mayor a 0");
                    }
                    if (precioUnitario.compareTo(BigDecimal.ZERO) < 0) {
                        throw new ServiceException("El precio unitario no puede ser negativo");
                    }

                    DetalleVentaDTO det = new DetalleVentaDTO();
                    det.setVentaId(ventaId);
                    det.setProductoId(productoId);
                    det.setCantidad(cantidad);
                    det.setPrecioUnitario(precioUnitario);
                    det.setSubtotal(cantidad.multiply(precioUnitario));
                    detalleDAO.insert(det);

                    boolean reducido = productoDAO.reducirStock(productoId, cantidad);
                    if (!reducido) {
                        throw new ServiceException("No se pudo reducir el stock del producto: " + prod.getNombre());
                    }
                }

                cn.commit();
                return ventaId;
            } catch (Exception e) {
                cn.rollback();
                throw e instanceof ServiceException ? (ServiceException) e : new ServiceException("Error al registrar venta: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new ServiceException("Error de conexion: " + e.getMessage(), e);
        }
    }

    public boolean anular(Integer ventaId) {
        VentaDTO venta = ventaDAO.findById(ventaId)
            .orElseThrow(() -> new NotFoundException("Venta no encontrada"));

        if (venta.getEstado() == EstadoVenta.ANULADA) {
            throw new ServiceException("Esta venta ya ha sido anulada");
        }

        try (Connection cn = ConexionBD.getConnection()) {
            cn.setAutoCommit(false);
            try {
                // Restaurar stock
                List<DetalleVentaDTO> detalles = detalleDAO.findByVentaId(ventaId);
                for (DetalleVentaDTO d : detalles) {
                    productoDAO.aumentarStock(d.getProductoId(), d.getCantidad());
                }
                // Cambiar estado
                ventaDAO.updateEstado(ventaId, EstadoVenta.ANULADA.getValor());
                cn.commit();
                return true;
            } catch (Exception e) {
                cn.rollback();
                throw new ServiceException("Error al anular venta: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new ServiceException("Error de conexion: " + e.getMessage(), e);
        }
    }

    public boolean eliminarPendiente(Integer ventaId) {
        VentaDTO venta = ventaDAO.findById(ventaId)
            .orElseThrow(() -> new NotFoundException("Venta no encontrada"));

        if (venta.getEstado() != EstadoVenta.PENDIENTE) {
            throw new ServiceException("Solo se pueden eliminar ventas pendientes");
        }

        try (Connection cn = ConexionBD.getConnection()) {
            cn.setAutoCommit(false);
            try {
                List<DetalleVentaDTO> detalles = detalleDAO.findByVentaId(ventaId);
                for (DetalleVentaDTO d : detalles) {
                    productoDAO.aumentarStock(d.getProductoId(), d.getCantidad());
                }
                detalleDAO.deleteByVentaId(ventaId);
                ventaDAO.delete(ventaId);
                cn.commit();
                return true;
            } catch (Exception e) {
                cn.rollback();
                throw new ServiceException("Error al eliminar venta: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new ServiceException("Error de conexion: " + e.getMessage(), e);
        }
    }

    public List<ClienteDTO> listarClientesSelect() {
        return clienteDAO.findAll(null, 1000, 0);
    }
}