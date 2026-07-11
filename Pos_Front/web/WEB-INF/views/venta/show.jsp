<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Detalle de Venta" scope="request" />
<c:set var="v" value="${requestScope.venta}" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     DETALLE DE VENTA
     Migrado desde el diseño Laravel blade:
     - Cabecera limpia con botón de retorno
     - Tarjeta con detalles de productos y subtotales
     - Tarjeta lateral de información del ticket y estado de la venta
     - Modal de confirmación SweetAlert para anulación
     ============================================================ --%>

<div class="flex flex-col sm:flex-row sm:items-center sm:justify-between mb-6 gap-3 animate-fade-in">
    <div>
        <h2 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
            <i class="fas fa-file-invoice text-emerald-500"></i> Detalle de Venta #${v.id}
        </h2>
        <p class="text-sm text-gray-500 mt-1">Registrada el ${v.fecha.toString().replace('T', ' ')}</p>
    </div>
    <div class="flex gap-2">
        <button onclick="window.print()" class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition flex items-center gap-1 font-medium text-sm shadow">
            <i class="fas fa-print"></i> Imprimir Ticket
        </button>
        <a href="${ctx}/ventas?accion=listar" class="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 transition flex items-center gap-1 font-medium text-sm">
            <i class="fas fa-arrow-left"></i> Volver
        </a>
    </div>
</div>

<div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
    
    <!-- Columna Principal: Productos -->
    <div class="lg:col-span-2 bg-white rounded-2xl shadow p-6 border border-gray-100">
        <h3 class="font-semibold text-gray-800 mb-4 flex items-center gap-2 text-lg">
            <i class="fas fa-shopping-basket text-emerald-500"></i> Productos Adquiridos
        </h3>
        
        <div class="overflow-x-auto rounded-xl border border-gray-100 shadow-sm mb-4">
            <table class="min-w-full divide-y divide-gray-200 text-sm">
                <thead class="bg-gray-50 text-xs text-gray-500 uppercase tracking-wider">
                    <tr>
                        <th class="px-4 py-3 text-left">Producto</th>
                        <th class="px-4 py-3 text-right">Cant.</th>
                        <th class="px-4 py-3 text-right">P. Unit</th>
                        <th class="px-4 py-3 text-right">Subtotal</th>
                    </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-100">
                    <c:forEach var="d" items="${v.detalles}">
                        <tr class="hover:bg-gray-50/50 transition">
                            <td class="px-4 py-3.5 text-gray-900 font-medium">${empty d.producto ? '—' : d.producto.nombre}</td>
                            <td class="px-4 py-3.5 text-right text-gray-700">${d.cantidad}</td>
                            <td class="px-4 py-3.5 text-right text-gray-600">S/ ${d.precioUnitario}</td>
                            <td class="px-4 py-3.5 text-right font-bold text-gray-800">S/ ${d.subtotal}</td>
                        </tr>
                    </c:forEach>
                </tbody>
                <tfoot class="bg-gray-50 font-bold border-t">
                    <tr>
                        <td colspan="3" class="px-4 py-3.5 text-right text-gray-700">TOTAL BOLETA</td>
                        <td class="px-4 py-3.5 text-right text-lg text-emerald-700">${v.totalFormateado}</td>
                    </tr>
                </tfoot>
            </table>
        </div>

        <c:if test="${sessionScope.usuario.tienePermiso('devolucion-crear') and v.estado.valor != 'anulada'}">
            <div class="mt-6 flex justify-end">
                <a href="${ctx}/devoluciones?accion=crear&venta_id=${v.id}" class="inline-flex items-center gap-2 px-4 py-2.5 bg-amber-100 text-amber-800 rounded-lg hover:bg-amber-200 transition font-medium text-sm">
                    <i class="fas fa-undo"></i> Registrar Devoluci&oacute;n
                </a>
            </div>
        </c:if>
    </div>

    <!-- Columna Lateral: Información Ticket -->
    <div class="space-y-6">
        <div class="bg-white rounded-2xl shadow p-6 border border-gray-100">
            <h3 class="font-semibold text-gray-800 mb-4 flex items-center gap-2 text-lg">
                <i class="fas fa-info-circle text-blue-500"></i> Informaci&oacute;n General
            </h3>
            
            <dl class="divide-y divide-gray-100 text-sm">
                <div class="flex justify-between py-3">
                    <dt class="text-gray-500">Nro Venta:</dt>
                    <dd class="font-bold text-gray-900">#${v.id}</dd>
                </div>
                <div class="flex justify-between py-3">
                    <dt class="text-gray-500">Estado:</dt>
                    <dd>
                        <c:choose>
                            <c:when test="${v.estado.valor == 'completada'}">
                                <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-green-100 text-green-800">
                                    Completada
                                </span>
                            </c:when>
                            <c:when test="${v.estado.valor == 'pendiente'}">
                                <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-yellow-100 text-yellow-800">
                                    Pendiente
                                </span>
                            </c:when>
                            <c:otherwise>
                                <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-red-100 text-red-800">
                                    Anulada
                                </span>
                            </c:otherwise>
                        </c:choose>
                    </dd>
                </div>
                <div class="flex justify-between py-3">
                    <dt class="text-gray-500">Cliente:</dt>
                    <dd class="font-medium text-gray-900">${empty v.cliente ? 'Cliente General' : v.cliente.nombre}</dd>
                </div>
                <div class="flex justify-between py-3">
                    <dt class="text-gray-500">Vendedor:</dt>
                    <dd class="font-medium text-gray-900">${empty v.vendedor ? '—' : v.vendedor.name}</dd>
                </div>
                <div class="flex justify-between py-3">
                    <dt class="text-gray-500">M&eacute;todo Pago:</dt>
                    <dd class="font-medium text-gray-900 capitalize">${empty v.metodoPagoString ? '—' : v.metodoPagoString}</dd>
                </div>
                <div class="flex justify-between py-3">
                    <dt class="text-gray-500">Fecha y Hora:</dt>
                    <dd class="font-medium text-gray-900">${v.fecha.toString().replace('T', ' ')}</dd>
                </div>
            </dl>

            <c:if test="${v.estado.valor == 'completada'}">
                <div class="mt-6">
                    <button onclick="anularVenta(${v.id})" class="w-full py-2.5 bg-red-50 text-red-600 rounded-lg hover:bg-red-100 transition font-medium flex items-center justify-center gap-1">
                        <i class="fas fa-ban"></i> Anular Venta
                    </button>
                </div>
            </c:if>
        </div>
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
