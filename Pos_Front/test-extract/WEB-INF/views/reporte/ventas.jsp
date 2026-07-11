<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Reporte de Ventas" scope="request" />
<c:set var="data" value="${requestScope.data}" />
<%@ include file="../layout/header.jsp" %>

<div class="flex items-center justify-between mb-6">
    <div>
        <h2 class="text-2xl font-bold text-gray-800">Reporte de Ventas</h2>
        <p class="text-sm text-gray-500">Período: ${data.fechaInicio.toString().substring(0,10)} - ${data.fechaFin.toString().substring(0,10)}</p>
    </div>
    <a href="${ctx}/reportes?accion=exportar&tipo=ventas&fecha_inicio=${data.fechaInicio.toString().substring(0,10)}&fecha_fin=${data.fechaFin.toString().substring(0,10)}"
       class="inline-flex items-center gap-2 px-4 py-2 bg-red-50 text-red-600 rounded-lg hover:bg-red-100">
        <i class="fas fa-file-pdf"></i> Exportar PDF
    </a>
</div>

<form method="GET" action="${ctx}/reportes" class="bg-white rounded-xl shadow p-4 mb-6 grid grid-cols-1 sm:grid-cols-4 gap-3">
    <input type="hidden" name="tipo" value="ventas">
    <input type="date" name="fecha_inicio" value="${param.fecha_inicio}" class="px-3 py-2 border rounded-lg">
    <input type="date" name="fecha_fin" value="${param.fecha_fin}" class="px-3 py-2 border rounded-lg">
    <select name="periodo" class="px-3 py-2 border rounded-lg">
        <option value="diario" ${param.periodo == 'diario' || empty param.periodo ? 'selected' : ''}>Diario</option>
        <option value="semanal" ${param.periodo == 'semanal' ? 'selected' : ''}>Semanal</option>
        <option value="mensual" ${param.periodo == 'mensual' ? 'selected' : ''}>Mensual</option>
    </select>
    <button type="submit" class="px-4 py-2 bg-gray-700 text-white rounded-lg"><i class="fas fa-search"></i> Generar</button>
</form>

<!-- Resumen -->
<div class="grid grid-cols-1 sm:grid-cols-4 gap-4 mb-6">
    <div class="bg-white rounded-xl shadow p-4 border-l-4 border-blue-500">
        <p class="text-sm text-gray-500">Total ventas</p>
        <p class="text-2xl font-bold">S/ ${data.totalVentas}</p>
    </div>
    <div class="bg-white rounded-xl shadow p-4 border-l-4 border-red-500">
        <p class="text-sm text-gray-500">Devoluciones</p>
        <p class="text-2xl font-bold text-red-600">S/ ${data.totalDevoluciones}</p>
    </div>
    <div class="bg-white rounded-xl shadow p-4 border-l-4 border-green-500">
        <p class="text-sm text-gray-500">Ventas netas</p>
        <p class="text-2xl font-bold text-green-700">S/ ${data.ventasNetas}</p>
    </div>
    <div class="bg-white rounded-xl shadow p-4 border-l-4 border-amber-500">
        <p class="text-sm text-gray-500">Transacciones</p>
        <p class="text-2xl font-bold">${data.totalTransacciones}</p>
    </div>
</div>

<!-- Productos más vendidos -->
<div class="bg-white rounded-xl shadow p-6 mb-6">
    <h3 class="text-lg font-semibold mb-3">Productos más vendidos</h3>
    <table class="min-w-full">
        <thead class="bg-gray-50"><tr><th class="px-3 py-2 text-left text-xs">Producto</th><th class="px-3 py-2 text-right text-xs">Cantidad</th><th class="px-3 py-2 text-right text-xs">Ingresos</th></tr></thead>
        <tbody class="divide-y">
            <c:forEach var="p" items="${data.productosMasVendidos}">
                <tr>
                    <td class="px-3 py-2 text-sm">${empty p.producto ? '—' : p.producto.nombre}</td>
                    <td class="px-3 py-2 text-sm text-right">${p.totalVendido}</td>
                    <td class="px-3 py-2 text-sm text-right font-medium text-green-700">S/ ${p.totalIngresos}</td>
                </tr>
            </c:forEach>
            <c:if test="${empty data.productosMasVendidos}"><tr><td colspan="3" class="text-center py-4 text-gray-500">Sin datos</td></tr></c:if>
        </tbody>
    </table>
</div>

<!-- Ventas por método de pago -->
<div class="bg-white rounded-xl shadow p-6">
    <h3 class="text-lg font-semibold mb-3">Ventas por método de pago</h3>
    <table class="min-w-full">
        <thead class="bg-gray-50"><tr><th class="px-3 py-2 text-left text-xs">Método</th><th class="px-3 py-2 text-right text-xs">Cantidad</th><th class="px-3 py-2 text-right text-xs">Total</th></tr></thead>
        <tbody class="divide-y">
            <c:forEach var="entry" items="${data.ventasPorMetodo}">
                <tr>
                    <td class="px-3 py-2 text-sm capitalize">${entry.key}</td>
                    <td class="px-3 py-2 text-sm text-right">${entry.value.cantidad}</td>
                    <td class="px-3 py-2 text-sm text-right font-medium">S/ ${entry.value.total}</td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>

<%@ include file="../layout/footer.jsp" %>
