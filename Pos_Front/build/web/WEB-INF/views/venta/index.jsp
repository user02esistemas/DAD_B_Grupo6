<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Ventas" scope="request" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     HISTORIAL DE VENTAS
     Migrado desde el diseño Laravel blade:
     - Cabecera premium con accesos a la creación de ventas
     - Filtros de búsqueda responsivos (Buscador, Estado, Fechas)
     - Tabla responsiva con bordes redondeados y badges de estado coloridos
     ============================================================ --%>

<div class="bg-white p-6 rounded-2xl shadow-md mb-6 border border-gray-100 animate-fade-in">
    <!-- Título y botones -->
    <div class="flex flex-col gap-4 md:flex-row md:items-center md:justify-between mb-6">
        <div>
            <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
                <i class="fas fa-cash-register text-emerald-500"></i> Historial de Ventas
            </h1>
            <p class="text-gray-500 text-sm mt-1">Consulta y administra las ventas realizadas en el sistema</p>
        </div>
        <div class="flex flex-col sm:flex-row gap-3 w-full sm:w-auto">
            <a href="${ctx}/ventas?accion=crear"
                class="w-full sm:w-auto flex items-center justify-center px-4 py-2.5 bg-gradient-to-r from-emerald-500 to-green-600 text-white rounded-lg hover:from-emerald-600 hover:to-green-700 transition shadow-sm font-medium">
                <i class="fas fa-plus mr-2"></i> Nueva Venta
            </a>
        </div>
    </div>

    <!-- Filtros -->
    <div class="bg-emerald-50/50 p-4 rounded-xl mb-6 border border-emerald-100">
        <form method="GET" action="${ctx}/ventas" class="grid grid-cols-1 sm:grid-cols-12 gap-3 items-end">
            <input type="hidden" name="accion" value="listar">
            
            <div class="sm:col-span-12 md:col-span-4">
                <label class="block text-xs font-semibold text-emerald-800 mb-1">Buscar venta</label>
                <div class="relative">
                    <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                        <i class="fas fa-search text-emerald-400"></i>
                    </div>
                    <input type="text" name="search" value="${fn:escapeXml(param.search)}" placeholder="Buscar por ID, cliente o vendedor..."
                        class="pl-10 w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-emerald-500 focus:border-transparent outline-none text-sm bg-white">
                </div>
            </div>

            <div class="sm:col-span-6 md:col-span-3">
                <label class="block text-xs font-semibold text-emerald-800 mb-1">Estado</label>
                <select name="status" class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-emerald-500 outline-none text-sm bg-white">
                    <option value="">Todos los estados</option>
                    <option value="pendiente" ${param.status == 'pendiente' ? 'selected' : ''}>Pendiente</option>
                    <option value="completada" ${param.status == 'completada' ? 'selected' : ''}>Completada</option>
                    <option value="anulada" ${param.status == 'anulada' ? 'selected' : ''}>Anulada</option>
                </select>
            </div>

            <div class="sm:col-span-3 md:col-span-2">
                <label class="block text-xs font-semibold text-emerald-800 mb-1">Desde</label>
                <input type="date" name="date_from" value="${fn:escapeXml(param.date_from)}"
                       class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-emerald-500 outline-none text-sm">
            </div>

            <div class="sm:col-span-3 md:col-span-2">
                <label class="block text-xs font-semibold text-emerald-800 mb-1">Hasta</label>
                <input type="date" name="date_to" value="${fn:escapeXml(param.date_to)}"
                       class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-emerald-500 outline-none text-sm">
            </div>

            <div class="sm:col-span-12 flex gap-2 md:justify-end">
                <button type="submit"
                    class="px-5 py-2.5 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition font-medium text-sm shadow-sm flex items-center justify-center gap-1">
                    <i class="fas fa-search"></i> Filtrar
                </button>
                <a href="${ctx}/ventas?accion=listar"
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
                    <th class="px-6 py-3.5 text-left font-semibold"># Venta</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Fecha</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Cliente</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Vendedor</th>
                    <th class="px-6 py-3.5 text-left font-semibold">M&eacute;todo Pago</th>
                    <th class="px-6 py-3.5 text-right font-semibold">Total</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Estado</th>
                    <th class="px-6 py-3.5 text-right font-semibold">Acciones</th>
                </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
                <c:forEach var="v" items="${ventas}">
                    <tr class="hover:bg-gray-50/50 transition duration-150">
                        <td class="px-6 py-4 whitespace-nowrap font-medium text-gray-900">#${v.id}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-600">${v.fecha.toString().replace('T', ' ')}</td>
                        <td class="px-6 py-4 whitespace-nowrap font-semibold text-gray-800">${empty v.cliente ? 'Cliente General' : v.cliente.nombre}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-600">${empty v.vendedor ? '—' : v.vendedor.name}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-600 font-medium">
                            <span class="capitalize">${empty v.metodoPagoString ? '—' : v.metodoPagoString}</span>
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-right font-bold text-green-700">${v.totalFormateado}</td>
                        <td class="px-6 py-4 whitespace-nowrap">
                            <c:choose>
                                <c:when test="${v.estado.valor == 'completada'}">
                                    <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-green-100 text-green-800">
                                        <i class="fas fa-check-circle mr-1 mt-0.5"></i> Completada
                                    </span>
                                </c:when>
                                <c:when test="${v.estado.valor == 'pendiente'}">
                                    <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-yellow-100 text-yellow-800">
                                        <i class="fas fa-hourglass-half mr-1 mt-0.5"></i> Pendiente
                                    </span>
                                </c:when>
                                <c:otherwise>
                                    <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-red-100 text-red-800">
                                        <i class="fas fa-ban mr-1 mt-0.5"></i> Anulada
                                    </span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-right text-sm">
                            <div class="flex justify-end gap-2">
                                <a href="${ctx}/ventas?accion=ver&id=${v.id}"
                                   class="text-blue-600 hover:text-blue-900 p-1.5 rounded-full hover:bg-blue-50 transition" title="Ver Detalle">
                                    <i class="fas fa-eye w-4 h-4"></i>
                                </a>
                                <c:if test="${v.estado.valor == 'completada'}">
                                    <button onclick="anularVenta(${v.id})"
                                        class="text-red-600 hover:text-red-900 p-1.5 rounded-full hover:bg-red-50 transition" title="Anular Venta">
                                        <i class="fas fa-ban w-4 h-4"></i>
                                    </button>
                                </c:if>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty ventas}">
                    <tr>
                        <td colspan="8" class="px-6 py-12 text-center text-gray-500">
                            <div class="flex flex-col items-center justify-center">
                                <i class="fas fa-file-invoice text-4xl text-gray-300 mb-3"></i>
                                <p class="text-sm font-medium">No se encontraron ventas registradas</p>
                            </div>
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<script>
function anularVenta(id) {
    Swal.fire({
        title: '¿Anular venta?',
        text: 'Se restaurará el stock de los productos correspondientes.',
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
            f.action = '${ctx}/ventas?accion=anular&id=' + id;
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
