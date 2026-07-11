package com.pos.service;

import com.pos.config.ConexionBD;
import com.pos.dao.*;
import com.pos.dto.*;
import com.pos.enums.EstadoCompra;
import com.pos.exception.NotFoundException;
import com.pos.exception.ServiceException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Servicio de Compras con manejo transaccional.
 */
public class CompraService {

    private final CompraDAO compraDAO;
    private final DetalleCompraDAO detalleDAO;
    private final ProductoDAO productoDAO;
    private final ProveedorDAO proveedorDAO;

    public CompraService() {
        this.compraDAO = DAOFactory.get(CompraDAO.class);
        this.detalleDAO = DAOFactory.get(DetalleCompraDAO.class);
        this.productoDAO = DAOFactory.get(ProductoDAO.class);
        this.proveedorDAO = DAOFactory.get(ProveedorDAO.class);
    }

    public Optional<CompraDTO> findById(Integer id) {
        Optional<CompraDTO> opt = compraDAO.findById(id);
        opt.ifPresent(c -> c.setDetalles(detalleDAO.findByCompraId(id)));
        return opt;
    }

    public List<CompraDTO> listar(Integer proveedorId, String estado, LocalDateTime desde, LocalDateTime hasta, int pagina, int porPagina) {
        int offset = (pagina - 1) * porPagina;
        return compraDAO.findAll(proveedorId, estado, desde, hasta, porPagina, offset);
    }

    public int contar(Integer proveedorId, String estado, LocalDateTime desde, LocalDateTime hasta) {
        return compraDAO.countAll(proveedorId, estado, desde, hasta);
    }

    /**
     * Registra una compra. Permite crear productos nuevos en línea.
     */
    public Integer registrar(Integer userId, Integer proveedorId, LocalDateTime fecha,
                              List<Map<String, Object>> productos) {
        if (proveedorId == null) {
            throw new ServiceException("Debe seleccionar un proveedor");
        }
        if (productos == null || productos.isEmpty()) {
            throw new ServiceException("Debe agregar al menos un producto");
        }
        if (proveedorDAO.findById(proveedorId).isEmpty()) {
            throw new ServiceException("El proveedor no existe");
        }

        try (Connection cn = ConexionBD.getConnection()) {
            cn.setAutoCommit(false);
            try {
                BigDecimal total = BigDecimal.ZERO;
                for (Map<String, Object> p : productos) {
                    BigDecimal cantidad = new BigDecimal(p.get("cantidad").toString());
                    BigDecimal pu = new BigDecimal(p.get("precio_unitario").toString());
                    total = total.add(cantidad.multiply(pu));
                }

                CompraDTO compra = new CompraDTO();
                compra.setProveedorId(proveedorId);
                compra.setUserId(userId);
                compra.setFecha(fecha == null ? LocalDateTime.now() : fecha);
                compra.setTotal(total);
                compra.setEstado(EstadoCompra.ACTIVO);
                Integer compraId = compraDAO.insert(compra);

                for (Map<String, Object> p : productos) {
                    Integer productoId;
                    boolean esNuevo = Boolean.TRUE.equals(p.get("es_nuevo"));
                    BigDecimal cantidad = new BigDecimal(p.get("cantidad").toString());
                    BigDecimal precioUnitario = new BigDecimal(p.get("precio_unitario").toString());

                    if (esNuevo) {
                        ProductoDTO np = new ProductoDTO();
                        np.setNombre((String) p.get("nombre"));
                        np.setCodigoBarras((String) p.get("codigo"));
                        np.setDescripcion((String) p.get("descripcion"));
                        np.setPrecio(new BigDecimal(p.get("precio").toString()));
                        np.setPrecioCompra(precioUnitario);
                        np.setStock(cantidad);
                        np.setEstado(true);
                        np.setCategoriaId((Integer) p.get("categoria_id"));
                        if (p.get("unidad_medida_id") != null) {
                            np.setUnidadMedidaId((Integer) p.get("unidad_medida_id"));
                        }
                        productoId = productoDAO.insert(np);
                    } else {
                        productoId = (Integer) p.get("producto_id");
                        productoDAO.aumentarStock(productoId, cantidad);
                        productoDAO.actualizarPrecioCompra(productoId, precioUnitario);
                    }

                    DetalleCompraDTO det = new DetalleCompraDTO();
                    det.setCompraId(compraId);
                    det.setProductoId(productoId);
                    det.setCantidad(cantidad);
                    det.setPrecioUnitario(precioUnitario);
                    det.setSubtotal(cantidad.multiply(precioUnitario));
                    detalleDAO.insert(det);
                }

                cn.commit();
                return compraId;
            } catch (Exception e) {
                cn.rollback();
                throw e instanceof ServiceException ? (ServiceException) e : new ServiceException("Error al registrar compra: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new ServiceException("Error de conexion: " + e.getMessage(), e);
        }
    }

    public boolean anular(Integer compraId) {
        CompraDTO compra = compraDAO.findById(compraId)
            .orElseThrow(() -> new NotFoundException("Compra no encontrada"));

        if (compra.getEstado() == EstadoCompra.ANULADO) {
            throw new ServiceException("Esta compra ya ha sido anulada");
        }

        try (Connection cn = ConexionBD.getConnection()) {
            cn.setAutoCommit(false);
            try {
                List<DetalleCompraDTO> detalles = detalleDAO.findByCompraId(compraId);
                for (DetalleCompraDTO d : detalles) {
                    Optional<ProductoDTO> p = productoDAO.findById(d.getProductoId());
                    if (p.isPresent()) {
                        BigDecimal nuevoStock = p.get().getStock().subtract(d.getCantidad());
                        if (nuevoStock.compareTo(BigDecimal.ZERO) < 0) {
                            throw new ServiceException("No se puede anular: stock insuficiente para revertir '" + p.get().getNombre() + "'");
                        }
                        productoDAO.aumentarStock(d.getProductoId(), d.getCantidad().negate());
                    }
                }
                compraDAO.updateEstado(compraId, EstadoCompra.ANULADO.getValor());
                cn.commit();
                return true;
            } catch (Exception e) {
                cn.rollback();
                throw e instanceof ServiceException ? (ServiceException) e : new ServiceException("Error al anular compra: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new ServiceException("Error de conexion: " + e.getMessage(), e);
        }
    }
}