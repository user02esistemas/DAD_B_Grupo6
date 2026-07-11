<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Productos" scope="request" />
<%@ include file="../layout/header.jsp" %>

<div class="flex flex-col sm:flex-row sm:items-center sm:justify-between mb-6 gap-3">
    <div>
        <h2 class="text-2xl font-bold text-gray-800">Gestión de Productos</h2>
        <p class="text-sm text-gray-500">Inventario de productos</p>
    </div>
    <c:if test="${sessionScope.usuario.tienePermiso('producto-crear')}">
        <button onclick="abrirModalCrear()" class="inline-flex items-center gap-2 px-4 py-2.5 bg-gradient-to-r from-blue-500 to-blue-600 text-white rounded-lg shadow">
            <i class="fas fa-plus"></i> Nuevo producto
        </button>
    </c:if>
</div>

<div class="bg-white rounded-xl shadow p-4 mb-6">
    <form method="GET" action="${ctx}/productos" class="flex flex-col sm:flex-row gap-3">
        <input type="hidden" name="accion" value="listar">
        <input type="text" name="texto" value="${param.texto}" placeholder="Buscar por nombre o código..."
               class="flex-1 px-3 py-2 border border-gray-300 rounded-lg">
        <select name="categoria_id" class="px-3 py-2 border border-gray-300 rounded-lg">
            <option value="">Todas las categorías</option>
            <c:forEach var="cat" items="${categorias}">
                <option value="${cat.id}" ${param.categoria_id == cat.id.toString() ? 'selected' : ''}>${cat.nombre}</option>
            </c:forEach>
        </select>
        <select name="estado" class="px-3 py-2 border border-gray-300 rounded-lg">
            <option value="">Todos</option>
            <option value="1" ${param.estado == '1' ? 'selected' : ''}>Activos</option>
            <option value="0" ${param.estado == '0' ? 'selected' : ''}>Inactivos</option>
        </select>
        <button type="submit" class="px-4 py-2 bg-gray-700 text-white rounded-lg"><i class="fas fa-search"></i></button>
    </form>
</div>

<div class="bg-white rounded-xl shadow overflow-hidden">
    <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
                <tr>
                    <th class="px-3 py-3 text-left text-xs font-semibold text-gray-500 uppercase">ID</th>
                    <th class="px-3 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Nombre</th>
                    <th class="px-3 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Código</th>
                    <th class="px-3 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Categoría</th>
                    <th class="px-3 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Precio</th>
                    <th class="px-3 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Stock</th>
                    <th class="px-3 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Estado</th>
                    <th class="px-3 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Acciones</th>
                </tr>
            </thead>
            <tbody class="divide-y divide-gray-200">
                <c:forEach var="p" items="${registros}">
                    <tr class="hover:bg-gray-50">
                        <td class="px-3 py-3 text-sm">${p.id}</td>
                        <td class="px-3 py-3 text-sm font-medium text-gray-900">${p.nombre}</td>
                        <td class="px-3 py-3 text-sm text-gray-600">${empty p.codigoBarras ? '—' : p.codigoBarras}</td>
                        <td class="px-3 py-3 text-sm text-gray-600">${empty p.categoria ? '—' : p.categoria.nombre}</td>
                        <td class="px-3 py-3 text-sm font-medium text-green-700">S/ ${p.precio}</td>
                        <td class="px-3 py-3 text-sm">
                            <span class="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium ${p.stock <= 10 ? 'bg-red-100 text-red-800' : 'bg-green-100 text-green-800'}">
                                ${p.stock} ${empty p.unidadMedida ? 'und' : p.unidadMedida.abreviatura}
                            </span>
                        </td>
                        <td class="px-3 py-3">
                            <span class="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium ${p.estado ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'}">
                                ${p.estado ? 'Activo' : 'Inactivo'}
                            </span>
                        </td>
                        <td class="px-3 py-3 text-right">
                            <c:if test="${sessionScope.usuario.tienePermiso('producto-editar')}">
                                <button onclick='editarProducto(${p.id})' class="text-blue-600 hover:text-blue-800 mr-3"><i class="fas fa-edit"></i></button>
                            </c:if>
                            <c:if test="${sessionScope.usuario.tienePermiso('producto-eliminar')}">
                                <button onclick="eliminarProducto(${p.id})" class="text-red-600 hover:text-red-800"><i class="fas fa-trash"></i></button>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty registros}">
                    <tr><td colspan="8" class="text-center py-8 text-gray-500">No hay productos</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<div id="modalProducto" class="fixed inset-0 bg-black/50 z-50 hidden items-center justify-center p-4">
    <div class="bg-white rounded-2xl shadow-2xl max-w-2xl w-full max-h-[90vh] overflow-y-auto">
        <div class="px-6 py-4 border-b border-gray-200 flex items-center justify-between sticky top-0 bg-white">
            <h3 id="modalTitulo" class="text-lg font-bold text-gray-800">Nuevo producto</h3>
            <button onclick="cerrarModal()" class="text-gray-400 hover:text-gray-600"><i class="fas fa-times"></i></button>
        </div>
        <form id="formProducto" method="POST" action="${ctx}/productos" class="p-6 space-y-4">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="accion" id="accionInput" value="guardar">
            <input type="hidden" name="id" id="idInput">
            <div class="grid grid-cols-2 gap-4">
                <div class="col-span-2">
                    <label class="block text-sm font-medium text-gray-700 mb-1">Nombre *</label>
                    <input type="text" name="nombre" id="nombreInput" required class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Código de barras</label>
                    <input type="text" name="codigo_barras" id="codigoInput" class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Categoría *</label>
                    <select name="categoria_id" id="categoriaInput" required class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                        <option value="">Seleccione...</option>
                        <c:forEach var="cat" items="${categorias}">
                            <option value="${cat.id}">${cat.nombre}</option>
                        </c:forEach>
                    </select>
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Unidad de medida</label>
                    <select name="unidad_medida_id" id="unidadInput" class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                        <option value="">Sin unidad</option>
                        <c:forEach var="u" items="${unidadesMedida}">
                            <option value="${u.id}">${u.nombre} (${u.abreviatura})</option>
                        </c:forEach>
                    </select>
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Precio venta *</label>
                    <input type="number" step="0.01" min="0" name="precio" id="precioInput" required class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Precio compra</label>
                    <input type="number" step="0.01" min="0" name="precio_compra" id="precioCInput" value="0" class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Estado</label>
                    <select name="estado" id="estadoInput" class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                        <option value="1">Activo</option>
                        <option value="0">Inactivo</option>
                    </select>
                </div>
            </div>
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Descripción</label>
                <textarea name="descripcion" id="descripcionInput" rows="2" class="w-full px-3 py-2 border border-gray-300 rounded-lg"></textarea>
            </div>
            <div class="flex justify-end gap-2 pt-2">
                <button type="button" onclick="cerrarModal()" class="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg">Cancelar</button>
                <button type="submit" class="px-4 py-2 bg-blue-600 text-white rounded-lg">Guardar</button>
            </div>
        </form>
    </div>
