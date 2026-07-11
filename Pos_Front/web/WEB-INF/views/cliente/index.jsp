<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Clientes" scope="request" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     GESTIÓN DE CLIENTES
     Migrado desde el diseño Laravel blade:
     - Cabecera con título destacado e icono de Clientes
     - Filtros de búsqueda responsivos
     - Tabla responsiva con bordes redondeados y tipografía estilizada
     - Modal de creación/edición con diseño de doble columna e inputs pulidos
     ============================================================ --%>

<div class="bg-white p-6 rounded-2xl shadow-md mb-6 border border-gray-100 animate-fade-in">
    <!-- Título y botones -->
    <div class="flex flex-col gap-4 md:flex-row md:items-center md:justify-between mb-6">
        <div>
            <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
                <i class="fas fa-users text-indigo-500"></i> Gestión de Clientes
            </h1>
            <p class="text-gray-500 text-sm mt-1">Administra los clientes del sistema para el punto de venta</p>
        </div>
        <div class="flex flex-col sm:flex-row gap-3 w-full sm:w-auto">
            <c:if test="${sessionScope.usuario.tienePermiso('cliente-crear')}">
                <button onclick="abrirModalCrear()"
                    class="w-full sm:w-auto flex items-center justify-center px-4 py-2.5 bg-gradient-to-r from-indigo-500 to-indigo-600 text-white rounded-lg hover:from-indigo-600 hover:to-indigo-700 transition shadow-sm font-medium">
                    <i class="fas fa-user-plus mr-2"></i> Nuevo Cliente
                </button>
            </c:if>
        </div>
    </div>

    <!-- Filtros -->
    <div class="bg-indigo-50/50 p-4 rounded-xl mb-6 border border-indigo-100">
        <form method="GET" action="${ctx}/crud" class="flex flex-col sm:flex-row gap-3">
            <input type="hidden" name="tipo" value="cliente">
            <input type="hidden" name="accion" value="listar">
            <div class="relative flex-1">
                <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                    <i class="fas fa-search text-indigo-400"></i>
                </div>
                <input type="text" name="texto" value="${fn:escapeXml(param.texto)}" placeholder="Buscar por nombre, email o documento..."
                    class="pl-10 w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent outline-none text-sm">
            </div>
            <div class="flex gap-2 sm:w-auto w-full">
                <button type="submit"
                    class="flex-1 sm:flex-initial px-6 py-2.5 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition font-medium text-sm shadow-sm flex items-center justify-center gap-1">
                    <i class="fas fa-filter"></i> Filtrar
                </button>
                <a href="${ctx}/crud?tipo=cliente&accion=listar"
                    class="flex-1 sm:flex-initial px-6 py-2.5 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 transition font-medium text-sm shadow-sm text-center flex items-center justify-center gap-1">
                    <i class="fas fa-sync-alt"></i> Limpiar
                </a>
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
                    <th class="px-6 py-3.5 text-left font-semibold">Email</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Documento</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Teléfono</th>
                    <th class="px-6 py-3.5 text-right font-semibold">Acciones</th>
                </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
                <c:forEach var="c" items="${registros}">
                    <tr class="hover:bg-gray-50/50 transition duration-150">
                        <td class="px-6 py-4 whitespace-nowrap font-medium text-gray-900">#${c.id}</td>
                        <td class="px-6 py-4 whitespace-nowrap font-semibold text-gray-900">${c.nombre}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-600">${c.email}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-600">${empty c.documento ? '—' : c.documento}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-600">${empty c.telefono ? '—' : c.telefono}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-right text-sm">
                            <div class="flex justify-end gap-2">
                                <c:if test="${sessionScope.usuario.tienePermiso('cliente-editar')}">
                                    <button onclick='editarCliente(${c.id}, "${fn:escapeXml(c.nombre)}", "${fn:escapeXml(c.email)}", "${fn:escapeXml(c.documento)}", "${fn:escapeXml(c.telefono)}", "${fn:escapeXml(c.direccion)}")'
                                        class="text-blue-600 hover:text-blue-900 p-1.5 rounded-full hover:bg-blue-50 transition" title="Editar">
                                        <i class="fas fa-edit w-4 h-4"></i>
                                    </button>
                                </c:if>
                                <c:if test="${sessionScope.usuario.tienePermiso('cliente-eliminar')}">
                                    <button onclick="eliminarCliente(${c.id})"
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
                        <td colspan="6" class="px-6 py-12 text-center text-gray-500">
                            <div class="flex flex-col items-center justify-center">
                                <i class="fas fa-user-slash text-4xl text-gray-300 mb-3"></i>
                                <p class="text-sm font-medium">No hay clientes registrados</p>
                            </div>
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<!-- Modal Crear/Editar -->
<div id="modalCliente" class="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 hidden items-center justify-center p-4">
    <div class="bg-white rounded-2xl shadow-2xl max-w-lg w-full overflow-hidden border border-gray-100 transform transition-all duration-300">
        <div class="px-6 py-4 border-b border-gray-200 flex items-center justify-between">
            <h3 id="modalTitulo" class="text-lg font-bold text-gray-800">Nuevo cliente</h3>
            <button onclick="cerrarModal()" class="text-gray-400 hover:text-gray-600">
                <i class="fas fa-times text-lg"></i>
            </button>
        </div>
        <form id="formCliente" method="POST" action="${ctx}/crud?tipo=cliente" class="p-6 space-y-5">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="accion" id="accionInput" value="guardar">
            <input type="hidden" name="id" id="idInput">
            
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Nombre *</label>
                <input type="text" name="nombre" id="nombreInput" required maxlength="255"
                       class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent outline-none">
            </div>
            
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Email *</label>
                <input type="email" name="email" id="emailInput" required maxlength="255"
                       class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent outline-none">
            </div>
            
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Documento (DNI/RUC)</label>
                    <input type="text" name="documento" id="documentoInput" maxlength="11"
                           class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent outline-none">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Teléfono</label>
                    <input type="text" name="telefono" id="telefonoInput" maxlength="9"
                           class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent outline-none">
                </div>
            </div>
            
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Dirección</label>
                <input type="text" name="direccion" id="direccionInput" maxlength="500"
                       class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent outline-none">
            </div>
            
            <div class="flex justify-end gap-3 pt-3 border-t border-gray-100">
                <button type="button" onclick="cerrarModal()" class="px-5 py-2 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition font-medium">Cancelar</button>
                <button type="submit" class="px-5 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition font-medium flex items-center gap-1">
                    <i class="fas fa-save"></i> Guardar
                </button>
            </div>
        </form>
    </div>
