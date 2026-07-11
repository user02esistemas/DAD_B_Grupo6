<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Proveedores" scope="request" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     GESTIÓN DE PROVEEDORES
     Migrado desde el diseño Laravel blade:
     - Cabecera con título destacado en color naranja/ámbar
     - Panel de filtros responsivos en ámbar suave
     - Tabla responsiva con bordes redondeados y tipografía estilizada
     - Modal de doble columna con inputs pulidos, focus-ring y overlays desenfocados
     ============================================================ --%>

<div class="bg-white p-6 rounded-2xl shadow-md mb-6 border border-gray-100 animate-fade-in">
    <!-- Título y botones -->
    <div class="flex flex-col gap-4 md:flex-row md:items-center md:justify-between mb-6">
        <div>
            <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
                <i class="fas fa-truck-loading text-amber-500"></i> Gest&oacute;n de Proveedores
            </h1>
            <p class="text-gray-500 text-sm mt-1">Administra los proveedores del negocio y sus datos de contacto</p>
        </div>
        <div class="flex flex-col sm:flex-row gap-3 w-full sm:w-auto">
            <c:if test="${sessionScope.usuario.tienePermiso('proveedor-crear')}">
                <button onclick="abrirModalCrear()"
                    class="w-full sm:w-auto flex items-center justify-center px-4 py-2.5 bg-gradient-to-r from-amber-500 to-amber-600 text-white rounded-lg hover:from-amber-600 hover:to-amber-700 transition shadow-sm font-medium">
                    <i class="fas fa-plus-circle mr-2"></i> Nuevo Proveedor
                </button>
            </c:if>
        </div>
    </div>

    <!-- Filtros -->
    <div class="bg-amber-50/50 p-4 rounded-xl mb-6 border border-amber-100">
        <form method="GET" action="${ctx}/crud" class="space-y-4">
            <input type="hidden" name="tipo" value="proveedor">
            <input type="hidden" name="accion" value="listar">
            <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-12 gap-4 items-end">
                <div class="sm:col-span-2 md:col-span-6">
                    <label class="block text-sm font-medium text-amber-800 mb-1">Buscar proveedor</label>
                    <div class="relative">
                        <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                            <i class="fas fa-search text-amber-400"></i>
                        </div>
                        <input type="text" name="texto" value="${fn:escapeXml(param.texto)}" placeholder="Buscar por nombre, RUC o correo..."
                            class="pl-10 w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 focus:border-transparent outline-none text-sm bg-white">
                    </div>
                </div>
                <div class="sm:col-span-2 md:col-span-3">
                    <label class="block text-sm font-medium text-amber-800 mb-1">Tipo de Proveedor</label>
                    <select name="TipoProveedor_id" class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 outline-none text-sm bg-white">
                        <option value="">Todos los tipos</option>
                        <c:forEach var="tp" items="${tipos_proveedor}">
                            <option value="${tp.id}" ${param.TipoProveedor_id == tp.id.toString() ? 'selected' : ''}>${tp.name}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="sm:col-span-2 md:col-span-3 flex gap-2">
                    <button type="submit"
                        class="flex-1 px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg transition font-medium text-sm shadow-sm flex items-center justify-center gap-1">
                        <i class="fas fa-filter"></i> Filtrar
                    </button>
                    <a href="${ctx}/crud?tipo=proveedor&accion=listar"
                        class="flex-1 px-4 py-2 bg-gray-200 hover:bg-gray-300 text-gray-700 rounded-lg transition font-medium text-sm shadow-sm text-center flex items-center justify-center gap-1">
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
                    <th class="px-6 py-3.5 text-left font-semibold">RUC/DNI</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Tipo</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Tel&eacute;fono</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Correo</th>
                    <th class="px-6 py-3.5 text-right font-semibold">Acciones</th>
                </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
                <c:forEach var="p" items="${registros}">
                    <tr class="hover:bg-gray-50/50 transition duration-150">
                        <td class="px-6 py-4 whitespace-nowrap font-medium text-gray-700">#${p.id}</td>
                        <td class="px-6 py-4 whitespace-nowrap font-bold text-gray-900">${p.nombre}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-600">${p.rucDni}</td>
                        <td class="px-6 py-4 whitespace-nowrap">
                            <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-blue-100 text-blue-800">
                                ${empty p.tipoProveedor ? 'Genérico' : p.tipoProveedor.name}
                            </span>
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-600">${empty p.telefono ? '—' : p.telefono}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-600">${empty p.correo ? '—' : p.correo}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-right text-sm">
                            <div class="flex justify-end gap-2">
                                <c:if test="${sessionScope.usuario.tienePermiso('proveedor-editar')}">
                                    <button onclick='editarProveedor(${p.id}, "${fn:escapeXml(p.nombre)}", "${fn:escapeXml(p.rucDni)}", "${fn:escapeXml(p.telefono)}", "${fn:escapeXml(p.direccion)}", "${fn:escapeXml(p.correo)}", "${fn:escapeXml(p.observaciones)}", ${p.tipoProveedorId})'
                                        class="text-blue-600 hover:text-blue-900 p-1.5 rounded-full hover:bg-blue-50 transition" title="Editar">
                                        <i class="fas fa-edit w-4 h-4"></i>
                                    </button>
                                </c:if>
                                <c:if test="${sessionScope.usuario.tienePermiso('proveedor-eliminar')}">
                                    <button onclick="eliminarProveedor(${p.id})"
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
                        <td colspan="7" class="px-6 py-12 text-center text-gray-500">
                            <div class="flex flex-col items-center justify-center">
                                <i class="fas fa-truck-slash text-4xl text-gray-300 mb-3"></i>
                                <p class="text-sm font-medium">No hay proveedores registrados</p>
                            </div>
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<!-- Modal Crear/Editar -->
<div id="modalProveedor" class="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 hidden items-center justify-center p-4">
    <div class="bg-white rounded-2xl shadow-2xl max-w-lg w-full overflow-hidden border border-gray-100 transform transition-all duration-300 max-h-[90vh] flex flex-col">
        <div class="px-6 py-4 border-b border-gray-200 flex items-center justify-between sticky top-0 bg-white z-10">
            <h3 id="modalTitulo" class="text-lg font-bold text-gray-800">Nuevo proveedor</h3>
            <button onclick="cerrarModal()" class="text-gray-400 hover:text-gray-600">
                <i class="fas fa-times text-lg"></i>
            </button>
        </div>
        <form id="formProveedor" method="POST" action="${ctx}/crud?tipo=proveedor" class="p-6 space-y-4 overflow-y-auto flex-1">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="accion" id="accionInput" value="guardar">
            <input type="hidden" name="id" id="idInput">
            
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Nombre *</label>
                <input type="text" name="nombre" id="nombreInput" required maxlength="255"
                       class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 focus:border-transparent outline-none">
            </div>
            
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">RUC/DNI *</label>
                    <input type="text" name="ruc_dni" id="rucInput" required maxlength="20"
                           class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 focus:border-transparent outline-none">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Tipo *</label>
                    <select name="TipoProveedor_id" id="tipoInput" required class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 outline-none bg-white">
                        <option value="">Seleccione...</option>
                        <c:forEach var="tp" items="${tipos_proveedor}">
                            <option value="${tp.id}">${tp.name}</option>
                        </c:forEach>
                    </select>
                </div>
            </div>
            
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Tel&eacute;fono</label>
                    <input type="text" name="telefono" id="telefonoInput" maxlength="20"
                           class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 focus:border-transparent outline-none">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Correo</label>
                    <input type="email" name="correo" id="correoInput" maxlength="255"
                           class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 focus:border-transparent outline-none">
                </div>
            </div>
            
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Direcci&oacute;n</label>
                <input type="text" name="direccion" id="direccionInput" maxlength="500"
                       class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 focus:border-transparent outline-none">
            </div>
            
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Observaciones</label>
                <textarea name="observaciones" id="observacionesInput" rows="2" maxlength="1000"
                          class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 focus:border-transparent outline-none"></textarea>
            </div>
            
            <div class="flex justify-end gap-3 pt-3 border-t border-gray-100 sticky bottom-0 bg-white">
                <button type="button" onclick="cerrarModal()" class="px-5 py-2 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition font-medium">Cancelar</button>
                <button type="submit" class="px-5 py-2 bg-amber-600 text-white rounded-lg hover:bg-amber-700 transition font-medium flex items-center gap-1">
                    <i class="fas fa-save"></i> Guardar
                </button>
            </div>
        </form>
    </div>
