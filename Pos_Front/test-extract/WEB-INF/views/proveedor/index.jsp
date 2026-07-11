<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Proveedores" scope="request" %>
<%@ include file="../layout/header.jsp" %>

<div class="flex flex-col sm:flex-row sm:items-center sm:justify-between mb-6 gap-3">
    <div>
        <h2 class="text-2xl font-bold text-gray-800">Gestión de Proveedores</h2>
        <p class="text-sm text-gray-500">Administrar los proveedores</p>
    </div>
    <c:if test="${sessionScope.usuario.tienePermiso('proveedor-crear')}">
        <button onclick="abrirModalCrear()" class="inline-flex items-center gap-2 px-4 py-2.5 bg-gradient-to-r from-blue-500 to-blue-600 text-white rounded-lg shadow hover:from-blue-600 hover:to-blue-700 transition">
            <i class="fas fa-plus"></i> Nuevo proveedor
        </button>
    </c:if>
</div>

<div class="bg-white rounded-xl shadow p-4 mb-6">
    <form method="GET" action="${ctx}/crud" class="flex flex-col sm:flex-row gap-3">
        <input type="hidden" name="tipo" value="proveedor">
        <input type="hidden" name="accion" value="listar">
        <input type="text" name="texto" value="${param.texto}" placeholder="Buscar por nombre, RUC o correo..."
               class="flex-1 px-3 py-2 border border-gray-300 rounded-lg">
        <select name="TipoProveedor_id" class="px-3 py-2 border border-gray-300 rounded-lg">
            <option value="">Todos los tipos</option>
            <c:forEach var="tp" items="${tipos_proveedor}">
                <option value="${tp.id}" ${param.TipoProveedor_id == tp.id.toString() ? 'selected' : ''}>${tp.name}</option>
            </c:forEach>
        </select>
        <button type="submit" class="px-4 py-2 bg-gray-700 text-white rounded-lg hover:bg-gray-800"><i class="fas fa-search mr-1"></i>Filtrar</button>
    </form>
</div>

