package com.pos.dao.impl;

import com.pos.config.ConexionBD;
import com.pos.dao.ProductoDAO;
import com.pos.dto.CategoriaDTO;
import com.pos.dto.ProductoDTO;
import com.pos.dto.UnidadMedidaDTO;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC de ProductoDAO.
 */
public class ProductoDAOImpl implements ProductoDAO {

    private static final String SELECT_BASE =
        "SELECT p.id, p.nombre, p.codigo_barras, p.descripcion, p.precio, p.precio_compra, p.stock, " +
        "p.estado, p.categoria_id, p.unidad_medida_id, p.created_at, p.updated_at, " +
        "c.nombre AS cat_nombre, c.descripcion AS cat_desc, c.estado AS cat_estado, " +
        "um.nombre AS um_nombre, um.abreviatura AS um_abrev, um.permite_decimales AS um_pd " +
        "FROM productos p " +
        "LEFT JOIN categorias c ON p.categoria_id = c.id " +
        "LEFT JOIN unidades_medida um ON p.unidad_medida_id = um.id";

    @Override
    public Optional<ProductoDTO> findById(Integer id) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + " WHERE p.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar producto", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<ProductoDTO> findByCodigoBarras(String codigo) {
        if (codigo == null || codigo.isBlank()) return Optional.empty();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + " WHERE p.codigo_barras = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar producto por codigo", e);
        }
        return Optional.empty();
    }

    @Override
    public List<ProductoDTO> findAll(String texto, Integer categoriaId, Boolean estado, int limit, int offset) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (p.nombre LIKE ? OR p.codigo_barras LIKE ?) ");
            params.add("%" + texto + "%");
            params.add("%" + texto + "%");
        }
        if (categoriaId != null) {
            sql.append(" AND p.categoria_id = ? ");
            params.add(categoriaId);
        }
        if (estado != null) {
            sql.append(" AND p.estado = ? ");
            params.add(estado ? 1 : 0);
        }
        sql.append(" ORDER BY p.id DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        List<ProductoDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            for (Object p : params) ps.setObject(i++, p);
            ps.setInt(i++, offset);
            ps.setInt(i, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar productos", e);
        }
        return lista;
    }

    @Override
    public int countAll(String texto, Integer categoriaId, Boolean estado) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM productos p WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (p.nombre LIKE ? OR p.codigo_barras LIKE ?) ");
            params.add("%" + texto + "%");
            params.add("%" + texto + "%");
        }
        if (categoriaId != null) {
            sql.append(" AND p.categoria_id = ? ");
            params.add(categoriaId);
        }
        if (estado != null) {
            sql.append(" AND p.estado = ? ");
            params.add(estado ? 1 : 0);
        }
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            for (Object p : params) ps.setObject(i++, p);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar productos", e);
        }
        return 0;
    }

    @Override
    public List<ProductoDTO> findActivosConStock() {
        List<ProductoDTO> lista = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE p.estado = 1 AND p.stock > 0 ORDER BY p.nombre";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar productos activos con stock", e);
        }
        return lista;
    }

    @Override
    public List<ProductoDTO> findSinStock() {
        List<ProductoDTO> lista = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE p.stock <= 0 ORDER BY p.nombre";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar productos sin stock", e);
        }
        return lista;
    }

    @Override
    public List<ProductoDTO> findBajoStock(int limite) {
        List<ProductoDTO> lista = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE p.stock <= 10 ORDER BY p.stock ASC OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar productos con bajo stock", e);
        }
        return lista;
    }

    @Override
    public List<ProductoDTO> buscar(String termino, int limite) {
        List<ProductoDTO> lista = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE (p.nombre LIKE ? OR p.codigo_barras LIKE ? OR p.descripcion LIKE ?) " +
                     "AND p.estado = 1 AND p.stock > 0 ORDER BY p.nombre OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, "%" + termino + "%");
            ps.setString(2, "%" + termino + "%");
            ps.setString(3, "%" + termino + "%");
            ps.setInt(4, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar productos", e);
        }
        return lista;
    }

    @Override
    public Integer insert(ProductoDTO p) {
        String sql = "INSERT INTO productos (nombre, codigo_barras, descripcion, precio, precio_compra, stock, estado, categoria_id, unidad_medida_id, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, GETDATE(), GETDATE())";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getCodigoBarras());
            ps.setString(3, p.getDescripcion());
            ps.setBigDecimal(4, p.getPrecio());
            ps.setBigDecimal(5, p.getPrecioCompra() == null ? BigDecimal.ZERO : p.getPrecioCompra());
            ps.setBigDecimal(6, p.getStock() == null ? BigDecimal.ZERO : p.getStock());
            ps.setBoolean(7, p.getEstado() == null ? Boolean.TRUE : p.getEstado());
            ps.setInt(8, p.getCategoriaId());
            if (p.getUnidadMedidaId() == null) ps.setNull(9, Types.INTEGER);
            else ps.setInt(9, p.getUnidadMedidaId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar producto", e);
        }
        return null;
    }

    @Override
    public boolean update(ProductoDTO p) {
        String sql = "UPDATE productos SET nombre = ?, codigo_barras = ?, descripcion = ?, precio = ?, precio_compra = ?, " +
                     "estado = ?, categoria_id = ?, unidad_medida_id = ?, updated_at = GETDATE() WHERE id = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getCodigoBarras());
            ps.setString(3, p.getDescripcion());
            ps.setBigDecimal(4, p.getPrecio());
            ps.setBigDecimal(5, p.getPrecioCompra());
            ps.setBoolean(6, p.getEstado() == null ? Boolean.TRUE : p.getEstado());
            ps.setInt(7, p.getCategoriaId());
            if (p.getUnidadMedidaId() == null) ps.setNull(8, Types.INTEGER);
            else ps.setInt(8, p.getUnidadMedidaId());
            ps.setInt(9, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar producto", e);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM productos WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar producto", e);
        }
    }

    @Override
    public boolean reducirStock(Integer id, BigDecimal cantidad) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                 "UPDATE productos SET stock = stock - ?, updated_at = GETDATE() WHERE id = ? AND stock >= ?")) {
            ps.setBigDecimal(1, cantidad);
            ps.setInt(2, id);
            ps.setBigDecimal(3, cantidad);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al reducir stock", e);
        }
    }

    @Override
    public boolean aumentarStock(Integer id, BigDecimal cantidad) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                 "UPDATE productos SET stock = stock + ?, updated_at = GETDATE() WHERE id = ?")) {
            ps.setBigDecimal(1, cantidad);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al aumentar stock", e);
        }
    }

    @Override
    public boolean actualizarPrecioCompra(Integer id, BigDecimal precioCompra) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                 "UPDATE productos SET precio_compra = ?, updated_at = GETDATE() WHERE id = ?")) {
            ps.setBigDecimal(1, precioCompra);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar precio compra", e);
        }
    }

    @Override
    public boolean codigoBarrasExiste(String codigo, Integer excluirId) {
        if (codigo == null || codigo.isBlank()) return false;
        String sql = "SELECT COUNT(*) FROM productos WHERE codigo_barras = ? AND (? IS NULL OR id <> ?)";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (excluirId == null) { ps.setNull(2, Types.INTEGER); ps.setNull(3, Types.INTEGER); }
            else { ps.setInt(2, excluirId); ps.setInt(3, excluirId); }
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1) > 0; }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return false;
    }

    private ProductoDTO mapear(ResultSet rs) throws SQLException {
        ProductoDTO p = new ProductoDTO();
        p.setId(rs.getInt("id"));
        p.setNombre(rs.getString("nombre"));
        p.setCodigoBarras(rs.getString("codigo_barras"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecio(rs.getBigDecimal("precio"));
        p.setPrecioCompra(rs.getBigDecimal("precio_compra"));
        p.setStock(rs.getBigDecimal("stock"));
        p.setEstado(rs.getBoolean("estado"));
        p.setCategoriaId(rs.getInt("categoria_id"));
        int umId = rs.getInt("unidad_medida_id");
        if (!rs.wasNull()) p.setUnidadMedidaId(umId);
        Timestamp c = rs.getTimestamp("created_at");
        Timestamp u = rs.getTimestamp("updated_at");
        if (c != null) p.setCreatedAt(c.toLocalDateTime());
        if (u != null) p.setUpdatedAt(u.toLocalDateTime());

        // Categoria
        int catId = rs.getInt("categoria_id");
        if (!rs.wasNull()) {
            CategoriaDTO cat = new CategoriaDTO();
            cat.setId(catId);
            cat.setNombre(rs.getString("cat_nombre"));
            cat.setDescripcion(rs.getString("cat_desc"));
            cat.setEstado(rs.getBoolean("cat_estado"));
            p.setCategoria(cat);
        }
        // Unidad
        if (!rs.wasNull() && umId > 0) {
            UnidadMedidaDTO um = new UnidadMedidaDTO();
            um.setId(umId);
            um.setNombre(rs.getString("um_nombre"));
            um.setAbreviatura(rs.getString("um_abrev"));
            um.setPermiteDecimales(rs.getBoolean("um_pd"));
            p.setUnidadMedida(um);
        }
        return p;
    }
}