</div>

<script>
function abrirModalCrear() {
    document.getElementById('modalTitulo').textContent = 'Nuevo cliente';
    document.getElementById('accionInput').value = 'guardar';
    document.getElementById('idInput').value = '';
    document.getElementById('nombreInput').value = '';
    document.getElementById('emailInput').value = '';
    document.getElementById('documentoInput').value = '';
    document.getElementById('telefonoInput').value = '';
    document.getElementById('direccionInput').value = '';
    document.getElementById('modalCliente').classList.remove('hidden');
    document.getElementById('modalCliente').classList.add('flex');
}
function cerrarModal() {
    document.getElementById('modalCliente').classList.add('hidden');
    document.getElementById('modalCliente').classList.remove('flex');
}
function editarCliente(id, nombre, email, documento, telefono, direccion) {
    document.getElementById('modalTitulo').textContent = 'Editar cliente';
    document.getElementById('accionInput').value = 'actualizar';
    document.getElementById('idInput').value = id;
    document.getElementById('nombreInput').value = nombre || '';
    document.getElementById('emailInput').value = email || '';
    document.getElementById('documentoInput').value = documento || '';
    document.getElementById('telefonoInput').value = telefono || '';
    document.getElementById('direccionInput').value = direccion || '';
    document.getElementById('modalCliente').classList.remove('hidden');
    document.getElementById('modalCliente').classList.add('flex');
}
function eliminarCliente(id) {
    Swal.fire({
        title: '¿Eliminar cliente?',
        text: 'Esta acción no se puede deshacer',
        icon: 'warning', 
        showCancelButton: true,
        confirmButtonColor: '#dc2626', 
        cancelButtonColor: '#6b7280',
        confirmButtonText: 'Sí, eliminar', 
        cancelButtonText: 'Cancelar'
    }).then(function(r) {
        if (r.isConfirmed) {
            fetch('${ctx}/crud?tipo=cliente&accion=eliminar', {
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
