<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Reporte de Compras" scope="request" />
<c:set var="data" value="${requestScope.data}" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     REPORTE DE COMPRAS
     Migrado desde el diseño Laravel blade:
     - Cabecera con botón de exportación PDF destacado
     - Filtros de fechas en ámbar suave
     - Resumen de métricas (Compras totales, transacciones y promedio de compra)
     - Listado de compras por proveedor y productos más comprados
     ============================================================ --%>

<div class="flex flex-col sm:flex-row sm:items-center sm:justify-between mb-6 gap-3 animate-fade-in">
    <div>
        <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
            <i class="fas fa-chart-area text-amber-500"></i> Reporte de Compras
        </h1>
        <p class="text-sm text-gray-500 mt-1">Per&iacute;odo: ${empty param.fecha_inicio ? 'Inicial' : param.fecha_inicio} - ${empty param.fecha_fin ? 'Actual' : param.fecha_fin}</p>
    </div>
    <div class="flex flex-wrap items-center gap-3">
        <a href="${ctx}/reportes"
           class="inline-flex items-center gap-2 px-4 py-2.5 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 transition font-medium text-sm shadow">
            <i class="fas fa-arrow-left"></i> Volver a Reportes
        </a>
        <a href="${ctx}/reportes?accion=exportar&tipo=compras&fecha_inicio=${param.fecha_inicio}&fecha_fin=${param.fecha_fin}"
           class="inline-flex items-center gap-2 px-4 py-2.5 bg-red-600 text-white rounded-lg hover:bg-red-700 transition font-medium text-sm shadow">
            <i class="fas fa-file-pdf"></i> Exportar PDF
        </a>
    </div>
</div>


<!-- Filtros -->
<div class="bg-amber-50/50 p-4 rounded-xl mb-6 border border-amber-100 animate-fade-in">
    <form method="GET" action="${ctx}/reportes" class="grid grid-cols-1 sm:grid-cols-3 gap-4 items-end">
        <input type="hidden" name="tipo" value="compras">
        <div>
            <label class="block text-xs font-semibold text-amber-800 mb-1">Fecha Inicio</label>
            <input type="date" name="fecha_inicio" value="${param.fecha_inicio}" 
                   class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 outline-none text-sm bg-white">
        </div>
        <div>
            <label class="block text-xs font-semibold text-amber-800 mb-1">Fecha Fin</label>
            <input type="date" name="fecha_fin" value="${param.fecha_fin}" 
                   class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 outline-none text-sm bg-white">
        </div>
        <button type="submit" class="w-full py-2.5 bg-amber-600 text-white rounded-lg hover:bg-amber-700 transition font-medium text-sm shadow flex items-center justify-center gap-1">
            <i class="fas fa-sync-alt"></i> Generar
        </button>
    </form>
</div>

<!-- Resumen de Métricas -->
<div class="grid grid-cols-1 sm:grid-cols-3 gap-6 mb-8 animate-fade-in">
    <div class="bg-white rounded-2xl shadow p-5 border-l-4 border-amber-500">
        <p class="text-sm font-medium text-gray-400 uppercase">Total Compras</p>
        <p class="text-2xl font-bold text-gray-900 mt-1">S/ ${data.totalCompras}</p>
    </div>
    <div class="bg-white rounded-2xl shadow p-5 border-l-4 border-blue-500">
        <p class="text-sm font-medium text-gray-400 uppercase">Transacciones</p>
        <p class="text-2xl font-bold text-gray-900 mt-1">${data.totalTransacciones}</p>
    </div>
    <div class="bg-white rounded-2xl shadow p-5 border-l-4 border-green-500">
        <p class="text-sm font-medium text-gray-400 uppercase">Gasto Promedio</p>
        <p class="text-2xl font-bold text-green-700 mt-1">S/ ${data.promedioCompra}</p>
    </div>
</div>

<div class="grid grid-cols-1 lg:grid-cols-2 gap-8 animate-fade-in">
    
    <!-- Compras por Proveedor -->
    <div class="bg-white rounded-2xl shadow p-6 border border-gray-100">
        <h3 class="text-lg font-bold text-gray-800 mb-4 flex items-center gap-2">
            <i class="fas fa-handshake text-amber-500"></i> Compras por Proveedor
        </h3>
        <div class="overflow-x-auto rounded-xl border border-gray-100 shadow-sm">
            <table class="min-w-full divide-y divide-gray-200 text-sm">
                <thead class="bg-gray-50 text-xs text-gray-500 uppercase tracking-wider">
                    <tr>
                        <th class="px-4 py-3 text-left">Proveedor</th>
                        <th class="px-4 py-3 text-right">Cant. Compras</th>
                        <th class="px-4 py-3 text-right">Monto Total</th>
                    </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-100">
                    <c:forEach var="row" items="${data.comprasPorProveedor}">
                        <tr class="hover:bg-gray-50/50 transition">
                            <td class="px-4 py-3.5 text-gray-900 font-semibold">${row[0]}</td>
                            <td class="px-4 py-3.5 text-right font-bold text-gray-800">${row[2]}</td>
                            <td class="px-4 py-3.5 text-right font-bold text-amber-700">S/ ${row[1]}</td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty data.comprasPorProveedor}">
                        <tr>
                            <td colspan="3" class="px-4 py-8 text-center text-gray-400">Sin datos de compras registradas</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <!-- Productos más comprados -->
    <div class="bg-white rounded-2xl shadow p-6 border border-gray-100">
        <h3 class="text-lg font-bold text-gray-800 mb-4 flex items-center gap-2">
            <i class="fas fa-boxes text-blue-500"></i> Productos M&aacute;s Comprados
        </h3>
        <div class="overflow-x-auto rounded-xl border border-gray-100 shadow-sm">
            <table class="min-w-full divide-y divide-gray-200 text-sm">
                <thead class="bg-gray-50 text-xs text-gray-500 uppercase tracking-wider">
                    <tr>
                        <th class="px-4 py-3 text-left">Producto</th>
                        <th class="px-4 py-3 text-right">Cantidad Adquirida</th>
                    </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-100">
                    <c:forEach var="p" items="${data.productosMasComprados}">
                        <tr class="hover:bg-gray-50/50 transition">
                            <td class="px-4 py-3.5 text-gray-900 font-semibold">${empty p.producto ? '—' : p.producto.nombre}</td>
                            <td class="px-4 py-3.5 text-right font-bold text-blue-700">${p.totalComprado}</td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty data.productosMasComprados}">
                        <tr>
                            <td colspan="2" class="px-4 py-8 text-center text-gray-400">Sin datos de productos comprados</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
