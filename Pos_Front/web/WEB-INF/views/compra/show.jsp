<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Detalle de Compra" scope="request" />
<c:set var="c" value="${requestScope.compra}" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     DETALLE DE COMPRA
     Migrado desde el diseño Laravel blade:
     - Cabecera limpia con botón de retorno en ámbar/naranja
     - Tarjeta con detalles de productos y subtotales
     - Tarjeta lateral de información del proveedor y estado de la compra
     ============================================================ --%>

<div class="flex flex-col sm:flex-row sm:items-center sm:justify-between mb-6 gap-3 animate-fade-in">
    <div>
        <h2 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
            <i class="fas fa-receipt text-amber-500"></i> Detalle de Compra #${c.id}
        </h2>
        <p class="text-sm text-gray-500 mt-1">Registrada el ${c.fecha.toString().replace('T', ' ')}</p>
    </div>
    <div class="flex gap-2">
        <button onclick="window.print()" class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition flex items-center gap-1 font-medium text-sm shadow">
            <i class="fas fa-print"></i> Imprimir Orden
        </button>
        <a href="${ctx}/compras?accion=listar" class="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 transition flex items-center gap-1 font-medium text-sm">
            <i class="fas fa-arrow-left"></i> Volver
        </a>
    </div>
</div>

<div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
    
    <!-- Columna Principal: Productos -->
    <div class="lg:col-span-2 bg-white rounded-2xl shadow p-6 border border-gray-100">
        <h3 class="font-semibold text-gray-800 mb-4 flex items-center gap-2 text-lg">
            <i class="fas fa-boxes text-amber-500"></i> Productos Adquiridos
        </h3>
        
        <div class="overflow-x-auto rounded-xl border border-gray-100 shadow-sm">
            <table class="min-w-full divide-y divide-gray-200 text-sm">
                <thead class="bg-gray-50 text-xs text-gray-500 uppercase tracking-wider">
                    <tr>
                        <th class="px-4 py-3 text-left">Producto</th>
                        <th class="px-4 py-3 text-right">Cantidad</th>
                        <th class="px-4 py-3 text-right">P. Unit Compra</th>
                        <th class="px-4 py-3 text-right">Subtotal</th>
                    </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-100">
                    <c:forEach var="d" items="${c.detalles}">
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
                        <td colspan="3" class="px-4 py-3.5 text-right text-gray-700">TOTAL COMPRA</td>
                        <td class="px-4 py-3.5 text-right text-lg text-amber-700">${c.totalFormateado}</td>
                    </tr>
                </tfoot>
            </table>
        </div>
    </div>

    <!-- Columna Lateral: Información Proveedor/Ticket -->
    <div class="space-y-6">
        <div class="bg-white rounded-2xl shadow p-6 border border-gray-100">
            <h3 class="font-semibold text-gray-800 mb-4 flex items-center gap-2 text-lg">
                <i class="fas fa-info-circle text-blue-500"></i> Informaci&oacute;n General
            </h3>
            
            <dl class="divide-y divide-gray-100 text-sm">
                <div class="flex justify-between py-3">
                    <dt class="text-gray-500">Estado:</dt>
                    <dd>
                        <c:choose>
                            <c:when test="${c.estado.valor == 'activo'}">
                                <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-green-100 text-green-800">
                                    Activo
                                </span>
                            </c:when>
                            <c:otherwise>
                                <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-red-100 text-red-800">
                                    Anulado
                                </span>
                            </c:otherwise>
                        </c:choose>
                    </dd>
                </div>
                <div class="flex justify-between py-3">
                    <dt class="text-gray-500">Proveedor:</dt>
                    <dd class="font-bold text-gray-900">${empty c.proveedor ? '—' : c.proveedor.nombre}</dd>
                </div>
                <div class="flex justify-between py-3">
                    <dt class="text-gray-500">Comprador (Usuario):</dt>
                    <dd class="font-medium text-gray-900">${empty c.usuario ? '—' : c.usuario.name}</dd>
                </div>
                <div class="flex justify-between py-3">
                    <dt class="text-gray-500">Fecha y Hora:</dt>
                    <dd class="font-medium text-gray-900">${c.fecha.toString().replace('T', ' ')}</dd>
                </div>
            </dl>
        </div>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
