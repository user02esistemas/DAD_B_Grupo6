<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Reporte de Ventas" scope="request" />
<c:set var="data" value="${requestScope.data}" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     REPORTE DE VENTAS
     Migrado desde el diseño Laravel blade:
     - Cabecera premium con botón de exportación a PDF destacado
     - Filtros de fechas y periodicidad con diseño estilizado
     - Grid de resumen de métricas (Ventas brutas, devoluciones, netas y transacciones)
     - Listado de productos más vendidos y distribución por métodos de pago
     ============================================================ --%>

<div class="flex flex-col sm:flex-row sm:items-center sm:justify-between mb-6 gap-3 animate-fade-in">
    <div>
        <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
            <i class="fas fa-chart-bar text-blue-500"></i> Reporte de Ventas
        </h1>
        <p class="text-sm text-gray-500 mt-1">Per&iacute;odo: ${data.fechaInicio.toString().substring(0,10)} - ${data.fechaFin.toString().substring(0,10)}</p>
    </div>
    <div class="flex flex-wrap items-center gap-3">
        <a href="${ctx}/reportes"
           class="inline-flex items-center gap-2 px-4 py-2.5 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 transition font-medium text-sm shadow">
            <i class="fas fa-arrow-left"></i> Volver a Reportes
        </a>
        <a href="${ctx}/reportes?accion=exportar&tipo=ventas&fecha_inicio=${data.fechaInicio.toString().substring(0,10)}&fecha_fin=${data.fechaFin.toString().substring(0,10)}"
           class="inline-flex items-center gap-2 px-4 py-2.5 bg-red-600 text-white rounded-lg hover:bg-red-700 transition font-medium text-sm shadow">
            <i class="fas fa-file-pdf"></i> Exportar PDF
        </a>
    </div>
</div>


<!-- Filtros -->
<div class="bg-blue-50/50 p-4 rounded-xl mb-6 border border-blue-100 animate-fade-in">
    <form method="GET" action="${ctx}/reportes" class="grid grid-cols-1 sm:grid-cols-4 gap-4 items-end">
        <input type="hidden" name="tipo" value="ventas">
        <div>
            <label class="block text-xs font-semibold text-blue-800 mb-1">Fecha Inicio</label>
            <input type="date" name="fecha_inicio" value="${param.fecha_inicio}" 
                   class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none text-sm bg-white">
        </div>
        <div>
            <label class="block text-xs font-semibold text-blue-800 mb-1">Fecha Fin</label>
            <input type="date" name="fecha_fin" value="${param.fecha_fin}" 
                   class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none text-sm bg-white">
        </div>
        <div>
            <label class="block text-xs font-semibold text-blue-800 mb-1">Periodicidad</label>
            <select name="periodo" class="w-full px-3 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none text-sm bg-white">
                <option value="diario" ${param.periodo == 'diario' || empty param.periodo ? 'selected' : ''}>Diario</option>
                <option value="semanal" ${param.periodo == 'semanal' ? 'selected' : ''}>Semanal</option>
                <option value="mensual" ${param.periodo == 'mensual' ? 'selected' : ''}>Mensual</option>
            </select>
        </div>
        <button type="submit" class="w-full py-2.5 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition font-medium text-sm shadow flex items-center justify-center gap-1">
            <i class="fas fa-sync-alt"></i> Generar
        </button>
    </form>
</div>

