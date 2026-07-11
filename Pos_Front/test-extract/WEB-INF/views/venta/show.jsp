<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Detalle de Venta" scope="request" />
<c:set var="v" value="${requestScope.venta}" />
<%@ include file="../layout/header.jsp" %>

<div class="flex items-center justify-between mb-6">
    <div>
        <h2 class="text-2xl font-bold text-gray-800">Venta #${v.id}</h2>
        <p class="text-sm text-gray-500">Registrada el ${v.fecha.toString().replace('T', ' ')}</p>
    </div>
    <a href="${ctx}/ventas?accion=listar" class="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg"><i class="fas fa-arrow-left mr-1"></i> Volver</a>
</div>

<div class="grid grid-cols-1 lg:grid-cols-3 gap-4">
    <div class="lg:col-span-2 bg-white rounded-xl shadow p-6">
        <h3 class="font-semibold mb-3">Productos</h3>
        <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
                <tr>
                    <th class="px-3 py-2 text-left text-xs">Producto</th>
                    <th class="px-3 py-2 text-right text-xs">Cant.</th>
                    <th class="px-3 py-2 text-right text-xs">P. Unit</th>
                    <th class="px-3 py-2 text-right text-xs">Subtotal</th>
                </tr>
            </thead>
            <tbody class="divide-y divide-gray-200">
                <c:forEach var="d" items="${v.detalles}">
                    <tr>
                        <td class="px-3 py-2 text-sm">${empty d.producto ? '—' : d.producto.nombre}</td>
                        <td class="px-3 py-2 text-sm text-right">${d.cantidad}</td>
                        <td class="px-3 py-2 text-sm text-right">S/ ${d.precioUnitario}</td>
                        <td class="px-3 py-2 text-sm text-right font-medium">S/ ${d.subtotal}</td>
                    </tr>
                </c:forEach>
            </tbody>
            <tfoot>
                <tr class="bg-gray-50">
                    <td colspan="3" class="px-3 py-2 text-right font-bold">TOTAL:</td>
                    <td class="px-3 py-2 text-right font-bold text-lg text-green-700">${v.totalFormateado}</td>
                </tr>
            </tfoot>
        </table>

        <c:if test="${sessionScope.usuario.tienePermiso('devolucion-crear') and v.estado.valor != 'anulada'}">
            <div class="mt-4">
                <a href="${ctx}/devoluciones?accion=crear&venta_id=${v.id}" class="inline-flex items-center gap-2 px-4 py-2 bg-amber-100 text-amber-700 rounded-lg hover:bg-amber-200">
                    <i class="fas fa-undo"></i> Registrar devolución
                </a>
            </div>
        </c:if>
    </div>

    <div class="bg-white rounded-xl shadow p-6">
        <h3 class="font-semibold mb-3">Información</h3>
        <dl class="space-y-2 text-sm">
            <div class="flex justify-between"><dt class="text-gray-500">ID:</dt><dd class="font-medium">${v.id}</dd></div>
            <div class="flex justify-between"><dt class="text-gray-500">Estado:</dt>
                <dd><span class="px-2 py-0.5 rounded-full text-xs font-medium ${v.estado.valor == 'completada' ? 'bg-green-100 text-green-800' : v.estado.valor == 'anulada' ? 'bg-red-100 text-red-800' : 'bg-yellow-100 text-yellow-800'}">${v.estado.valor}</span></dd>
            </div>
            <div class="flex justify-between"><dt class="text-gray-500">Cliente:</dt><dd>${empty v.cliente ? 'Cliente general' : v.cliente.nombre}</dd></div>
            <div class="flex justify-between"><dt class="text-gray-500">Vendedor:</dt><dd>${empty v.vendedor ? '—' : v.vendedor.name}</dd></div>
            <div class="flex justify-between"><dt class="text-gray-500">Método pago:</dt><dd>${empty v.metodoPagoString ? '—' : v.metodoPagoString}</dd></div>
            <div class="flex justify-between"><dt class="text-gray-500">Fecha:</dt><dd>${v.fecha.toString().replace('T', ' ')}</dd></div>
        </dl>

        <c:if test="${v.estado.valor == 'completada'}">
            <button onclick="anularVenta(${v.id})" class="mt-6 w-full py-2 bg-red-50 text-red-600 rounded-lg hover:bg-red-100">
                <i class="fas fa-ban mr-1"></i> Anular venta
            </button>
        </c:if>
    </div>
</div>

<script>
function anularVenta(id) {
    Swal.fire({title: '¿Anular venta?', text: 'Se restaurará el stock', icon: 'warning', showCancelButton: true,
        confirmButtonColor: '#dc2626', cancelButtonColor: '#6b7280', confirmButtonText: 'Sí, anular'
    }).then(r => {
        if (r.isConfirmed) {
            const f = document.createElement('form'); f.method='POST';
            f.action='${ctx}/ventas?accion=anular&id='+id;
            const c=document.createElement('input'); c.type='hidden'; c.name='csrfToken'; c.value='${sessionScope.csrfToken}';
            f.appendChild(c); document.body.appendChild(f); f.submit();
        }
    });
}
</script>

<%@ include file="../layout/footer.jsp" %>