</div>

<script>
function abrirModalCrear() {
    document.getElementById('modalTitulo').textContent = 'Nuevo producto';
    document.getElementById('accionInput').value = 'guardar';
    ['id','nombre','codigo','categoria','unidad','precio','precioC','estado','descripcion'].forEach(f => {
        const el = document.getElementById(f+'Input');
        if (el) el.value = (f === 'estado') ? '1' : '';
    });
    document.getElementById('modalProducto').classList.remove('hidden');
    document.getElementById('modalProducto').classList.add('flex');
}
function cerrarModal() {
    document.getElementById('modalProducto').classList.add('hidden');
    document.getElementById('modalProducto').classList.remove('flex');
}
function editarProducto(id) {
    fetch('${ctx}/productos?accion=api_editar&id=' + id, {credentials: 'same-origin'})
        .then(r => r.text().then(t => ({status: r.status, text: t})))
        .then(r => {
            if (!r.text) {
                Swal.fire('Error', 'Respuesta vacia del servidor (status ' + r.status + ')', 'error');
                return;
            }
            let j;
            try { j = JSON.parse(r.text); }
            catch (e) {
                Swal.fire('Error', 'JSON invalido: ' + r.text.substring(0, 200), 'error');
                return;
            }
            if (!j.success) return Swal.fire('Error', j.message, 'error');
            const p = j.data;
            document.getElementById('modalTitulo').textContent = 'Editar producto';
            document.getElementById('accionInput').value = 'actualizar';
            document.getElementById('idInput').value = p.id;
            document.getElementById('nombreInput').value = p.nombre || '';
            document.getElementById('codigoInput').value = p.codigoBarras || '';
            document.getElementById('categoriaInput').value = p.categoriaId || '';
            document.getElementById('unidadInput').value = p.unidadMedidaId || '';
            document.getElementById('precioInput').value = p.precio || '';
            document.getElementById('precioCInput').value = p.precioCompra || 0;
            document.getElementById('estadoInput').value = p.estado ? '1' : '0';
            document.getElementById('descripcionInput').value = p.descripcion || '';
            document.getElementById('modalProducto').classList.remove('hidden');
            document.getElementById('modalProducto').classList.add('flex');
        }).catch(err => Swal.fire('Error', 'Fetch fallo: ' + err.message, 'error'));
}
function eliminarProducto(id) {
    Swal.fire({title: '¿Eliminar producto?', icon: 'warning', showCancelButton: true,
        confirmButtonColor: '#dc2626', cancelButtonColor: '#6b7280',
        confirmButtonText: 'Sí, eliminar'}).then(r => {
        if (r.isConfirmed) {
            fetch('${ctx}/productos?accion=eliminar', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded', 'X-Requested-With': 'XMLHttpRequest'},
                body: 'csrfToken=${sessionScope.csrfToken}&id=' + id
            }).then(r => r.json()).then(j => {
                if (j.success) location.reload();
                else Swal.fire('Error', j.message, 'error');
            });
        }
    });
}
</script>

<%@ include file="../layout/footer.jsp" %>
