<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Reporte de Inventario" scope="request" />
<c:set var="data" value="${requestScope.data}" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     REPORTE DE INVENTARIO
     Migrado desde el diseño Laravel blade:
     - Cabecera premium en morado/púrpura
     - Grid de 2 columnas: Productos sin Stock (Rojo) y Stock Crítico (Naranja)
     - Tablas con bordes redondeados y tipografía estilizada
     ============================================================ --%>

<div class="flex flex-col sm:flex-row sm:items-center sm:justify-between mb-6 gap-3 animate-fade-in">
    <div>
        <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
            <i class="fas fa-warehouse text-purple-600"></i> Reporte de Inventario
        </h1>
        <p class="text-sm text-gray-500 mt-1">Supervisa en tiempo real la disponibilidad y las alertas de stock cr&iacute;tico de tus productos</p>
    </div>
    <div>
        <a href="${ctx}/reportes"
           class="inline-flex items-center gap-2 px-4 py-2.5 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 transition font-medium text-sm shadow">
            <i class="fas fa-arrow-left"></i> Volver a Reportes
        </a>
    </div>
</div>


<div class="grid grid-cols-1 lg:grid-cols-2 gap-8 animate-fade-in">
    
    <!-- Productos Sin Stock -->
    <div class="bg-white rounded-2xl shadow p-6 border border-gray-100 flex flex-col">
        <h3 class="text-lg font-bold text-red-600 mb-4 flex items-center gap-2">
            <i class="fas fa-times-circle"></i> Productos Sin Stock 
            <span class="bg-red-100 text-red-700 text-xs font-bold px-2 py-0.5 rounded-full">${data.productosSinStock.size()}</span>
        </h3>
        
        <div class="overflow-x-auto rounded-xl border border-gray-100 shadow-sm flex-1">
            <table class="min-w-full divide-y divide-gray-200 text-sm">
                <thead class="bg-gray-50 text-xs text-gray-500 uppercase tracking-wider">
                    <tr>
                        <th class="px-4 py-3 text-left">Producto</th>
                        <th class="px-4 py-3 text-left">Categor&iacute;a</th>
                    </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-100">
                    <c:forEach var="p" items="${data.productosSinStock}">
                        <tr class="hover:bg-red-50/30 transition">
                            <td class="px-4 py-3.5 text-gray-900 font-semibold">${p.nombre}</td>
                            <td class="px-4 py-3.5 text-gray-600">${empty p.categoria ? '—' : p.categoria.nombre}</td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty data.productosSinStock}">
                        <tr>
                            <td colspan="2" class="px-4 py-8 text-center text-gray-400">
                                <div class="flex flex-col items-center py-4">
                                    <i class="fas fa-check-double text-green-500 text-3xl mb-2"></i>
                                    <p class="text-sm font-medium text-green-600">¡Genial! No tienes productos sin stock</p>
                                </div>
                            </td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <!-- Stock Crítico -->
    <div class="bg-white rounded-2xl shadow p-6 border border-gray-100 flex flex-col">
        <h3 class="text-lg font-bold text-amber-600 mb-4 flex items-center gap-2">
            <i class="fas fa-exclamation-triangle"></i> Alertas de Stock Cr&iacute;tico (≤ 10)
            <span class="bg-amber-100 text-amber-700 text-xs font-bold px-2 py-0.5 rounded-full">${data.productosCriticos.size()}</span>
        </h3>
        
        <div class="overflow-x-auto rounded-xl border border-gray-100 shadow-sm flex-1">
            <table class="min-w-full divide-y divide-gray-200 text-sm">
                <thead class="bg-gray-50 text-xs text-gray-500 uppercase tracking-wider">
                    <tr>
                        <th class="px-4 py-3 text-left">Producto</th>
                        <th class="px-4 py-3 text-right">Stock Disponible</th>
                    </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-200">
                    <c:forEach var="p" items="${data.productosCriticos}">
                        <tr class="hover:bg-amber-50/30 transition">
                            <td class="px-4 py-3.5 text-gray-900 font-semibold">${p.nombre}</td>
                            <td class="px-4 py-3.5 text-right font-bold text-amber-700">${p.stock} ${empty p.unidadMedida ? 'und' : p.unidadMedida.abreviatura}</td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty data.productosCriticos}">
                        <tr>
                            <td colspan="2" class="px-4 py-8 text-center text-gray-400">
                                <div class="flex flex-col items-center py-4">
                                    <i class="fas fa-smile text-green-500 text-3xl mb-2"></i>
                                    <p class="text-sm font-medium text-green-600">¡Perfecto! No tienes stock crítico</p>
                                </div>
                            </td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
