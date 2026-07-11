<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Reporte de Ganancias" scope="request" />
<c:set var="data" value="${requestScope.data}" />
<%@ include file="../layout/header.jsp" %>

<div class="flex items-center justify-between mb-6">
    <h2 class="text-2xl font-bold text-gray-800">Reporte de Ganancias</h2>
    <a href="${ctx}/reportes?accion=exportar&tipo=ganancias&fecha_inicio=${param.fecha_inicio}&fecha_fin=${param.fecha_fin}"
       class="px-4 py-2 bg-red-50 text-red-600 rounded-lg"><i class="fas fa-file-pdf"></i> Exportar PDF</a>
</div>

<form method="GET" action="${ctx}/reportes" class="bg-white rounded-xl shadow p-4 mb-6 grid grid-cols-1 sm:grid-cols-4 gap-3">
    <input type="hidden" name="tipo" value="ganancias">
    <input type="date" name="fecha_inicio" value="${param.fecha_inicio}" class="px-3 py-2 border rounded-lg">
    <input type="date" name="fecha_fin" value="${param.fecha_fin}" class="px-3 py-2 border rounded-lg">
    <select name="periodo" class="px-3 py-2 border rounded-lg">
        <option value="diario" ${param.periodo == 'diario' || empty param.periodo ? 'selected' : ''}>Diario</option>
        <option value="semanal" ${param.periodo == 'semanal' ? 'selected' : ''}>Semanal</option>
        <option value="mensual" ${param.periodo == 'mensual' ? 'selected' : ''}>Mensual</option>
    </select>
    <button type="submit" class="px-4 py-2 bg-gray-700 text-white rounded-lg">Generar</button>
</form>

<div class="grid grid-cols-1 sm:grid-cols-4 gap-4 mb-6">
    <div class="bg-white rounded-xl shadow p-4 border-l-4 border-blue-500">
        <p class="text-sm text-gray-500">Ingresos</p><p class="text-2xl font-bold text-blue-600">S/ ${data.ingresos}</p>
    </div>
    <div class="bg-white rounded-xl shadow p-4 border-l-4 border-red-500">
        <p class="text-sm text-gray-500">Costos</p><p class="text-2xl font-bold text-red-600">S/ ${data.costos}</p>
    </div>
    <div class="bg-white rounded-xl shadow p-4 border-l-4 border-green-500">
        <p class="text-sm text-gray-500">Ganancia bruta</p><p class="text-2xl font-bold text-green-700">S/ ${data.gananciaBruta}</p>
    </div>
    <div class="bg-white rounded-xl shadow p-4 border-l-4 border-amber-500">
        <p class="text-sm text-gray-500">Margen</p><p class="text-2xl font-bold text-amber-600">${data.margenGanancia}%</p>
    </div>
</div>

<div class="bg-white rounded-xl shadow p-6 mb-6">
    <h3 class="text-lg font-semibold mb-3">Ganancia por producto</h3>
    <table class="min-w-full">
        <thead class="bg-gray-50">
            <tr>
                <th class="px-3 py-2 text-left text-xs">Producto</th>
                <th class="px-3 py-2 text-right text-xs">Cantidad</th>
                <th class="px-3 py-2 text-right text-xs">Ingresos</th>
                <th class="px-3 py-2 text-right text-xs">Costos</th>
                <th class="px-3 py-2 text-right text-xs">Ganancia</th>
                <th class="px-3 py-2 text-right text-xs">Margen</th>
            </tr>
        </thead>
        <tbody class="divide-y">
            <c:forEach var="row" items="${data.analisisProductos}">
                <tr>
                    <td class="px-3 py-2 text-sm">${empty row.producto ? '—' : row.producto.nombre}</td>
                    <td class="px-3 py-2 text-sm text-right">${row.cantidadVendida}</td>
                    <td class="px-3 py-2 text-sm text-right">S/ ${row.ingresos}</td>
                    <td class="px-3 py-2 text-sm text-right">S/ ${row.costos}</td>
                    <td class="px-3 py-2 text-sm text-right font-medium text-green-700">S/ ${row.ganancia}</td>
                    <td class="px-3 py-2 text-sm text-right">${row.margen}%</td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>

<div class="bg-white rounded-xl shadow p-6">
    <h3 class="text-lg font-semibold mb-3">Ganancia por período</h3>
    <table class="min-w-full">
        <thead class="bg-gray-50"><tr><th class="px-3 py-2 text-left text-xs">Período</th><th class="px-3 py-2 text-right text-xs">Ingresos</th><th class="px-3 py-2 text-right text-xs">Costos</th><th class="px-3 py-2 text-right text-xs">Ganancia</th></tr></thead>
        <tbody class="divide-y">
            <c:forEach var="entry" items="${data.gananciaPorPeriodo}">
                <tr>
                    <td class="px-3 py-2 text-sm">${entry.key}</td>
                    <td class="px-3 py-2 text-sm text-right">S/ ${entry.value.ingresos}</td>
                    <td class="px-3 py-2 text-sm text-right">S/ ${entry.value.costos}</td>
                    <td class="px-3 py-2 text-sm text-right font-medium ${entry.value.ganancia >= 0 ? 'text-green-700' : 'text-red-700'}">S/ ${entry.value.ganancia}</td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>

<%@ include file="../layout/footer.jsp" %>
