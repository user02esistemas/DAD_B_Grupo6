<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Detalle Devolución" scope="request" />
<c:set var="d" value="${requestScope.devolucion}" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     DETALLE DE DEVOLUCIÓN
     Migrado desde el diseño Laravel blade:
     - Cabecera premium con botón de retorno
     - Tabla responsiva con bordes redondeados y total destacado
     - Tarjeta con motivo detallado de la devolución
     - Tarjeta lateral de información del ticket y autor del registro
     ============================================================ --%>

<div class="flex flex-col sm:flex-row sm:items-center sm:justify-between mb-6 gap-3 animate-fade-in">
    <div>
        <h2 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
            <i class="fas fa-undo text-red-500"></i> Detalle de Devoluci&oacute;n #${d.id}
        </h2>
        <p class="text-sm text-gray-500 mt-1">Venta #${d.ventaId} • Registrada el ${d.fecha.toString().replace('T', ' ')}</p>
    </div>
    <div class="flex gap-2">
        <button onclick="window.print()" class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition flex items-center gap-1 font-medium text-sm shadow">
            <i class="fas fa-print"></i> Imprimir Ticket
        </button>
        <a href="${ctx}/devoluciones?accion=listar" class="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 transition flex items-center gap-1 font-medium text-sm">
            <i class="fas fa-arrow-left"></i> Volver
        </a>
    </div>
</div>

<div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
    
    <!-- Columna Principal: Productos Devueltos -->
    <div class="lg:col-span-2 bg-white rounded-2xl shadow p-6 border border-gray-100 space-y-6">
        <div>
            <h3 class="font-semibold text-gray-800 mb-4 flex items-center gap-2 text-lg">
                <i class="fas fa-boxes text-red-500"></i> Productos Devueltos
            </h3>
            
            <div class="overflow-x-auto rounded-xl border border-gray-100 shadow-sm">
                <table class="min-w-full divide-y divide-gray-200 text-sm">
                    <thead class="bg-gray-50 text-xs text-gray-500 uppercase tracking-wider">
                        <tr>
                            <th class="px-4 py-3 text-left">Producto</th>
                            <th class="px-4 py-3 text-right">Cantidad</th>
                            <th class="px-4 py-3 text-right">P. Unit</th>
                            <th class="px-4 py-3 text-right">Subtotal</th>
                        </tr>
                    </thead>
                    <tbody class="bg-white divide-y divide-gray-100">
                        <c:forEach var="det" items="${d.detalles}">
                            <tr class="hover:bg-gray-50/50 transition">
                                <td class="px-4 py-3.5 text-gray-900 font-medium">${empty det.producto ? '—' : det.producto.nombre}</td>
                                <td class="px-4 py-3.5 text-right text-gray-700">${det.cantidad}</td>
                                <td class="px-4 py-3.5 text-right text-gray-600">S/ ${det.precioUnitario}</td>
                                <td class="px-4 py-3.5 text-right font-bold text-gray-800">S/ ${det.subtotal}</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                    <tfoot class="bg-gray-50 font-bold border-t">
                        <tr>
                            <td colspan="3" class="px-4 py-3.5 text-right text-gray-700">TOTAL DEVUELTO</td>
                            <td class="px-4 py-3.5 text-right text-lg text-red-600">${d.totalFormateado}</td>
                        </tr>
                    </tfoot>
                </table>
            </div>
        </div>

        <c:if test="${not empty d.motivo}">
            <div class="p-4 bg-red-50/50 border border-red-100 rounded-xl">
                <p class="text-xs text-red-800 font-bold uppercase tracking-wider mb-1">Motivo de la Devoluci&oacute;n</p>
                <p class="text-sm text-gray-700 leading-relaxed">${d.motivo}</p>
            </div>
        </c:if>
    </div>

    <!-- Columna Lateral: Información Devolución -->
    <div class="space-y-6">
        <div class="bg-white rounded-2xl shadow p-6 border border-gray-100">
            <h3 class="font-semibold text-gray-800 mb-4 flex items-center gap-2 text-lg">
                <i class="fas fa-info-circle text-blue-500"></i> Informaci&oacute;n General
            </h3>
            
            <dl class="divide-y divide-gray-100 text-sm">
                <div class="flex justify-between py-3">
                    <dt class="text-gray-500">Boleta de Venta:</dt>
                    <dd class="font-bold text-blue-600">
                        <a href="${ctx}/ventas?accion=ver&id=${d.ventaId}" class="hover:underline">#${d.ventaId}</a>
                    </dd>
                </div>
                <div class="flex justify-between py-3">
                    <dt class="text-gray-500">Registrado Por:</dt>
                    <dd class="font-medium text-gray-900">${empty d.usuario ? '—' : d.usuario.name}</dd>
                </div>
                <div class="flex justify-between py-3">
                    <dt class="text-gray-500">Fecha y Hora:</dt>
                    <dd class="font-medium text-gray-900">${d.fecha.toString().replace('T', ' ')}</dd>
                </div>
            </dl>
        </div>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
