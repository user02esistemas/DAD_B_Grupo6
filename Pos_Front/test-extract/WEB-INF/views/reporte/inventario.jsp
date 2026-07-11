<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Reporte de Inventario" scope="request" />
<c:set var="data" value="${requestScope.data}" />
<%@ include file="../layout/header.jsp" %>

<div class="mb-6">
    <h2 class="text-2xl font-bold text-gray-800">Reporte de Inventario</h2>
    <p class="text-sm text-gray-500">Productos sin stock y stock crítico</p>
</div>

<div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
    <div class="bg-white rounded-xl shadow p-6">
        <h3 class="text-lg font-semibold mb-3 text-red-600"><i class="fas fa-times-circle"></i> Productos sin stock (${data.productosSinStock.size()})</h3>
        <table class="min-w-full">
            <thead class="bg-gray-50"><tr><th class="px-3 py-2 text-left text-xs">Producto</th><th class="px-3 py-2 text-left text-xs">Categoría</th></tr></thead>
            <tbody class="divide-y">
                <c:forEach var="p" items="${data.productosSinStock}">
                    <tr>
                        <td class="px-3 py-2 text-sm">${p.nombre}</td>
                        <td class="px-3 py-2 text-sm text-gray-600">${empty p.categoria ? '—' : p.categoria.nombre}</td>
                    </tr>
                </c:forEach>
                <c:if test="${empty data.productosSinStock}"><tr><td colspan="2" class="text-center py-4 text-gray-500">No hay productos sin stock</td></tr></c:if>
            </tbody>
        </table>
    </div>

    <div class="bg-white rounded-xl shadow p-6">
        <h3 class="text-lg font-semibold mb-3 text-amber-600"><i class="fas fa-exclamation-triangle"></i> Stock crítico (≤ 10)</h3>
        <table class="min-w-full">
            <thead class="bg-gray-50"><tr><th class="px-3 py-2 text-left text-xs">Producto</th><th class="px-3 py-2 text-right text-xs">Stock</th></tr></thead>
            <tbody class="divide-y">
                <c:forEach var="p" items="${data.productosCriticos}">
                    <tr>
                        <td class="px-3 py-2 text-sm">${p.nombre}</td>
                        <td class="px-3 py-2 text-sm text-right font-medium text-amber-700">${p.stock} ${empty p.unidadMedida ? 'und' : p.unidadMedida.abreviatura}</td>
                    </tr>
                </c:forEach>
                <c:if test="${empty data.productosCriticos}"><tr><td colspan="2" class="text-center py-4 text-gray-500">Sin productos críticos</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