</div>

<script>
function abrirModalCrear() {
    document.getElementById('modalTitulo').textContent = 'Nuevo proveedor';
    document.getElementById('accionInput').value = 'guardar';
    document.getElementById('idInput').value = '';
    var fields = ['nombre','ruc','tipo','telefono','correo','direccion','observaciones'];
    for(var i=0; i<fields.length; i++) {
        var el = document.getElementById(fields[i]+'Input');
        if (el) el.value = '';
    }
    document.getElementById('modalProveedor').classList.remove('hidden');
    document.getElementById('modalProveedor').classList.add('flex');
}
function cerrarModal() {
    document.getElementById('modalProveedor').classList.add('hidden');
    document.getElementById('modalProveedor').classList.remove('flex');
}
function editarProveedor(id, nombre, rucDni, telefono, direccion, correo, observaciones, tipoProveedorId) {
    document.getElementById('modalTitulo').textContent = 'Editar proveedor';
    document.getElementById('accionInput').value = 'actualizar';
    document.getElementById('idInput').value = id;
    document.getElementById('nombreInput').value = nombre || '';
    document.getElementById('rucInput').value = rucDni || '';
    document.getElementById('tipoInput').value = tipoProveedorId || '';
    document.getElementById('telefonoInput').value = telefono || '';
    document.getElementById('correoInput').value = correo || '';
    document.getElementById('direccionInput').value = direccion || '';
    document.getElementById('observacionesInput').value = observaciones || '';
    document.getElementById('modalProveedor').classList.remove('hidden');
    document.getElementById('modalProveedor').classList.add('flex');
}
function eliminarProveedor(id) {
    Swal.fire({
        title: '¿Eliminar proveedor?',
        text: 'Esta acción no se puede deshacer',
        icon: 'warning', 
        showCancelButton: true,
        confirmButtonColor: '#dc2626', 
        cancelButtonColor: '#6b7280',
        confirmButtonText: 'Sí, eliminar',
        cancelButtonText: 'Cancelar'
    }).then(function(r) {
        if (r.isConfirmed) {
            fetch('${ctx}/crud?tipo=proveedor&accion=eliminar', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded', 'X-Requested-With': 'XMLHttpRequest'},
                body: 'csrfToken=${sessionScope.csrfToken}&id=' + id
            }).then(function(res) { return res.json(); }).then(function(j) {
                if (j.success) location.reload();
                else Swal.fire('Error', j.message, 'error');
            });
        }
    });
}
</script>

<%@ include file="../layout/footer.jsp" %>
