<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Compras" scope="request" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     HISTORIAL DE COMPRAS
     Migrado desde el diseño Laravel blade:
     - Cabecera premium en color naranja/ámbar
     - Filtros de búsqueda responsivos (Proveedor, Estado, Fechas)
     - Tabla responsiva con bordes redondeados y badges de estado coloridos
     ============================================================ --%>

<div class="bg-white p-6 rounded-2xl shadow-md mb-6 border border-gray-100 animate-fade-in">
    <!-- Título y botones -->
    <div class="flex flex-col gap-4 md:flex-row md:items-center md:justify-between mb-6">
        <div>
            <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
                <i class="fas fa-truck text-amber-500"></i> Historial de Compras
            </h1>
            <p class="text-gray-500 text-sm mt-1">Consulta y administra las compras de mercader&iacute;a realizadas a proveedores</p>
        </div>
        <div class="flex flex-col sm:flex-row gap-3 w-full sm:w-auto">
            <a href="${ctx}/compras?accion=crear"
                class="w-full sm:w-auto flex items-center justify-center px-4 py-2.5 bg-gradient-to-r from-amber-500 to-orange-600 text-white rounded-lg hover:from-amber-600 hover:to-orange-700 transition shadow-sm font-medium">
                <i class="fas fa-plus mr-2"></i> Nueva Compra
            </a>
        </div>
    </div>

    <!-- Filtros -->
    <div class="bg-amber-50/50 p-4 rounded-xl mb-6 border border-amber-100">
        <form method="GET" action="${ctx}/compras" class="grid grid-cols-1 sm:grid-cols-12 gap-3 items-end">
            <input type="hidden" name="accion" value="listar">
            
            <div class="sm:col-span-6 md:col-span-4">
                <label class="block text-xs font-semibold text-amber-800 mb-1">Proveedor</label>
                <select name="proveedor" class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 outline-none text-sm bg-white">
                    <option value="">Todos los proveedores</option>
                    <c:forEach var="p" items="${proveedores}">
                        <option value="${p.id}" ${param.proveedor == p.id.toString() ? 'selected' : ''}>${p.nombre}</option>
                    </c:forEach>
                </select>
            </div>

            <div class="sm:col-span-6 md:col-span-2">
                <label class="block text-xs font-semibold text-amber-800 mb-1">Estado</label>
                <select name="estado" class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 outline-none text-sm bg-white">
                    <option value="">Todos</option>
                    <option value="activo" ${param.estado == 'activo' ? 'selected' : ''}>Activo</option>
                    <option value="anulado" ${param.estado == 'anulado' ? 'selected' : ''}>Anulado</option>
                </select>
            </div>

            <div class="sm:col-span-6 md:col-span-3">
                <label class="block text-xs font-semibold text-amber-800 mb-1">Desde</label>
                <input type="date" name="fecha_desde" value="${fn:escapeXml(param.fecha_desde)}" class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 outline-none text-sm">
            </div>

            <div class="sm:col-span-6 md:col-span-3">
                <label class="block text-xs font-semibold text-amber-800 mb-1">Hasta</label>
                <input type="date" name="fecha_hasta" value="${fn:escapeXml(param.fecha_hasta)}" class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 outline-none text-sm">
            </div>

            <div class="sm:col-span-12 flex gap-2 md:justify-end">
                <button type="submit"
                    class="px-5 py-2.5 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition font-medium text-sm shadow-sm flex items-center justify-center gap-1">
                    <i class="fas fa-search"></i> Filtrar
                </button>
                <a href="${ctx}/compras?accion=listar"
                    class="px-5 py-2.5 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 transition font-medium text-sm shadow-sm text-center flex items-center justify-center gap-1">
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
                    <th class="px-6 py-3.5 text-left font-semibold"># Compra</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Fecha</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Proveedor</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Registrado Por</th>
                    <th class="px-6 py-3.5 text-right font-semibold">Total</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Estado</th>
                    <th class="px-6 py-3.5 text-right font-semibold">Acciones</th>
                </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
                <c:forEach var="c" items="${compras}">
                    <tr class="hover:bg-gray-50/50 transition duration-150">
                        <td class="px-6 py-4 whitespace-nowrap font-medium text-gray-900">#${c.id}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-600">${c.fecha.toString().replace('T', ' ')}</td>
                        <td class="px-6 py-4 whitespace-nowrap font-bold text-gray-800">${empty c.proveedor ? '—' : c.proveedor.nombre}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-600">${empty c.usuario ? '—' : c.usuario.name}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-right font-bold text-amber-700">${c.totalFormateado}</td>
                        <td class="px-6 py-4 whitespace-nowrap">
                            <c:choose>
                                <c:when test="${c.estado.valor == 'activo'}">
                                    <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-green-100 text-green-800">
                                        <i class="fas fa-check-circle mr-1 mt-0.5"></i> Activo
                                    </span>
                                </c:when>
                                <c:otherwise>
                                    <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-red-100 text-red-800">
                                        <i class="fas fa-ban mr-1 mt-0.5"></i> Anulado
                                    </span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-right text-sm">
                            <div class="flex justify-end gap-2">
                                <a href="${ctx}/compras?accion=ver&id=${c.id}"
                                   class="text-blue-600 hover:text-blue-900 p-1.5 rounded-full hover:bg-blue-50 transition" title="Ver Detalle">
                                    <i class="fas fa-eye w-4 h-4"></i>
                                </a>
                                <c:if test="${c.estado.valor == 'activo'}">
                                    <button onclick="anularCompra(${c.id})"
                                        class="text-red-600 hover:text-red-900 p-1.5 rounded-full hover:bg-red-50 transition" title="Anular Compra">
                                        <i class="fas fa-ban w-4 h-4"></i>
                                    </button>
                                </c:if>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty compras}">
                    <tr>
                        <td colspan="7" class="px-6 py-12 text-center text-gray-500">
                            <div class="flex flex-col items-center justify-center">
                                <i class="fas fa-receipt text-4xl text-gray-300 mb-3"></i>
                                <p class="text-sm font-medium">No se encontraron compras registradas</p>
                            </div>
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<script>
function anularCompra(id) {
    Swal.fire({
        title: '¿Anular compra?',
        text: 'Se revertirá el stock de los productos comprados.',
        icon: 'warning', 
        showCancelButton: true,
        confirmButtonColor: '#dc2626', 
        cancelButtonColor: '#6b7280', 
        confirmButtonText: 'Sí, anular',
        cancelButtonText: 'Cancelar'
    }).then(function(r) { 
        if (r.isConfirmed) {
            var f = document.createElement('form'); 
            f.method = 'POST';
            f.action = '${ctx}/compras?accion=anular&id=' + id;
            var c = document.createElement('input'); 
            c.type = 'hidden'; 
            c.name = 'csrfToken'; 
            c.value = '${sessionScope.csrfToken}';
            f.appendChild(c); 
            document.body.appendChild(f); 
            f.submit();
        }
    });
}
</script>

<%@ include file="../layout/footer.jsp" %>
