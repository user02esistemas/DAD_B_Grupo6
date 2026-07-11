<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Categorías" scope="request" />
<%@ include file="../layout/header.jsp" %>

<div class="flex flex-col sm:flex-row sm:items-center sm:justify-between mb-6 gap-3">
    <div>
        <h2 class="text-2xl font-bold text-gray-800">Gestión de Categorías</h2>
        <p class="text-sm text-gray-500">Administrar las categorías de productos</p>
    </div>
    <c:if test="${sessionScope.usuario.tienePermiso('categoria-crear')}">
        <button onclick="abrirModalCrear()" class="inline-flex items-center gap-2 px-4 py-2.5 bg-gradient-to-r from-blue-500 to-blue-600 text-white rounded-lg shadow hover:from-blue-600 hover:to-blue-700 transition">
            <i class="fas fa-plus"></i> Nueva categoría
        </button>
    </c:if>
</div>

<!-- Filtros -->
<div class="bg-white rounded-xl shadow p-4 mb-6">
    <form method="GET" action="${ctx}/crud" class="flex flex-col sm:flex-row gap-3">
        <input type="hidden" name="tipo" value="categoria">
        <input type="hidden" name="accion" value="listar">
        <input type="text" name="texto" value="${param.texto}" placeholder="Buscar por nombre o ID..."
               class="flex-1 px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent">
        <select name="estado" class="px-3 py-2 border border-gray-300 rounded-lg">
            <option value="">Todos los estados</option>
            <option value="1" ${param.estado == '1' ? 'selected' : ''}>Activos</option>
            <option value="0" ${param.estado == '0' ? 'selected' : ''}>Inactivos</option>
        </select>
        <button type="submit" class="px-4 py-2 bg-gray-700 text-white rounded-lg hover:bg-gray-800 transition">
            <i class="fas fa-search mr-1"></i> Filtrar
        </button>
    </form>
</div>

<!-- Tabla -->
<div class="bg-white rounded-xl shadow overflow-hidden">
    <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
                <tr>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">ID</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Nombre</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Descripción</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Estado</th>
                    <th class="px-4 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Acciones</th>
                </tr>
            </thead>
            <tbody class="divide-y divide-gray-200">
                <c:forEach var="c" items="${registros}">
                    <tr class="hover:bg-gray-50">
                        <td class="px-4 py-3 text-sm text-gray-700">${c.id}</td>
                        <td class="px-4 py-3 text-sm font-medium text-gray-900">${c.nombre}</td>
                        <td class="px-4 py-3 text-sm text-gray-600">${empty c.descripcion ? '—' : c.descripcion}</td>
                        <td class="px-4 py-3">
                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${c.estado ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'}">
                                ${c.estado ? 'Activo' : 'Inactivo'}
                            </span>
                        </td>
                        <td class="px-4 py-3 text-right">
                            <c:if test="${sessionScope.usuario.tienePermiso('categoria-editar')}">
                                <button onclick="editarCategoria(${c.id}, '${fn:escapeXml(c.nombre)}', '${fn:escapeXml(c.descripcion)}', ${c.estado})" class="text-blue-600 hover:text-blue-800 mr-3">
                                    <i class="fas fa-edit"></i>
                                </button>
                            </c:if>
                            <c:if test="${sessionScope.usuario.tienePermiso('categoria-eliminar')}">
                                <button onclick="eliminarCategoria(${c.id})" class="text-red-600 hover:text-red-800">
                                    <i class="fas fa-trash"></i>
                                </button>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty registros}">
                    <tr><td colspan="5" class="text-center py-8 text-gray-500">No hay categorías registradas</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<!-- Modal Crear/Editar -->
<div id="modalCategoria" class="fixed inset-0 bg-black/50 z-50 hidden items-center justify-center p-4">
    <div class="bg-white rounded-2xl shadow-2xl max-w-md w-full">
        <div class="px-6 py-4 border-b border-gray-200 flex items-center justify-between">
            <h3 id="modalTitulo" class="text-lg font-bold text-gray-800">Nueva categoría</h3>
            <button onclick="cerrarModal()" class="text-gray-400 hover:text-gray-600">
                <i class="fas fa-times"></i>
            </button>
        </div>
        <form id="formCategoria" method="POST" action="${ctx}/crud?tipo=categoria" class="p-6 space-y-4">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="accion" id="accionInput" value="guardar">
            <input type="hidden" name="id" id="idInput">
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Nombre *</label>
                <input type="text" name="nombre" id="nombreInput" required maxlength="255"
                       class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500">
            </div>
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Descripción</label>
                <textarea name="descripcion" id="descripcionInput" rows="3"
                          class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"></textarea>
            </div>
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Estado</label>
                <select name="estado" id="estadoInput" class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                    <option value="1">Activo</option>
                    <option value="0">Inactivo</option>
                </select>
            </div>
            <div class="flex justify-end gap-2 pt-2">
                <button type="button" onclick="cerrarModal()" class="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300">Cancelar</button>
                <button type="submit" class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700">Guardar</button>
            </div>
        </form>
    </div>
</div>

<script>
function abrirModalCrear() {
    document.getElementById('modalTitulo').textContent = 'Nueva categoría';
    document.getElementById('accionInput').value = 'guardar';
    document.getElementById('idInput').value = '';
    document.getElementById('nombreInput').value = '';
    document.getElementById('descripcionInput').value = '';
    document.getElementById('estadoInput').value = '1';
    document.getElementById('modalCategoria').classList.remove('hidden');
    document.getElementById('modalCategoria').classList.add('flex');
}
function cerrarModal() {
    document.getElementById('modalCategoria').classList.add('hidden');
    document.getElementById('modalCategoria').classList.remove('flex');
}
function editarCategoria(id, nombre, descripcion, estado) {
    document.getElementById('modalTitulo').textContent = 'Editar categoría';
    document.getElementById('accionInput').value = 'actualizar';
    document.getElementById('idInput').value = id;
    document.getElementById('nombreInput').value = nombre;
    document.getElementById('descripcionInput').value = descripcion || '';
    document.getElementById('estadoInput').value = estado ? '1' : '0';
    document.getElementById('modalCategoria').classList.remove('hidden');
    document.getElementById('modalCategoria').classList.add('flex');
}
function eliminarCategoria(id) {
    Swal.fire({
        title: '¿Eliminar categoría?',
        text: 'Esta acción no se puede deshacer',
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#dc2626',
        cancelButtonColor: '#6b7280',
        confirmButtonText: 'Sí, eliminar',
        cancelButtonText: 'Cancelar'
    }).then((r) => {
        if (r.isConfirmed) {
            const f = document.createElement('form');
            f.method = 'POST';
            f.action = '${ctx}/crud?tipo=categoria&accion=eliminar';
            const csrf = document.createElement('input');
            csrf.type = 'hidden'; csrf.name = 'csrfToken';
            csrf.value = '${sessionScope.csrfToken}';
            f.appendChild(csrf);
            const i = document.createElement('input');
            i.type = 'hidden'; i.name = 'id'; i.value = id;
            f.appendChild(i);
            document.body.appendChild(f); f.submit();
        }
    });
}
</script>

<%@ include file="../layout/footer.jsp" %>
