package com.pos.service;

import com.pos.dao.*;
import com.pos.dto.*;
import com.pos.exception.NotFoundException;
import com.pos.exception.ServiceException;
import com.pos.exception.ValidationException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Servicio de Productos.
 */
public class ProductoService {

    private final ProductoDAO productoDAO;

    public ProductoService() {
        this.productoDAO = DAOFactory.get(ProductoDAO.class);
    }

    public List<ProductoDTO> listar(String texto, Integer categoriaId, Boolean estado, int pagina, int porPagina) {
        int offset = (pagina - 1) * porPagina;
        return productoDAO.findAll(texto, categoriaId, estado, porPagina, offset);
    }

    public int contar(String texto, Integer categoriaId, Boolean estado) {
        return productoDAO.countAll(texto, categoriaId, estado);
    }

    public Optional<ProductoDTO> findById(Integer id) {
        return productoDAO.findById(id);
    }

    public Optional<ProductoDTO> findByCodigoBarras(String codigo) {
        return productoDAO.findByCodigoBarras(codigo);
    }

    public List<ProductoDTO> buscar(String termino, int limite) {
        return productoDAO.buscar(termino, limite);
    }

    public List<ProductoDTO> buscarParaPOS(String codigo, String termino) {
        if (codigo != null && !codigo.isBlank()) {
            Optional<ProductoDTO> opt = productoDAO.findByCodigoBarras(codigo);
            return opt.map(List::of).orElseGet(List::of);
        }
        if (termino == null || termino.length() < 2) {
            throw new ValidationException("Término de búsqueda debe tener al menos 2 caracteres");
        }
        return productoDAO.buscar(termino, 10);
    }

    public Integer crear(ProductoDTO p) {
        validarProducto(p, null);
        return productoDAO.insert(p);
    }

    public boolean actualizar(ProductoDTO p) {
        validarProducto(p, p.getId());
        return productoDAO.update(p);
    }

    public boolean eliminar(Integer id) {
        try {
            return productoDAO.delete(id);
        } catch (RuntimeException e) {
            if (e.getCause() instanceof java.sql.SQLException) {
                throw new ServiceException("No se puede eliminar el producto porque tiene registros asociados");
            }
            throw e;
        }
    }

    public List<ProductoDTO> sinStock() {
        return productoDAO.findSinStock();
    }

    public List<ProductoDTO> bajoStock(int limite) {
        return productoDAO.findBajoStock(limite);
    }

    private void validarProducto(ProductoDTO p, Integer excluirId) {
        if (p.getNombre() == null || p.getNombre().isBlank()) {
            throw new ValidationException("El nombre es obligatorio");
        }
        if (p.getPrecio() == null || p.getPrecio().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("El precio es obligatorio");
        }
        if (p.getCategoriaId() == null) {
            throw new ValidationException("La categoría es obligatoria");
        }
        if (p.getCodigoBarras() != null && !p.getCodigoBarras().isBlank()
                && productoDAO.codigoBarrasExiste(p.getCodigoBarras(), excluirId)) {
            throw new ValidationException("El código de barras ya existe");
        }
    }
}