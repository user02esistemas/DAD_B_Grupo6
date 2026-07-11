<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Unidades de Medida" scope="request" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     UNIDADES DE MEDIDA
     Migrado desde el diseño Laravel blade:
     - Cabecera con título destacado en color amarillo/oro
     - Panel de filtros responsivos en amarillo suave
     - Tabla responsiva con bordes redondeados y tipografía estilizada
     - Modal con diseño premium y focus-ring
     ============================================================ --%>

<div class="bg-white p-6 rounded-2xl shadow-md mb-6 border border-gray-100 animate-fade-in">
    <!-- Título y botones -->
    <div class="flex flex-col gap-4 md:flex-row md:items-center md:justify-between mb-6">
        <div>
            <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
                <i class="fas fa-ruler text-yellow-500"></i> Unidades de Medida
            </h1>
            <p class="text-gray-500 text-sm mt-1">Administra las unidades de medida (und, kg, lt, etc.) para el inventario</p>
        </div>
        <div class="flex flex-col sm:flex-row gap-3 w-full sm:w-auto">
            <c:if test="${sessionScope.usuario.tienePermiso('producto-crear')}">
                <button onclick="abrirModalCrear()"
                    class="w-full sm:w-auto flex items-center justify-center px-4 py-2.5 bg-gradient-to-r from-yellow-500 to-amber-600 text-white rounded-lg hover:from-yellow-600 hover:to-amber-700 transition shadow-sm font-medium">
                    <i class="fas fa-plus-circle mr-2"></i> Nueva Unidad
                </button>
            </c:if>
        </div>
    </div>

    <!-- Filtros -->
    <div class="bg-yellow-50/50 p-4 rounded-xl mb-6 border border-yellow-100">
        <form method="GET" action="${ctx}/crud" class="flex flex-col sm:flex-row gap-3">
            <input type="hidden" name="tipo" value="unidad">
            <input type="hidden" name="accion" value="listar">
            <div class="relative flex-1">
                <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                    <i class="fas fa-search text-yellow-400"></i>
                </div>
                <input type="text" name="texto" value="${fn:escapeXml(param.texto)}" placeholder="Buscar por nombre o abreviatura..."
                    class="pl-10 w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-yellow-500 focus:border-transparent outline-none text-sm bg-white">
            </div>
            <div class="flex gap-2 sm:w-auto w-full">
                <button type="submit"
                    class="flex-1 sm:flex-initial px-6 py-2.5 bg-yellow-600 text-white rounded-lg hover:bg-yellow-700 transition font-medium text-sm shadow-sm flex items-center justify-center gap-1">
                    <i class="fas fa-filter"></i> Filtrar
                </button>
                <a href="${ctx}/crud?tipo=unidad&accion=listar"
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
                    <th class="px-6 py-3.5 text-left font-semibold">Abreviatura</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Permite decimales</th>
                    <th class="px-6 py-3.5 text-right font-semibold">Acciones</th>
                </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
                <c:forEach var="u" items="${unidades}">
                    <tr class="hover:bg-gray-50/50 transition duration-150">
                        <td class="px-6 py-4 whitespace-nowrap font-medium text-gray-700">#${u.id}</td>
                        <td class="px-6 py-4 whitespace-nowrap font-bold text-gray-900">${u.nombre}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-600 font-semibold">${u.abreviatura}</td>
                        <td class="px-6 py-4 whitespace-nowrap">
                            <c:choose>
                                <c:when test="${u.permiteDecimales}">
                                    <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-blue-100 text-blue-800">
                                        <i class="fas fa-check-circle mr-1 mt-0.5"></i> S&iacute;
                                    </span>
                                </c:when>
                                <c:otherwise>
                                    <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-gray-100 text-gray-800">
                                        <i class="fas fa-minus-circle mr-1 mt-0.5"></i> No
                                    </span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-right text-sm">
                            <div class="flex justify-end gap-2">
                                <c:if test="${sessionScope.usuario.tienePermiso('producto-editar')}">
                                    <button onclick='editarUnidad(${u.id}, "${fn:escapeXml(u.nombre)}", "${fn:escapeXml(u.abreviatura)}", ${u.permiteDecimales})'
                                        class="text-blue-600 hover:text-blue-900 p-1.5 rounded-full hover:bg-blue-50 transition" title="Editar">
                                        <i class="fas fa-edit w-4 h-4"></i>
                                    </button>
                                </c:if>
                                <c:if test="${sessionScope.usuario.tienePermiso('producto-eliminar')}">
                                    <button onclick="eliminarUnidad(${u.id})"
                                        class="text-red-600 hover:text-red-900 p-1.5 rounded-full hover:bg-red-50 transition" title="Eliminar">
                                        <i class="fas fa-trash w-4 h-4"></i>
                                    </button>
                                </c:if>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty unidades}">
                    <tr>
                        <td colspan="5" class="px-6 py-12 text-center text-gray-500">
                            <div class="flex flex-col items-center justify-center">
                                <i class="fas fa-folder-open text-4xl text-gray-300 mb-3"></i>
                                <p class="text-sm font-medium">No hay unidades de medida registradas</p>
                            </div>
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<!-- Modal Crear/Editar -->
<div id="modalUnidad" class="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 hidden items-center justify-center p-4">
    <div class="bg-white rounded-2xl shadow-2xl max-w-md w-full overflow-hidden border border-gray-100 transform transition-all duration-300">
        <div class="px-6 py-4 border-b border-gray-200 flex items-center justify-between">
            <h3 id="modalTitulo" class="text-lg font-bold text-gray-800">Nueva unidad</h3>
            <button onclick="cerrarModal()" class="text-gray-400 hover:text-gray-600">
                <i class="fas fa-times text-lg"></i>
            </button>
        </div>
        <form id="formUnidad" method="POST" action="${ctx}/crud?tipo=unidad" class="p-6 space-y-5">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="accion" id="accionInput" value="guardar">
            <input type="hidden" name="id" id="idInput">
            
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Nombre *</label>
                <input type="text" name="nombre" id="nombreInput" required maxlength="50"
                       class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-yellow-500 focus:border-transparent outline-none">
            </div>
            
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Abreviatura *</label>
                <input type="text" name="abreviatura" id="abreviaturaInput" required maxlength="10"
                       class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-yellow-500 focus:border-transparent outline-none">
            </div>
            
            <div class="flex items-center gap-2 p-3 bg-gray-50 rounded-lg">
                <input type="checkbox" name="permite_decimales" id="decimalesInput" value="1" class="w-4 h-4 text-yellow-600 border-gray-300 rounded focus:ring-yellow-500">
                <label class="text-sm text-gray-700 select-none cursor-pointer" for="decimalesInput">Permite cantidades decimales (peso, volumen)</label>
            </div>
            
            <div class="flex justify-end gap-3 pt-3 border-t border-gray-100">
                <button type="button" onclick="cerrarModal()" class="px-5 py-2 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition font-medium">Cancelar</button>
                <button type="submit" class="px-5 py-2 bg-yellow-600 text-white rounded-lg hover:bg-yellow-700 transition font-medium flex items-center gap-1">
                    <i class="fas fa-save"></i> Guardar
                </button>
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
function editarUnidad(id, nombre, abreviatura, permiteDecimales) {
    document.getElementById('modalTitulo').textContent = 'Editar unidad';
    document.getElementById('accionInput').value = 'actualizar';
    document.getElementById('idInput').value = id;
    document.getElementById('nombreInput').value = nombre || '';
    document.getElementById('abreviaturaInput').value = abreviatura || '';
    document.getElementById('decimalesInput').checked = permiteDecimales === true;
    document.getElementById('modalUnidad').classList.remove('hidden');
    document.getElementById('modalUnidad').classList.add('flex');
}
function eliminarUnidad(id) {
    Swal.fire({
        title: '¿Eliminar unidad?',
        text: 'Esta acción no se puede deshacer',
        icon: 'warning', 
        showCancelButton: true,
        confirmButtonColor: '#dc2626', 
        cancelButtonColor: '#6b7280',
        confirmButtonText: 'Sí, eliminar',
        cancelButtonText: 'Cancelar'
    }).then(function(r) {
        if (r.isConfirmed) {
            fetch('${ctx}/crud?tipo=unidad&accion=eliminar', {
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
