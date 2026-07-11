<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Detalle de Compra" scope="request" />
<c:set var="c" value="${requestScope.compra}" />
<%@ include file="../layout/header.jsp" %>

<div class="flex items-center justify-between mb-6">
    <div>
        <h2 class="text-2xl font-bold text-gray-800">Compra #${c.id}</h2>
        <p class="text-sm text-gray-500">${c.fecha.toString().replace('T', ' ')}</p>
    </div>
    <a href="${ctx}/compras?accion=listar" class="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg"><i class="fas fa-arrow-left mr-1"></i> Volver</a>
</div>

<div class="grid grid-cols-1 lg:grid-cols-3 gap-4">
    <div class="lg:col-span-2 bg-white rounded-xl shadow p-6">
        <h3 class="font-semibold mb-3">Productos</h3>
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
                <c:forEach var="d" items="${c.detalles}">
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
                    <td class="px-3 py-2 text-right font-bold text-lg text-amber-700">${c.totalFormateado}</td>
                </tr>
            </tfoot>
        </table>
    </div>
    <div class="bg-white rounded-xl shadow p-6">
        <h3 class="font-semibold mb-3">Información</h3>
        <dl class="space-y-2 text-sm">
            <div class="flex justify-between"><dt class="text-gray-500">Estado:</dt>
                <dd><span class="px-2 py-0.5 rounded-full text-xs font-medium ${c.estado.valor == 'activo' ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'}">${c.estado.valor}</span></dd>
            </div>
            <div class="flex justify-between"><dt class="text-gray-500">Proveedor:</dt><dd>${empty c.proveedor ? '—' : c.proveedor.nombre}</dd></div>
            <div class="flex justify-between"><dt class="text-gray-500">Usuario:</dt><dd>${empty c.usuario ? '—' : c.usuario.name}</dd></div>
            <div class="flex justify-between"><dt class="text-gray-500">Fecha:</dt><dd>${c.fecha.toString().replace('T', ' ')}</dd></div>
        </dl>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
