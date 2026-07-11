package com.pos.service;

import com.pos.dao.*;
import com.pos.dto.*;
import com.pos.exception.NotFoundException;
import com.pos.exception.ServiceException;
import com.pos.exception.ValidationException;

import java.util.List;
import java.util.Optional;

/**
 * Servicio de CRUDs simples: Categoria, Cliente, Proveedor, UnidadMedida.
 */
public class CatalogoService {

    private final CategoriaDAO categoriaDAO;
    private final ClienteDAO clienteDAO;
    private final ProveedorDAO proveedorDAO;
    private final TipoProveedorDAO tipoProveedorDAO;
    private final UnidadMedidaDAO unidadMedidaDAO;

    public CatalogoService() {
        this.categoriaDAO = DAOFactory.get(CategoriaDAO.class);
        this.clienteDAO = DAOFactory.get(ClienteDAO.class);
        this.proveedorDAO = DAOFactory.get(ProveedorDAO.class);
        this.tipoProveedorDAO = DAOFactory.get(TipoProveedorDAO.class);
        this.unidadMedidaDAO = DAOFactory.get(UnidadMedidaDAO.class);
    }

    // ================== CATEGORIAS ==================
    public List<CategoriaDTO> listarCategorias(String texto, Boolean estado, int pagina, int porPagina) {
        int offset = (pagina - 1) * porPagina;
        return categoriaDAO.findAll(texto, estado, porPagina, offset);
    }

    public int contarCategorias(String texto, Boolean estado) {
        return categoriaDAO.countAll(texto, estado);
    }

    public List<CategoriaDTO> categoriasActivas() {
        return categoriaDAO.findActivas();
    }

    public Integer crearCategoria(CategoriaDTO c) {
        validarCategoria(c, null);
        return categoriaDAO.insert(c);
    }

    public boolean actualizarCategoria(CategoriaDTO c) {
        validarCategoria(c, c.getId());
        return categoriaDAO.update(c);
    }

    public boolean eliminarCategoria(Integer id) {
        try {
            return categoriaDAO.delete(id);
        } catch (RuntimeException e) {
            throw new ServiceException("No se puede eliminar: tiene registros asociados");
        }
    }

    private void validarCategoria(CategoriaDTO c, Integer excluirId) {
        if (c.getNombre() == null || c.getNombre().isBlank()) {
            throw new ValidationException("El nombre es obligatorio");
        }
        if (categoriaDAO.existeNombre(c.getNombre().trim(), excluirId)) {
            throw new ValidationException("Ya existe una categoría con ese nombre");
        }
    }

    // ================== CLIENTES ==================
    public List<ClienteDTO> listarClientes(String texto, int pagina, int porPagina) {
        int offset = (pagina - 1) * porPagina;
        return clienteDAO.findAll(texto, porPagina, offset);
    }

    public int contarClientes(String texto) {
        return clienteDAO.countAll(texto);
    }

    public List<ClienteDTO> buscarClientes(String termino, int limite) {
        return clienteDAO.buscar(termino, limite);
    }

    public Integer crearCliente(ClienteDTO c) {
        validarCliente(c, null);
        return clienteDAO.insert(c);
    }

    public boolean actualizarCliente(ClienteDTO c) {
        validarCliente(c, c.getId());
        return clienteDAO.update(c);
    }

    public boolean eliminarCliente(Integer id) {
        if (clienteDAO.existeVentasPorCliente(id)) {
            throw new ServiceException("No se puede eliminar un cliente con ventas asociadas");
        }
        return clienteDAO.delete(id);
    }

    private void validarCliente(ClienteDTO c, Integer excluirId) {
        if (c.getNombre() == null || c.getNombre().isBlank()) {
            throw new ValidationException("El nombre es obligatorio");
        }
        com.pos.util.ValidationUtil.requireEmail(c.getEmail());
        if (c.getEmail() != null && clienteDAO.emailExiste(c.getEmail(), excluirId)) {
            throw new ValidationException("El correo electrónico ya existe");
        }
        if (c.getDocumento() != null && !c.getDocumento().isBlank()) {
            com.pos.util.ValidationUtil.requireDocumento(c.getDocumento());
            if (clienteDAO.documentoExiste(c.getDocumento(), excluirId)) {
                throw new ValidationException("El documento ya existe");
            }
        }
        if (c.getTelefono() != null && !c.getTelefono().isBlank()) {
            com.pos.util.ValidationUtil.requireTelefono(c.getTelefono());
            if (clienteDAO.telefonoExiste(c.getTelefono(), excluirId)) {
                throw new ValidationException("El teléfono ya existe");
            }
        }
    }

