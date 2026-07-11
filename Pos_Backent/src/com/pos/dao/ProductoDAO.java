package com.pos.dao;

import com.pos.dto.ProductoDTO;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * DAO de Producto.
 */
public interface ProductoDAO {

    Optional<ProductoDTO> findById(Integer id);

    Optional<ProductoDTO> findByCodigoBarras(String codigo);

    List<ProductoDTO> findAll(String texto, Integer categoriaId, Boolean estado, int limit, int offset);

    int countAll(String texto, Integer categoriaId, Boolean estado);

    List<ProductoDTO> findActivosConStock();

    List<ProductoDTO> findSinStock();

    List<ProductoDTO> findBajoStock(int limite);

    List<ProductoDTO> buscar(String termino, int limite);

    Integer insert(ProductoDTO p);

    boolean update(ProductoDTO p);

    boolean delete(Integer id);

    boolean reducirStock(Integer id, BigDecimal cantidad);

    boolean aumentarStock(Integer id, BigDecimal cantidad);

    boolean actualizarPrecioCompra(Integer id, BigDecimal precioCompra);

    boolean codigoBarrasExiste(String codigo, Integer excluirId);
}