<div class="bg-white rounded-xl shadow overflow-hidden">
    <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
                <tr>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">ID</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Nombre</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">RUC/DNI</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Tipo</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Teléfono</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Correo</th>
                    <th class="px-4 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Acciones</th>
                </tr>
            </thead>
            <tbody class="divide-y divide-gray-200">
                <c:forEach var="p" items="${registros}">
                    <tr class="hover:bg-gray-50">
                        <td class="px-4 py-3 text-sm">${p.id}</td>
                        <td class="px-4 py-3 text-sm font-medium text-gray-900">${p.nombre}</td>
                        <td class="px-4 py-3 text-sm text-gray-600">${p.rucDni}</td>
                        <td class="px-4 py-3 text-sm text-gray-600">${empty p.tipoProveedor ? '—' : p.tipoProveedor.name}</td>
                        <td class="px-4 py-3 text-sm text-gray-600">${empty p.telefono ? '—' : p.telefono}</td>
                        <td class="px-4 py-3 text-sm text-gray-600">${empty p.correo ? '—' : p.correo}</td>
                        <td class="px-4 py-3 text-right">
                            <c:if test="${sessionScope.usuario.tienePermiso('proveedor-editar')}">
                                <button onclick='editarProveedor(${p.id}, ${fn:toXml(p)})' class="text-blue-600 hover:text-blue-800 mr-3"><i class="fas fa-edit"></i></button>
                            </c:if>
                            <c:if test="${sessionScope.usuario.tienePermiso('proveedor-eliminar')}">
                                <button onclick="eliminarProveedor(${p.id})" class="text-red-600 hover:text-red-800"><i class="fas fa-trash"></i></button>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty registros}">
                    <tr><td colspan="7" class="text-center py-8 text-gray-500">No hay proveedores registrados</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<div id="modalProveedor" class="fixed inset-0 bg-black/50 z-50 hidden items-center justify-center p-4">
    <div class="bg-white rounded-2xl shadow-2xl max-w-lg w-full max-h-[90vh] overflow-y-auto">
        <div class="px-6 py-4 border-b border-gray-200 flex items-center justify-between sticky top-0 bg-white">
            <h3 id="modalTitulo" class="text-lg font-bold text-gray-800">Nuevo proveedor</h3>
            <button onclick="cerrarModal()" class="text-gray-400 hover:text-gray-600"><i class="fas fa-times"></i></button>
        </div>
        <form id="formProveedor" method="POST" action="${ctx}/crud?tipo=proveedor" class="p-6 space-y-4">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="accion" id="accionInput" value="guardar">
            <input type="hidden" name="id" id="idInput">
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Nombre *</label>
                <input type="text" name="nombre" id="nombreInput" required class="w-full px-3 py-2 border border-gray-300 rounded-lg">
            </div>
            <div class="grid grid-cols-2 gap-4">
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">RUC/DNI *</label>
                    <input type="text" name="ruc_dni" id="rucInput" required class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Tipo *</label>
                    <select name="TipoProveedor_id" id="tipoInput" required class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                        <option value="">Seleccione...</option>
                        <c:forEach var="tp" items="${tipos_proveedor}">
                            <option value="${tp.id}">${tp.name}</option>
                        </c:forEach>
                    </select>
                </div>
            </div>
            <div class="grid grid-cols-2 gap-4">
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Teléfono</label>
                    <input type="text" name="telefono" id="telefonoInput" class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Correo</label>
                    <input type="email" name="correo" id="correoInput" class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                </div>
            </div>
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Dirección</label>
                <input type="text" name="direccion" id="direccionInput" class="w-full px-3 py-2 border border-gray-300 rounded-lg">
            </div>
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Observaciones</label>
                <textarea name="observaciones" id="observacionesInput" rows="2" class="w-full px-3 py-2 border border-gray-300 rounded-lg"></textarea>
            </div>
            <div class="flex justify-end gap-2 pt-2">
                <button type="button" onclick="cerrarModal()" class="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg">Cancelar</button>
                <button type="submit" class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700">Guardar</button>
            </div>
        </form>
    </div>
</div>

<script>
function abrirModalCrear() {
    document.getElementById('modalTitulo').textContent = 'Nuevo proveedor';
    document.getElementById('accionInput').value = 'guardar';
    document.getElementById('idInput').value = '';
    ['nombre','ruc','tipo','telefono','correo','direccion','observaciones'].forEach(f => document.getElementById(f+'Input').value = '');
    document.getElementById('modalProveedor').classList.remove('hidden');
    document.getElementById('modalProveedor').classList.add('flex');
}
function cerrarModal() {
    document.getElementById('modalProveedor').classList.add('hidden');
    document.getElementById('modalProveedor').classList.remove('flex');
}
function editarProveedor(id, p) {
    document.getElementById('modalTitulo').textContent = 'Editar proveedor';
    document.getElementById('accionInput').value = 'actualizar';
    document.getElementById('idInput').value = id;
    document.getElementById('nombreInput').value = p.nombre || '';
    document.getElementById('rucInput').value = p.rucDni || '';
    document.getElementById('tipoInput').value = p.tipoProveedorId || '';
    document.getElementById('telefonoInput').value = p.telefono || '';
    document.getElementById('correoInput').value = p.correo || '';
    document.getElementById('direccionInput').value = p.direccion || '';
    document.getElementById('observacionesInput').value = p.observaciones || '';
    document.getElementById('modalProveedor').classList.remove('hidden');
    document.getElementById('modalProveedor').classList.add('flex');
}
function eliminarProveedor(id) {
    Swal.fire({title: '¿Eliminar proveedor?', icon: 'warning', showCancelButton: true,
        confirmButtonColor: '#dc2626', cancelButtonColor: '#6b7280',
        confirmButtonText: 'Sí, eliminar'}).then(r => {
        if (r.isConfirmed) {
            fetch('${ctx}/crud?tipo=proveedor&accion=eliminar', {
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
