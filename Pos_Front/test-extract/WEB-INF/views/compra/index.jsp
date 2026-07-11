<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Compras" scope="request" />
<%@ include file="../layout/header.jsp" %>

<div class="flex flex-col sm:flex-row sm:items-center sm:justify-between mb-6 gap-3">
    <div>
        <h2 class="text-2xl font-bold text-gray-800">Gestión de Compras</h2>
        <p class="text-sm text-gray-500">Compras a proveedores</p>
    </div>
    <a href="${ctx}/compras?accion=crear" class="inline-flex items-center gap-2 px-4 py-2.5 bg-gradient-to-r from-amber-500 to-orange-600 text-white rounded-lg shadow">
        <i class="fas fa-truck"></i> Nueva compra
    </a>
</div>

<div class="bg-white rounded-xl shadow p-4 mb-6">
    <form method="GET" action="${ctx}/compras" class="grid grid-cols-1 sm:grid-cols-5 gap-3">
        <input type="hidden" name="accion" value="listar">
        <select name="proveedor" class="px-3 py-2 border border-gray-300 rounded-lg">
            <option value="">Todos los proveedores</option>
            <c:forEach var="p" items="${proveedores}">
                <option value="${p.id}" ${param.proveedor == p.id.toString() ? 'selected' : ''}>${p.nombre}</option>
            </c:forEach>
        </select>
        <select name="estado" class="px-3 py-2 border border-gray-300 rounded-lg">
            <option value="">Todos</option>
            <option value="activo" ${param.estado == 'activo' ? 'selected' : ''}>Activo</option>
            <option value="anulado" ${param.estado == 'anulado' ? 'selected' : ''}>Anulado</option>
        </select>
        <input type="date" name="fecha_desde" value="${param.fecha_desde}" class="px-3 py-2 border border-gray-300 rounded-lg">
        <input type="date" name="fecha_hasta" value="${param.fecha_hasta}" class="px-3 py-2 border border-gray-300 rounded-lg">
        <button type="submit" class="px-4 py-2 bg-gray-700 text-white rounded-lg"><i class="fas fa-search"></i></button>
    </form>
</div>

<div class="bg-white rounded-xl shadow overflow-hidden">
    <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
                <tr>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">#</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Fecha</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Proveedor</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Usuario</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Total</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Estado</th>
                    <th class="px-4 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Acciones</th>
                </tr>
            </thead>
            <tbody class="divide-y divide-gray-200">
                <c:forEach var="c" items="${compras}">
                    <tr class="hover:bg-gray-50">
                        <td class="px-4 py-3 text-sm font-medium">#${c.id}</td>
                        <td class="px-4 py-3 text-sm">${c.fecha.toString().replace('T', ' ')}</td>
                        <td class="px-4 py-3 text-sm">${empty c.proveedor ? '—' : c.proveedor.nombre}</td>
                        <td class="px-4 py-3 text-sm">${empty c.usuario ? '—' : c.usuario.name}</td>
                        <td class="px-4 py-3 text-sm font-medium text-amber-700">${c.totalFormateado}</td>
                        <td class="px-4 py-3">
                            <span class="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium ${c.estado.valor == 'activo' ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'}">
                                ${c.estado.valor}
                            </span>
                        </td>
                        <td class="px-4 py-3 text-right">
                            <a href="${ctx}/compras?accion=ver&id=${c.id}" class="text-blue-600 hover:text-blue-800 mr-3"><i class="fas fa-eye"></i></a>
                            <c:if test="${c.estado.valor == 'activo'}">
                                <button onclick="anularCompra(${c.id})" class="text-red-600 hover:text-red-800"><i class="fas fa-ban"></i></button>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty compras}">
                    <tr><td colspan="7" class="text-center py-8 text-gray-500">No hay compras registradas</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<script>
function anularCompra(id) {
    Swal.fire({title:'¿Anular compra?',text:'Se revertirá el stock',icon:'warning',showCancelButton:true,
        confirmButtonColor:'#dc2626',cancelButtonColor:'#6b7280',confirmButtonText:'Sí, anular'
    }).then(r => { if(r.isConfirmed){
        const f=document.createElement('form'); f.method='POST';
        f.action='${ctx}/compras?accion=anular&id='+id;
        const c=document.createElement('input'); c.type='hidden'; c.name='csrfToken'; c.value='${sessionScope.csrfToken}';
        f.appendChild(c); document.body.appendChild(f); f.submit();
    }});
}
</script>

<%@ include file="../layout/footer.jsp" %>
