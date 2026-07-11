<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Reportes" scope="request" />
<%@ include file="../layout/header.jsp" %>

<div class="mb-6">
    <h2 class="text-2xl font-bold text-gray-800">Centro de Reportes</h2>
    <p class="text-sm text-gray-500">Análisis de ventas, compras y ganancias</p>
</div>

<div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
    <a href="${ctx}/reportes?tipo=ventas" class="block bg-white rounded-xl shadow p-6 hover:shadow-lg transition">
        <div class="w-12 h-12 bg-blue-50 rounded-full flex items-center justify-center mb-3">
            <i class="fas fa-chart-bar text-blue-500 text-xl"></i>
        </div>
        <h3 class="font-semibold text-gray-800">Reporte de Ventas</h3>
        <p class="text-sm text-gray-500 mt-1">Ventas por período, método de pago, productos más vendidos</p>
    </a>
    <a href="${ctx}/reportes?tipo=compras" class="block bg-white rounded-xl shadow p-6 hover:shadow-lg transition">
        <div class="w-12 h-12 bg-amber-50 rounded-full flex items-center justify-center mb-3">
            <i class="fas fa-chart-area text-amber-500 text-xl"></i>
        </div>
        <h3 class="font-semibold text-gray-800">Reporte de Compras</h3>
        <p class="text-sm text-gray-500 mt-1">Compras por proveedor y producto</p>
    </a>
    <a href="${ctx}/reportes?tipo=ganancias" class="block bg-white rounded-xl shadow p-6 hover:shadow-lg transition">
        <div class="w-12 h-12 bg-green-50 rounded-full flex items-center justify-center mb-3">
            <i class="fas fa-dollar-sign text-green-500 text-xl"></i>
        </div>
        <h3 class="font-semibold text-gray-800">Ganancias</h3>
        <p class="text-sm text-gray-500 mt-1">Análisis de ingresos, costos y ganancia bruta</p>
    </a>
    <a href="${ctx}/reportes?tipo=inventario" class="block bg-white rounded-xl shadow p-6 hover:shadow-lg transition">
        <div class="w-12 h-12 bg-purple-50 rounded-full flex items-center justify-center mb-3">
            <i class="fas fa-warehouse text-purple-500 text-xl"></i>
        </div>
        <h3 class="font-semibold text-gray-800">Inventario</h3>
        <p class="text-sm text-gray-500 mt-1">Stock crítico y productos sin stock</p>
    </a>
</div>

<%@ include file="../layout/footer.jsp" %>
