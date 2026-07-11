<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Ventas" scope="request" />
<%@ include file="../layout/header.jsp" %>

<div class="flex flex-col sm:flex-row sm:items-center sm:justify-between mb-6 gap-3">
    <div>
        <h2 class="text-2xl font-bold text-gray-800">Gestión de Ventas</h2>
        <p class="text-sm text-gray-500">Listado de ventas realizadas</p>
    </div>
    <a href="${ctx}/ventas?accion=crear" class="inline-flex items-center gap-2 px-4 py-2.5 bg-gradient-to-r from-green-500 to-emerald-600 text-white rounded-lg shadow">
        <i class="fas fa-plus"></i> Nueva venta
    </a>
</div>

<div class="bg-white rounded-xl shadow p-4 mb-6">
    <form method="GET" action="${ctx}/ventas" class="grid grid-cols-1 sm:grid-cols-5 gap-3">
        <input type="hidden" name="accion" value="listar">
        <input type="text" name="search" value="${param.search}" placeholder="Buscar por ID, cliente o vendedor..."
               class="sm:col-span-2 px-3 py-2 border border-gray-300 rounded-lg">
        <select name="status" class="px-3 py-2 border border-gray-300 rounded-lg">
            <option value="">Todos los estados</option>
            <option value="pendiente" ${param.status == 'pendiente' ? 'selected' : ''}>Pendiente</option>
            <option value="completada" ${param.status == 'completada' ? 'selected' : ''}>Completada</option>
            <option value="anulada" ${param.status == 'anulada' ? 'selected' : ''}>Anulada</option>
        </select>
        <input type="date" name="date_from" value="${param.date_from}" class="px-3 py-2 border border-gray-300 rounded-lg">
        <input type="date" name="date_to" value="${param.date_to}" class="px-3 py-2 border border-gray-300 rounded-lg">
        <button type="submit" class="px-4 py-2 bg-gray-700 text-white rounded-lg sm:col-span-5 sm:w-auto"><i class="fas fa-search"></i> Filtrar</button>
    </form>
</div>

<div class="bg-white rounded-xl shadow overflow-hidden">
    <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
                <tr>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">#</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Fecha</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Cliente</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Vendedor</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Método</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Total</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Estado</th>
                    <th class="px-4 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Acciones</th>
                </tr>
            </thead>
            <tbody class="divide-y divide-gray-200">
                <c:forEach var="v" items="${ventas}">
                    <tr class="hover:bg-gray-50">
                        <td class="px-4 py-3 text-sm font-medium">#${v.id}</td>
                        <td class="px-4 py-3 text-sm">${v.fecha.toString().replace('T', ' ')}</td>
                        <td class="px-4 py-3 text-sm">${empty v.cliente ? 'Cliente general' : v.cliente.nombre}</td>
                        <td class="px-4 py-3 text-sm">${empty v.vendedor ? '—' : v.vendedor.name}</td>
                        <td class="px-4 py-3 text-sm">${empty v.metodoPagoString ? '—' : v.metodoPagoString}</td>
                        <td class="px-4 py-3 text-sm font-medium text-green-700">${v.totalFormateado}</td>
                        <td class="px-4 py-3">
                            <span class="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium
                                ${v.estado.valor == 'completada' ? 'bg-green-100 text-green-800' :
                                  v.estado.valor == 'pendiente' ? 'bg-yellow-100 text-yellow-800' :
                                  'bg-red-100 text-red-800'}">
                                ${v.estado.valor}
                            </span>
                        </td>
                        <td class="px-4 py-3 text-right">
                            <a href="${ctx}/ventas?accion=ver&id=${v.id}" class="text-blue-600 hover:text-blue-800 mr-3"><i class="fas fa-eye"></i></a>
                            <c:if test="${v.estado.valor == 'completada'}">
                                <button onclick="anularVenta(${v.id})" class="text-red-600 hover:text-red-800" title="Anular"><i class="fas fa-ban"></i></button>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty ventas}">
                    <tr><td colspan="8" class="text-center py-8 text-gray-500">No hay ventas registradas</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<script>
function anularVenta(id) {
    Swal.fire({title: '¿Anular venta?', text: 'Se restaurará el stock de los productos',
        icon: 'warning', showCancelButton: true,
        confirmButtonColor: '#dc2626', cancelButtonColor: '#6b7280',
        confirmButtonText: 'Sí, anular', cancelButtonText: 'Cancelar'
    }).then(r => {
        if (r.isConfirmed) {
            const f = document.createElement('form');
            f.method = 'POST';
            f.action = '${ctx}/ventas?accion=anular&id=' + id;
            const c = document.createElement('input');
            c.type = 'hidden'; c.name = 'csrfToken'; c.value = '${sessionScope.csrfToken}';
            f.appendChild(c);
            document.body.appendChild(f); f.submit();
        }
    });
}
</script>

<%@ include file="../layout/footer.jsp" %>
