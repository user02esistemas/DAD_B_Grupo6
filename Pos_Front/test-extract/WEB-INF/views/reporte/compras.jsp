<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Reporte de Compras" scope="request" />
<c:set var="data" value="${requestScope.data}" />
<%@ include file="../layout/header.jsp" %>

<div class="flex items-center justify-between mb-6">
    <h2 class="text-2xl font-bold text-gray-800">Reporte de Compras</h2>
    <a href="${ctx}/reportes?accion=exportar&tipo=compras&fecha_inicio=${param.fecha_inicio}&fecha_fin=${param.fecha_fin}"
       class="px-4 py-2 bg-red-50 text-red-600 rounded-lg"><i class="fas fa-file-pdf"></i> Exportar PDF</a>
</div>

<form method="GET" action="${ctx}/reportes" class="bg-white rounded-xl shadow p-4 mb-6 grid grid-cols-1 sm:grid-cols-3 gap-3">
    <input type="hidden" name="tipo" value="compras">
    <input type="date" name="fecha_inicio" value="${param.fecha_inicio}" class="px-3 py-2 border rounded-lg">
    <input type="date" name="fecha_fin" value="${param.fecha_fin}" class="px-3 py-2 border rounded-lg">
    <button type="submit" class="px-4 py-2 bg-gray-700 text-white rounded-lg">Generar</button>
</form>

<div class="grid grid-cols-1 sm:grid-cols-3 gap-4 mb-6">
    <div class="bg-white rounded-xl shadow p-4 border-l-4 border-amber-500">
        <p class="text-sm text-gray-500">Total compras</p><p class="text-2xl font-bold">S/ ${data.totalCompras}</p>
    </div>
    <div class="bg-white rounded-xl shadow p-4 border-l-4 border-blue-500">
        <p class="text-sm text-gray-500">Transacciones</p><p class="text-2xl font-bold">${data.totalTransacciones}</p>
    </div>
    <div class="bg-white rounded-xl shadow p-4 border-l-4 border-green-500">
        <p class="text-sm text-gray-500">Promedio</p><p class="text-2xl font-bold">S/ ${data.promedioCompra}</p>
    </div>
</div>

<div class="bg-white rounded-xl shadow p-6 mb-6">
    <h3 class="text-lg font-semibold mb-3">Compras por proveedor</h3>
    <table class="min-w-full">
        <thead class="bg-gray-50"><tr><th class="px-3 py-2 text-left text-xs">Proveedor</th><th class="px-3 py-2 text-right text-xs">Cantidad</th><th class="px-3 py-2 text-right text-xs">Total</th></tr></thead>
        <tbody class="divide-y">
            <c:forEach var="row" items="${data.comprasPorProveedor}">
                <tr><td class="px-3 py-2 text-sm">${row[0]}</td><td class="px-3 py-2 text-sm text-right">${row[2]}</td><td class="px-3 py-2 text-sm text-right font-medium">S/ ${row[1]}</td></tr>
            </c:forEach>
        </tbody>
    </table>
</div>

<div class="bg-white rounded-xl shadow p-6">
    <h3 class="text-lg font-semibold mb-3">Productos más comprados</h3>
    <table class="min-w-full">
        <thead class="bg-gray-50"><tr><th class="px-3 py-2 text-left text-xs">Producto</th><th class="px-3 py-2 text-right text-xs">Cantidad comprada</th></tr></thead>
        <tbody class="divide-y">
            <c:forEach var="p" items="${data.productosMasComprados}">
                <tr><td class="px-3 py-2 text-sm">${empty p.producto ? '—' : p.producto.nombre}</td><td class="px-3 py-2 text-sm text-right">${p.totalComprado}</td></tr>
            </c:forEach>
        </tbody>
    </table>
</div>

<%@ include file="../layout/footer.jsp" %>