<!-- Grid de Resumen -->
<div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 mb-8 animate-fade-in">
    <div class="bg-white rounded-2xl shadow p-5 border-l-4 border-blue-500">
        <p class="text-sm font-medium text-gray-400 uppercase">Total Ventas</p>
        <p class="text-2xl font-bold text-gray-900 mt-1">S/ ${data.totalVentas}</p>
    </div>
    <div class="bg-white rounded-2xl shadow p-5 border-l-4 border-red-500">
        <p class="text-sm font-medium text-gray-400 uppercase">Devoluciones</p>
        <p class="text-2xl font-bold text-red-600 mt-1">S/ ${data.totalDevoluciones}</p>
    </div>
    <div class="bg-white rounded-2xl shadow p-5 border-l-4 border-green-500">
        <p class="text-sm font-medium text-gray-400 uppercase">Ventas Netas</p>
        <p class="text-2xl font-bold text-green-700 mt-1">S/ ${data.ventasNetas}</p>
    </div>
    <div class="bg-white rounded-2xl shadow p-5 border-l-4 border-amber-500">
        <p class="text-sm font-medium text-gray-400 uppercase">Transacciones</p>
        <p class="text-2xl font-bold text-gray-900 mt-1">${data.totalTransacciones}</p>
    </div>
</div>

<div class="grid grid-cols-1 lg:grid-cols-2 gap-8 animate-fade-in">
    
    <!-- Productos más vendidos -->
    <div class="bg-white rounded-2xl shadow p-6 border border-gray-100">
        <h3 class="text-lg font-bold text-gray-800 mb-4 flex items-center gap-2">
            <i class="fas fa-crown text-amber-500"></i> Productos M&aacute;s Vendidos
        </h3>
        <div class="overflow-x-auto rounded-xl border border-gray-100 shadow-sm">
            <table class="min-w-full divide-y divide-gray-200 text-sm">
                <thead class="bg-gray-50 text-xs text-gray-500 uppercase tracking-wider">
                    <tr>
                        <th class="px-4 py-3 text-left">Producto</th>
                        <th class="px-4 py-3 text-right">Cant. Vendida</th>
                        <th class="px-4 py-3 text-right">Ingresos</th>
                    </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-100">
                    <c:forEach var="p" items="${data.productosMasVendidos}">
                        <tr class="hover:bg-gray-50/50 transition">
                            <td class="px-4 py-3.5 text-gray-900 font-medium">${empty p.producto ? '—' : p.producto.nombre}</td>
                            <td class="px-4 py-3.5 text-right font-bold text-gray-800">${p.totalVendido}</td>
                            <td class="px-4 py-3.5 text-right font-bold text-green-700">S/ ${p.totalIngresos}</td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty data.productosMasVendidos}">
                        <tr>
                            <td colspan="3" class="px-4 py-8 text-center text-gray-400">Sin datos de ventas en este rango</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <!-- Ventas por método de pago -->
    <div class="bg-white rounded-2xl shadow p-6 border border-gray-100">
        <h3 class="text-lg font-bold text-gray-800 mb-4 flex items-center gap-2">
            <i class="fas fa-credit-card text-blue-500"></i> Distribuci&oacute;n por M&eacute;todo de Pago
        </h3>
        <div class="overflow-x-auto rounded-xl border border-gray-100 shadow-sm">
            <table class="min-w-full divide-y divide-gray-200 text-sm">
                <thead class="bg-gray-50 text-xs text-gray-500 uppercase tracking-wider">
                    <tr>
                        <th class="px-4 py-3 text-left">M&eacute;todo de Pago</th>
                        <th class="px-4 py-3 text-right">Nro Transacciones</th>
                        <th class="px-4 py-3 text-right">Total Acumulado</th>
                    </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-100">
                    <c:forEach var="entry" items="${data.ventasPorMetodo}">
                        <tr class="hover:bg-gray-50/50 transition">
                            <td class="px-4 py-3.5 text-gray-900 font-semibold capitalize">${entry.key}</td>
                            <td class="px-4 py-3.5 text-right font-bold text-gray-800">${entry.value.cantidad}</td>
                            <td class="px-4 py-3.5 text-right font-bold text-blue-700">S/ ${entry.value.total}</td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty data.ventasPorMetodo}">
                        <tr>
                            <td colspan="3" class="px-4 py-8 text-center text-gray-400">Sin transacciones registradas</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
