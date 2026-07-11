<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Reporte de Ganancias" scope="request" />
<c:set var="data" value="${requestScope.data}" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     REPORTE DE GANANCIAS
     Migrado desde el diseño Laravel blade:
     - Cabecera con botón de exportación PDF destacado
     - Filtros de fecha y periodicidad en verde suave
     - Resumen de métricas (Ingresos, Costos, Ganancia bruta y Margen de ganancia)
     - Tabla detallada de ganancia por producto y ganancia por período
     ============================================================ --%>

<div class="flex flex-col sm:flex-row sm:items-center sm:justify-between mb-6 gap-3 animate-fade-in">
    <div>
        <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
            <i class="fas fa-dollar-sign text-green-600"></i> Reporte de Ganancias
        </h1>
        <p class="text-sm text-gray-500 mt-1">Per&iacute;odo: ${empty param.fecha_inicio ? 'Inicial' : param.fecha_inicio} - ${empty param.fecha_fin ? 'Actual' : param.fecha_fin}</p>
    </div>
    <div class="flex flex-wrap items-center gap-3">
        <a href="${ctx}/reportes"
           class="inline-flex items-center gap-2 px-4 py-2.5 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 transition font-medium text-sm shadow">
            <i class="fas fa-arrow-left"></i> Volver a Reportes
        </a>
        <a href="${ctx}/reportes?accion=exportar&tipo=ganancias&fecha_inicio=${param.fecha_inicio}&fecha_fin=${param.fecha_fin}"
           class="inline-flex items-center gap-2 px-4 py-2.5 bg-red-600 text-white rounded-lg hover:bg-red-700 transition font-medium text-sm shadow">
            <i class="fas fa-file-pdf"></i> Exportar PDF
        </a>
    </div>
</div>


<!-- Filtros -->
<div class="bg-green-50/50 p-4 rounded-xl mb-6 border border-green-100 animate-fade-in">
    <form method="GET" action="${ctx}/reportes" class="grid grid-cols-1 sm:grid-cols-4 gap-4 items-end">
        <input type="hidden" name="tipo" value="ganancias">
        <div>
            <label class="block text-xs font-semibold text-green-800 mb-1">Fecha Inicio</label>
            <input type="date" name="fecha_inicio" value="${param.fecha_inicio}" 
                   class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 outline-none text-sm bg-white">
        </div>
        <div>
            <label class="block text-xs font-semibold text-green-800 mb-1">Fecha Fin</label>
            <input type="date" name="fecha_fin" value="${param.fecha_fin}" 
                   class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 outline-none text-sm bg-white">
        </div>
        <div>
            <label class="block text-xs font-semibold text-green-800 mb-1">Periodicidad</label>
            <select name="periodo" class="w-full px-3 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 outline-none text-sm bg-white">
                <option value="diario" ${param.periodo == 'diario' || empty param.periodo ? 'selected' : ''}>Diario</option>
                <option value="semanal" ${param.periodo == 'semanal' ? 'selected' : ''}>Semanal</option>
                <option value="mensual" ${param.periodo == 'mensual' ? 'selected' : ''}>Mensual</option>
            </select>
        </div>
        <button type="submit" class="w-full py-2.5 bg-green-600 text-white rounded-lg hover:bg-green-700 transition font-medium text-sm shadow flex items-center justify-center gap-1">
            <i class="fas fa-sync-alt"></i> Generar
        </button>
    </form>
</div>

<!-- Resumen de Métricas -->
<div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 mb-8 animate-fade-in">
    <div class="bg-white rounded-2xl shadow p-5 border-l-4 border-blue-500">
        <p class="text-sm font-medium text-gray-400 uppercase">Ingresos Totales</p>
        <p class="text-2xl font-bold text-blue-600 mt-1">S/ ${data.ingresos}</p>
    </div>
    <div class="bg-white rounded-2xl shadow p-5 border-l-4 border-red-500">
        <p class="text-sm font-medium text-gray-400 uppercase">Costos Totales</p>
        <p class="text-2xl font-bold text-red-600 mt-1">S/ ${data.costos}</p>
    </div>
    <div class="bg-white rounded-2xl shadow p-5 border-l-4 border-green-500">
        <p class="text-sm font-medium text-gray-400 uppercase">Ganancia Bruta</p>
        <p class="text-2xl font-bold text-green-700 mt-1">S/ ${data.gananciaBruta}</p>
    </div>
    <div class="bg-white rounded-2xl shadow p-5 border-l-4 border-amber-500">
        <p class="text-sm font-medium text-gray-400 uppercase">Margen de Utilidad</p>
        <p class="text-2xl font-bold text-amber-600 mt-1">${data.margenGanancia}%</p>
    </div>