    // ================== PROVEEDORES ==================
    public List<ProveedorDTO> listarProveedores(String texto, Integer tipoProveedorId, int pagina, int porPagina) {
        int offset = (pagina - 1) * porPagina;
        return proveedorDAO.findAll(texto, tipoProveedorId, porPagina, offset);
    }

    public int contarProveedores(String texto, Integer tipoProveedorId) {
        return proveedorDAO.countAll(texto, tipoProveedorId);
    }

    public List<ProveedorDTO> buscarProveedores(String termino, int limite) {
        return proveedorDAO.buscar(termino, limite);
    }

    public List<TipoProveedorDTO> tiposProveedor() {
        return tipoProveedorDAO.findAll();
    }

    public Integer crearProveedor(ProveedorDTO p) {
        validarProveedor(p, null);
        return proveedorDAO.insert(p);
    }

    public boolean actualizarProveedor(ProveedorDTO p) {
        validarProveedor(p, p.getId());
        return proveedorDAO.update(p);
    }

    public boolean eliminarProveedor(Integer id) {
        if (proveedorDAO.countComprasPorProveedor(id) > 0) {
            throw new ServiceException("No se puede eliminar el proveedor porque tiene compras asociadas");
        }
        return proveedorDAO.delete(id);
    }

    private void validarProveedor(ProveedorDTO p, Integer excluirId) {
        if (p.getNombre() == null || p.getNombre().isBlank()) {
            throw new ValidationException("El nombre es obligatorio");
        }
        if (p.getRucDni() == null || p.getRucDni().isBlank()) {
            throw new ValidationException("El RUC/DNI es obligatorio");
        }
        if (p.getTipoProveedorId() == null) {
            throw new ValidationException("Debe seleccionar un tipo de proveedor");
        }
        if (proveedorDAO.rucDniExiste(p.getRucDni(), excluirId)) {
            throw new ValidationException("Ya existe un proveedor con ese RUC/DNI");
        }
    }

    // ================== UNIDADES DE MEDIDA ==================
    public List<UnidadMedidaDTO> listarUnidades(String texto, int pagina, int porPagina) {
        int offset = (pagina - 1) * porPagina;
        return unidadMedidaDAO.findAll(texto, porPagina, offset);
    }

    public int contarUnidades(String texto) {
        return unidadMedidaDAO.countAll(texto);
    }

    public Integer crearUnidad(UnidadMedidaDTO u) {
        validarUnidad(u, null);
        u.setAbreviatura(u.getAbreviatura() == null ? null : u.getAbreviatura().toLowerCase());
        return unidadMedidaDAO.insert(u);
    }

    public boolean actualizarUnidad(UnidadMedidaDTO u) {
        validarUnidad(u, u.getId());
        u.setAbreviatura(u.getAbreviatura() == null ? null : u.getAbreviatura().toLowerCase());
        return unidadMedidaDAO.update(u);
    }

    public boolean eliminarUnidad(Integer id) {
        if (unidadMedidaDAO.countProductosUsando(id) > 0) {
            throw new ServiceException("No se puede eliminar: hay productos usando esta unidad de medida");
        }
        return unidadMedidaDAO.delete(id);
    }

    private void validarUnidad(UnidadMedidaDTO u, Integer excluirId) {
        if (u.getNombre() == null || u.getNombre().isBlank()) {
            throw new ValidationException("El nombre de la unidad es obligatorio");
        }
        if (u.getAbreviatura() == null || u.getAbreviatura().isBlank()) {
            throw new ValidationException("La abreviatura es obligatoria");
        }
        if (unidadMedidaDAO.nombreExiste(u.getNombre(), excluirId)) {
            throw new ValidationException("Ya existe una unidad con ese nombre");
        }
        if (unidadMedidaDAO.abreviaturaExiste(u.getAbreviatura(), excluirId)) {
            throw new ValidationException("Ya existe una unidad con esa abreviatura");
        }
    }
}