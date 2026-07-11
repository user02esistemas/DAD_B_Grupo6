<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Unidades de Medida" scope="request" />
<%@ include file="../layout/header.jsp" %>

<div class="flex flex-col sm:flex-row sm:items-center sm:justify-between mb-6 gap-3">
    <div>
        <h2 class="text-2xl font-bold text-gray-800">Unidades de Medida</h2>
        <p class="text-sm text-gray-500">Gestionar unidades (kg, und, lt, etc.)</p>
    </div>
    <c:if test="${sessionScope.usuario.tienePermiso('producto-crear')}">
        <button onclick="abrirModalCrear()" class="inline-flex items-center gap-2 px-4 py-2.5 bg-gradient-to-r from-blue-500 to-blue-600 text-white rounded-lg shadow">
            <i class="fas fa-plus"></i> Nueva unidad
        </button>
    </c:if>
</div>

<div class="bg-white rounded-xl shadow p-4 mb-6">
    <form method="GET" action="${ctx}/crud" class="flex gap-3">
        <input type="hidden" name="tipo" value="unidad">
        <input type="hidden" name="accion" value="listar">
        <input type="text" name="texto" value="${param.texto}" placeholder="Buscar..."
               class="flex-1 px-3 py-2 border border-gray-300 rounded-lg">
        <button type="submit" class="px-4 py-2 bg-gray-700 text-white rounded-lg"><i class="fas fa-search"></i></button>
    </form>
</div>

<div class="bg-white rounded-xl shadow overflow-hidden">
    <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
                <tr>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">ID</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Nombre</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Abreviatura</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Permite decimales</th>
                    <th class="px-4 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Acciones</th>
                </tr>
            </thead>
            <tbody class="divide-y divide-gray-200">
                <c:forEach var="u" items="${unidades}">
                    <tr class="hover:bg-gray-50">
                        <td class="px-4 py-3 text-sm">${u.id}</td>
                        <td class="px-4 py-3 text-sm font-medium">${u.nombre}</td>
                        <td class="px-4 py-3 text-sm text-gray-600">${u.abreviatura}</td>
                        <td class="px-4 py-3 text-sm">
                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${u.permiteDecimales ? 'bg-blue-100 text-blue-800' : 'bg-gray-100 text-gray-800'}">
                                ${u.permiteDecimales ? 'Sí' : 'No'}
                            </span>
                        </td>
                        <td class="px-4 py-3 text-right">
                            <c:if test="${sessionScope.usuario.tienePermiso('producto-editar')}">
                                <button onclick='editarUnidad(${u.id}, ${fn:toXml(u)})' class="text-blue-600 hover:text-blue-800 mr-3"><i class="fas fa-edit"></i></button>
                            </c:if>
                            <c:if test="${sessionScope.usuario.tienePermiso('producto-eliminar')}">
                                <button onclick="eliminarUnidad(${u.id})" class="text-red-600 hover:text-red-800"><i class="fas fa-trash"></i></button>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty unidades}">
                    <tr><td colspan="5" class="text-center py-8 text-gray-500">No hay unidades registradas</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<div id="modalUnidad" class="fixed inset-0 bg-black/50 z-50 hidden items-center justify-center p-4">
    <div class="bg-white rounded-2xl shadow-2xl max-w-md w-full">
        <div class="px-6 py-4 border-b border-gray-200 flex items-center justify-between">
            <h3 id="modalTitulo" class="text-lg font-bold text-gray-800">Nueva unidad</h3>
            <button onclick="cerrarModal()" class="text-gray-400 hover:text-gray-600"><i class="fas fa-times"></i></button>
        </div>
        <form id="formUnidad" method="POST" action="${ctx}/crud?tipo=unidad" class="p-6 space-y-4">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="accion" id="accionInput" value="guardar">
            <input type="hidden" name="id" id="idInput">
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Nombre *</label>
                <input type="text" name="nombre" id="nombreInput" required maxlength="50" class="w-full px-3 py-2 border border-gray-300 rounded-lg">
            </div>
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Abreviatura *</label>
                <input type="text" name="abreviatura" id="abreviaturaInput" required maxlength="10" class="w-full px-3 py-2 border border-gray-300 rounded-lg">
            </div>
            <div class="flex items-center gap-2">
                <input type="checkbox" name="permite_decimales" id="decimalesInput" value="1" class="w-4 h-4">
                <label class="text-sm text-gray-700">Permite cantidades decimales (peso, volumen)</label>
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
    document.getElementById('modalTitulo').textContent = 'Nueva unidad';
    document.getElementById('accionInput').value = 'guardar';
    document.getElementById('idInput').value = '';
    document.getElementById('nombreInput').value = '';
    document.getElementById('abreviaturaInput').value = '';
    document.getElementById('decimalesInput').checked = false;
    document.getElementById('modalUnidad').classList.remove('hidden');
    document.getElementById('modalUnidad').classList.add('flex');
}
function cerrarModal() {
    document.getElementById('modalUnidad').classList.add('hidden');
    document.getElementById('modalUnidad').classList.remove('flex');
}
function editarUnidad(id, u) {
    document.getElementById('modalTitulo').textContent = 'Editar unidad';
    document.getElementById('accionInput').value = 'actualizar';
    document.getElementById('idInput').value = id;
    document.getElementById('nombreInput').value = u.nombre || '';
    document.getElementById('abreviaturaInput').value = u.abreviatura || '';
    document.getElementById('decimalesInput').checked = u.permiteDecimales === true;
    document.getElementById('modalUnidad').classList.remove('hidden');
    document.getElementById('modalUnidad').classList.add('flex');
}
function eliminarUnidad(id) {
    Swal.fire({title: '¿Eliminar unidad?', icon: 'warning', showCancelButton: true,
        confirmButtonColor: '#dc2626', cancelButtonColor: '#6b7280',
        confirmButtonText: 'Sí, eliminar'}).then(r => {
        if (r.isConfirmed) {
            fetch('${ctx}/crud?tipo=unidad&accion=eliminar', {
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