</div>

<div class="grid grid-cols-1 lg:grid-cols-2 gap-8 animate-fade-in mb-8">
    
    <!-- Ganancia por Producto -->
    <div class="bg-white rounded-2xl shadow p-6 border border-gray-100">
        <h3 class="text-lg font-bold text-gray-800 mb-4 flex items-center gap-2">
            <i class="fas fa-boxes text-green-600"></i> Ganancia por Producto
        </h3>
        <div class="overflow-x-auto rounded-xl border border-gray-100 shadow-sm">
            <table class="min-w-full divide-y divide-gray-200 text-sm">
                <thead class="bg-gray-50 text-xs text-gray-500 uppercase tracking-wider">
                    <tr>
                        <th class="px-4 py-3 text-left">Producto</th>
                        <th class="px-4 py-3 text-right">Cantidad</th>
                        <th class="px-4 py-3 text-right">Ingresos</th>
                        <th class="px-4 py-3 text-right">Costos</th>
                        <th class="px-4 py-3 text-right">Ganancia</th>
                        <th class="px-4 py-3 text-right">Margen</th>
                    </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-100">
                    <c:forEach var="row" items="${data.analisisProductos}">
                        <tr class="hover:bg-gray-50/50 transition">
                            <td class="px-4 py-3.5 text-gray-900 font-semibold">${empty row.producto ? '—' : row.producto.nombre}</td>
                            <td class="px-4 py-3.5 text-right text-gray-700">${row.cantidadVendida}</td>
                            <td class="px-4 py-3.5 text-right text-gray-600">S/ ${row.ingresos}</td>
                            <td class="px-4 py-3.5 text-right text-gray-600">S/ ${row.costos}</td>
                            <td class="px-4 py-3.5 text-right font-bold text-green-700">S/ ${row.ganancia}</td>
                            <td class="px-4 py-3.5 text-right font-bold text-amber-600">${row.margen}%</td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty data.analisisProductos}">
                        <tr>
                            <td colspan="6" class="px-4 py-8 text-center text-gray-400">Sin datos de productos en este rango</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <!-- Ganancia por Período -->
    <div class="bg-white rounded-2xl shadow p-6 border border-gray-100">
        <h3 class="text-lg font-bold text-gray-800 mb-4 flex items-center gap-2">
            <i class="fas fa-calendar-alt text-blue-500"></i> Ganancia por Per&iacute;odo
        </h3>
        <div class="overflow-x-auto rounded-xl border border-gray-100 shadow-sm">
            <table class="min-w-full divide-y divide-gray-200 text-sm">
                <thead class="bg-gray-50 text-xs text-gray-500 uppercase tracking-wider">
                    <tr>
                        <th class="px-4 py-3 text-left">Per&iacute;odo</th>
                        <th class="px-4 py-3 text-right">Ingresos</th>
                        <th class="px-4 py-3 text-right">Costos</th>
                        <th class="px-4 py-3 text-right">Ganancia</th>
                    </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-100">
                    <c:forEach var="entry" items="${data.gananciaPorPeriodo}">
                        <tr class="hover:bg-gray-50/50 transition">
                            <td class="px-4 py-3.5 text-gray-900 font-semibold">${entry.key}</td>
                            <td class="px-4 py-3.5 text-right text-gray-700">S/ ${entry.value.ingresos}</td>
                            <td class="px-4 py-3.5 text-right text-gray-600">S/ ${entry.value.costos}</td>
                            <td class="px-4 py-3.5 text-right font-bold ${entry.value.ganancia >= 0 ? 'text-green-700' : 'text-red-700'}">S/ ${entry.value.ganancia}</td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty data.gananciaPorPeriodo}">
                        <tr>
                            <td colspan="4" class="px-4 py-8 text-center text-gray-400">Sin datos registrados</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
