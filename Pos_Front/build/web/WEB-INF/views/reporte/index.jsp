<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Reportes" scope="request" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     CENTRO DE REPORTES
     Migrado desde el diseño Laravel blade:
     - Cabecera premium
     - 4 Tarjetas de acceso a reportes con iconos y descripciones claras
     ============================================================ --%>

<div class="mb-6 animate-fade-in">
    <h1 class="text-3xl font-bold text-gray-900">Centro de Reportes</h1>
    <p class="text-sm text-gray-500 mt-1">An&aacute;lisis completo de ventas, compras, ganancias e inventario</p>
</div>

<div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 animate-fade-in">
    
    <!-- Reporte de Ventas -->
    <a href="${ctx}/reportes?tipo=ventas" class="block bg-white rounded-2xl shadow-md p-6 hover:shadow-lg transform hover:-translate-y-1 transition-all duration-300 border border-gray-100 group">
        <div class="w-12 h-12 bg-blue-50 group-hover:bg-blue-100 rounded-2xl flex items-center justify-center mb-4 shadow-inner transition-colors">
            <i class="fas fa-chart-bar text-blue-500 group-hover:text-blue-600 text-2xl"></i>
        </div>
        <h3 class="font-bold text-gray-800 text-lg group-hover:text-blue-600 transition-colors">Reporte de Ventas</h3>
        <p class="text-sm text-gray-500 mt-2 leading-relaxed">Ventas por per&iacute;odo, m&eacute;todo de pago y productos m&aacute;s vendidos.</p>
    </a>

    <!-- Reporte de Compras -->
    <a href="${ctx}/reportes?tipo=compras" class="block bg-white rounded-2xl shadow-md p-6 hover:shadow-lg transform hover:-translate-y-1 transition-all duration-300 border border-gray-100 group">
        <div class="w-12 h-12 bg-amber-50 group-hover:bg-amber-100 rounded-2xl flex items-center justify-center mb-4 shadow-inner transition-colors">
            <i class="fas fa-chart-area text-amber-500 group-hover:text-amber-600 text-2xl"></i>
        </div>
        <h3 class="font-bold text-gray-800 text-lg group-hover:text-amber-600 transition-colors">Reporte de Compras</h3>
        <p class="text-sm text-gray-500 mt-2 leading-relaxed">Registro detallado de compras por proveedor y art&iacute;culos adquiridos.</p>
    </a>

    <!-- Reporte de Ganancias -->
    <a href="${ctx}/reportes?tipo=ganancias" class="block bg-white rounded-2xl shadow-md p-6 hover:shadow-lg transform hover:-translate-y-1 transition-all duration-300 border border-gray-100 group">
        <div class="w-12 h-12 bg-green-50 group-hover:bg-green-100 rounded-2xl flex items-center justify-center mb-4 shadow-inner transition-colors">
            <i class="fas fa-dollar-sign text-green-500 group-hover:text-green-600 text-2xl"></i>
        </div>
        <h3 class="font-bold text-gray-800 text-lg group-hover:text-green-600 transition-colors">Ganancias</h3>
        <p class="text-sm text-gray-500 mt-2 leading-relaxed">An&aacute;lisis de utilidad neta, costos de adquisici&oacute;n e ingresos.</p>
    </a>

    <!-- Reporte de Inventario -->
    <a href="${ctx}/reportes?tipo=inventario" class="block bg-white rounded-2xl shadow-md p-6 hover:shadow-lg transform hover:-translate-y-1 transition-all duration-300 border border-gray-100 group">
        <div class="w-12 h-12 bg-purple-50 group-hover:bg-purple-100 rounded-2xl flex items-center justify-center mb-4 shadow-inner transition-colors">
            <i class="fas fa-warehouse text-purple-500 group-hover:text-purple-600 text-2xl"></i>
        </div>
        <h3 class="font-bold text-gray-800 text-lg group-hover:text-purple-600 transition-colors">Inventario</h3>
        <p class="text-sm text-gray-500 mt-2 leading-relaxed">Alertas de stock cr&iacute;tico, productos sin stock y valorizaci&oacute;n.</p>
    </a>
</div>

<%@ include file="../layout/footer.jsp" %>
