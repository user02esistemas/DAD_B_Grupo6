<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Categorías" scope="request" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     GESTIÓN DE CATEGORÍAS
     Migrado desde el diseño Laravel blade:
     - Cabecera con título destacado y accesos
     - Formulario de filtros estilizado en verde suave
     - Tabla responsiva con bordes redondeados y badges de estado
     - Modal de creación/edición con diseño premium y focus-ring
     ============================================================ --%>

<div class="bg-white p-6 rounded-2xl shadow-md mb-6 border border-gray-100 animate-fade-in">
    <!-- Título y botones -->
    <div class="flex flex-col gap-4 md:flex-row md:items-center md:justify-between mb-6">
        <div>
            <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
                <i class="fas fa-tags text-blue-500"></i> Gestión de Categorías
            </h1>
            <p class="text-gray-500 text-sm mt-1">Administra las categorías de productos del sistema</p>
        </div>
        <div class="flex flex-col sm:flex-row gap-3 w-full sm:w-auto">
            <c:if test="${sessionScope.usuario.tienePermiso('categoria-crear')}">
                <button onclick="abrirModalCrear()"
                    class="w-full sm:w-auto flex items-center justify-center px-4 py-2.5 bg-gradient-to-r from-blue-500 to-blue-600 text-white rounded-lg hover:from-blue-600 hover:to-blue-700 transition shadow-sm font-medium">
                    <i class="fas fa-plus-circle mr-2"></i> Nueva Categoría
                </button>
            </c:if>
            <a href="${ctx}/productos?accion=listar"
                class="w-full sm:w-auto flex items-center justify-center px-4 py-2.5 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded-lg transition font-medium">
                <i class="fas fa-boxes mr-2"></i> Ir a Productos
            </a>
        </div>
    </div>

    <!-- Filtros -->
    <div class="bg-blue-50/50 p-4 rounded-xl mb-6 border border-blue-100">
        <form method="GET" action="${ctx}/crud" class="space-y-4">
            <input type="hidden" name="tipo" value="categoria">
            <input type="hidden" name="accion" value="listar">
            <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-4 gap-4 items-end">
                <div class="md:col-span-2">
                    <label class="block text-sm font-medium text-gray-700 mb-1">Buscar categoría</label>
                    <div class="relative">
                        <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                            <i class="fas fa-search text-gray-400"></i>
                        </div>
                        <input type="text" name="texto" value="${fn:escapeXml(param.texto)}" placeholder="Buscar por nombre o ID..."
                            class="pl-10 w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none text-sm">
                    </div>
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Estado</label>
                    <select name="estado" class="w-full px-3 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none text-sm bg-white">
                        <option value="">Todos los estados</option>
                        <option value="1" ${param.estado == '1' ? 'selected' : ''}>Activo</option>
                        <option value="0" ${param.estado == '0' ? 'selected' : ''}>Inactivo</option>
                    </select>
                </div>
                <div class="flex gap-2">
                    <button type="submit"
                        class="flex-1 px-4 py-2.5 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition font-medium text-sm shadow-sm flex items-center justify-center gap-1">
                        <i class="fas fa-filter"></i> Filtrar
                    </button>
                    <a href="${ctx}/crud?tipo=categoria&accion=listar"
                        class="flex-1 px-4 py-2.5 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 transition font-medium text-sm shadow-sm text-center flex items-center justify-center gap-1">
                        <i class="fas fa-sync-alt"></i> Limpiar
                    </a>
                </div>
            </div>
        </form>
    </div>

    <!-- Tabla -->
    <div class="overflow-x-auto rounded-xl border border-gray-200 shadow-sm">
        <table class="min-w-full divide-y divide-gray-200 text-sm">
            <thead class="bg-gray-50 text-xs text-gray-500 uppercase tracking-wider">
                <tr>
                    <th class="px-6 py-3.5 text-left font-semibold">ID</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Nombre</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Descripción</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Estado</th>
                    <th class="px-6 py-3.5 text-right font-semibold">Acciones</th>
                </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
                <c:forEach var="c" items="${registros}">
                    <tr class="hover:bg-gray-50/50 transition duration-150">
                        <td class="px-6 py-4 whitespace-nowrap font-medium text-gray-900">#${c.id}</td>
                        <td class="px-6 py-4 whitespace-nowrap font-semibold text-gray-900">${c.nombre}</td>
                        <td class="px-6 py-4 text-gray-500 max-w-xs truncate" title="${c.descripcion}">
                            ${empty c.descripcion ? '—' : c.descripcion}
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap">
                            <c:choose>
                                <c:when test="${c.estado}">
                                    <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-green-100 text-green-800">
                                        <i class="fas fa-check-circle mr-1 mt-0.5"></i> Activo
                                    </span>
                                </c:when>
                                <c:otherwise>
                                    <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-red-100 text-red-800">
                                        <i class="fas fa-times-circle mr-1 mt-0.5"></i> Inactivo
                                    </span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-right text-sm">
                            <div class="flex justify-end gap-2">
                                <c:if test="${sessionScope.usuario.tienePermiso('categoria-editar')}">
                                    <button onclick="editarCategoria(${c.id}, '${fn:escapeXml(c.nombre)}', '${fn:escapeXml(c.descripcion)}', ${c.estado})"
                                        class="text-blue-600 hover:text-blue-900 p-1.5 rounded-full hover:bg-blue-50 transition" title="Editar">
                                        <i class="fas fa-edit w-4 h-4"></i>
                                    </button>
                                </c:if>
                                <c:if test="${sessionScope.usuario.tienePermiso('categoria-eliminar')}">
                                    <button onclick="eliminarCategoria(${c.id})"
                                        class="text-red-600 hover:text-red-900 p-1.5 rounded-full hover:bg-red-50 transition" title="Eliminar">
                                        <i class="fas fa-trash w-4 h-4"></i>
                                    </button>
                                </c:if>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty registros}">
                    <tr>
                        <td colspan="5" class="px-6 py-12 text-center text-gray-500">
                            <div class="flex flex-col items-center justify-center">
                                <i class="fas fa-folder-open text-4xl text-gray-300 mb-3"></i>
                                <p class="text-sm font-medium">No hay categorías registradas</p>
                            </div>
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<!-- Modal Crear/Editar -->
<div id="modalCategoria" class="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 hidden items-center justify-center p-4">
    <div class="bg-white rounded-2xl shadow-2xl max-w-md w-full overflow-hidden border border-gray-100 transform transition-all duration-300">
        <div class="px-6 py-4 border-b border-gray-200 flex items-center justify-between">
            <h3 id="modalTitulo" class="text-lg font-bold text-gray-800">Nueva categoría</h3>
            <button onclick="cerrarModal()" class="text-gray-400 hover:text-gray-600">
                <i class="fas fa-times text-lg"></i>
            </button>
        </div>
        <form id="formCategoria" method="POST" action="${ctx}/crud?tipo=categoria" class="p-6 space-y-5">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="accion" id="accionInput" value="guardar">
            <input type="hidden" name="id" id="idInput">
            
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Nombre *</label>
                <input type="text" name="nombre" id="nombreInput" required maxlength="255"
                       class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none">
            </div>
            
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Descripción</label>
                <textarea name="descripcion" id="descripcionInput" rows="3"
                          class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none"></textarea>
            </div>
            
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Estado</label>
                <select name="estado" id="estadoInput" class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none">
                    <option value="1">Activo</option>
                    <option value="0">Inactivo</option>
                </select>
            </div>
            
            <div class="flex justify-end gap-3 pt-3 border-t border-gray-100">
                <button type="button" onclick="cerrarModal()" class="px-5 py-2 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition font-medium">Cancelar</button>
                <button type="submit" class="px-5 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition font-medium flex items-center gap-1">
                    <i class="fas fa-save"></i> Guardar
                </button>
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
            var f = document.createElement('form');
            f.method = 'POST';
            f.action = '${ctx}/crud?tipo=categoria&accion=eliminar';
            
            var csrf = document.createElement('input');
            csrf.type = 'hidden'; 
            csrf.name = 'csrfToken';
            csrf.value = '${sessionScope.csrfToken}';
            f.appendChild(csrf);
            
            var i = document.createElement('input');
            i.type = 'hidden'; 
            i.name = 'id'; 
            i.value = id;
            f.appendChild(i);
            
            document.body.appendChild(f); 
            f.submit();
        }
    });
}
</script>

<%@ include file="../layout/footer.jsp" %>
