<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Detalle Devolución" scope="request" />
<c:set var="d" value="${requestScope.devolucion}" />
<%@ include file="../layout/header.jsp" %>

<div class="flex items-center justify-between mb-6">
    <div>
        <h2 class="text-2xl font-bold text-gray-800">Devolución #${d.id}</h2>
        <p class="text-sm text-gray-500">Venta #${d.ventaId} • ${d.fecha.toString().replace('T', ' ')}</p>
    </div>
    <a href="${ctx}/devoluciones?accion=listar" class="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg"><i class="fas fa-arrow-left mr-1"></i> Volver</a>
</div>

<div class="grid grid-cols-1 lg:grid-cols-3 gap-4">
    <div class="lg:col-span-2 bg-white rounded-xl shadow p-6">
        <h3 class="font-semibold mb-3">Productos devueltos</h3>
        <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
                <tr>
                    <th class="px-3 py-2 text-left text-xs">Producto</th>
                    <th class="px-3 py-2 text-right text-xs">Cantidad</th>
                    <th class="px-3 py-2 text-right text-xs">P. Unit</th>
                    <th class="px-3 py-2 text-right text-xs">Subtotal</th>
                </tr>
            </thead>
            <tbody class="divide-y divide-gray-200">
                <c:forEach var="det" items="${d.detalles}">
                    <tr>
                        <td class="px-3 py-2 text-sm">${empty det.producto ? '—' : det.producto.nombre}</td>
                        <td class="px-3 py-2 text-sm text-right">${det.cantidad}</td>
                        <td class="px-3 py-2 text-sm text-right">S/ ${det.precioUnitario}</td>
                        <td class="px-3 py-2 text-sm text-right font-medium">S/ ${det.subtotal}</td>
                    </tr>
                </c:forEach>
            </tbody>
            <tfoot>
                <tr class="bg-gray-50">
                    <td colspan="3" class="px-3 py-2 text-right font-bold">TOTAL DEVUELTO:</td>
                    <td class="px-3 py-2 text-right font-bold text-lg text-amber-700">${d.totalFormateado}</td>
                </tr>
            </tfoot>
        </table>
        <c:if test="${not empty d.motivo}">
            <div class="mt-4 p-3 bg-amber-50 border border-amber-200 rounded-lg">
                <p class="text-xs text-amber-700 font-semibold">MOTIVO:</p>
                <p class="text-sm text-gray-700">${d.motivo}</p>
            </div>
        </c:if>
    </div>
    <div class="bg-white rounded-xl shadow p-6">
        <h3 class="font-semibold mb-3">Información</h3>
        <dl class="space-y-2 text-sm">
            <div class="flex justify-between"><dt class="text-gray-500">Venta:</dt><dd>#${d.ventaId}</dd></div>
            <div class="flex justify-between"><dt class="text-gray-500">Usuario:</dt><dd>${empty d.usuario ? '—' : d.usuario.name}</dd></div>
            <div class="flex justify-between"><dt class="text-gray-500">Fecha:</dt><dd>${d.fecha.toString().replace('T', ' ')}</dd></div>
        </dl>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
