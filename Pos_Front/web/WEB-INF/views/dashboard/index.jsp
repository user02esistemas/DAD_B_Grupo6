<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     DASHBOARD - Panel de Control
     Migrado desde el diseño Laravel blade con:
     - 4 Tarjetas de métricas premium con bordes de color y sombras
     - Gráfico de ventas históricos de 7 días (Chart.js)
     - Registro de actividad reciente estilizado
     ============================================================ --%>

<c:set var="data" value="${requestScope.data}" />
<c:set var="ventasHoy" value="${data.ventasHoy}" />
<c:set var="ventasAyer" value="${data.ventasAyer}" />
<c:set var="comprasHoy" value="${data.comprasHoy}" />
<c:set var="comprasAyer" value="${data.comprasAyer}" />
<c:set var="ventasPendientes" value="${data.ventasPendientes}" />
<c:set var="productosBajoStock" value="${data.productosBajoStock}" />
<c:set var="ultimos7" value="${data.ventasUltimos7Dias}" />
<c:set var="actividad" value="${data.actividad}" />

<div class="mb-6">
    <h1 class="text-3xl font-bold text-gray-900">Panel de Control</h1>
    <p class="text-sm text-gray-500 mt-1">Resumen general de las operaciones de hoy</p>
</div>

<!-- Grid de Tarjetas de Estadísticas -->
<div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
    
    <!-- Ventas Hoy -->
    <div class="bg-white rounded-2xl shadow-md p-6 border-l-4 border-emerald-500 hover:shadow-lg transition-shadow duration-300">
        <div class="flex items-center justify-between">
            <div>
                <p class="text-sm font-medium text-gray-400 uppercase tracking-wider">Ventas de Hoy</p>
                <p class="text-3xl font-bold text-gray-900 mt-1">
                    S/ <c:out value="${fn:replace(ventasHoy.toString(), '.00', '')}" default="0.00"/>
                </p>
            </div>
            <div class="w-12 h-12 bg-emerald-50 rounded-2xl flex items-center justify-center shadow-inner">
                <i class="fas fa-cash-register text-emerald-500 text-2xl"></i>
            </div>
        </div>
    </div>

    <!-- Compras Hoy -->
    <div class="bg-white rounded-2xl shadow-md p-6 border-l-4 border-blue-500 hover:shadow-lg transition-shadow duration-300">
        <div class="flex items-center justify-between">
            <div>
                <p class="text-sm font-medium text-gray-400 uppercase tracking-wider">Compras de Hoy</p>
                <p class="text-3xl font-bold text-gray-900 mt-1">
                    S/ <c:out value="${fn:replace(comprasHoy.toString(), '.00', '')}" default="0.00"/>
                </p>
            </div>
            <div class="w-12 h-12 bg-blue-50 rounded-2xl flex items-center justify-center shadow-inner">
                <i class="fas fa-truck text-blue-500 text-2xl"></i>
            </div>
        </div>
    </div>

    <!-- Ventas Pendientes -->
    <div class="bg-white rounded-2xl shadow-md p-6 border-l-4 border-amber-500 hover:shadow-lg transition-shadow duration-300">
        <div class="flex items-center justify-between">
            <div>
                <p class="text-sm font-medium text-gray-400 uppercase tracking-wider">Ventas Pendientes</p>
                <p class="text-3xl font-bold text-gray-900 mt-1">${ventasPendientes}</p>
            </div>
            <div class="w-12 h-12 bg-amber-50 rounded-2xl flex items-center justify-center shadow-inner">
                <i class="fas fa-hourglass-half text-amber-500 text-2xl"></i>
            </div>
        </div>
    </div>

    <!-- Productos Bajo Stock -->
    <div class="bg-white rounded-2xl shadow-md p-6 border-l-4 ${productosBajoStock > 0 ? 'border-red-500' : 'border-slate-500'} hover:shadow-lg transition-shadow duration-300">
        <div class="flex items-center justify-between">
            <div>
                <p class="text-sm font-medium text-gray-400 uppercase tracking-wider">Stock Bajo / Cr&iacute;tico</p>
                <p class="text-3xl font-bold mt-1 ${productosBajoStock > 0 ? 'text-red-600' : 'text-gray-900'}">${productosBajoStock}</p>
            </div>
            <div class="w-12 h-12 ${productosBajoStock > 0 ? 'bg-red-50' : 'bg-slate-50'} rounded-2xl flex items-center justify-center shadow-inner">
                <i class="fas fa-triangle-exclamation ${productosBajoStock > 0 ? 'text-red-500' : 'text-slate-500'} text-2xl"></i>
            </div>
        </div>
    </div>
</div>

<!-- Gráficas y Actividades -->
<div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
    
    <!-- Gráfico de Ventas -->
    <div class="bg-white rounded-2xl shadow-md p-6 lg:col-span-2 border border-gray-100">
        <div class="flex items-center justify-between mb-6">
            <h2 class="text-lg font-semibold text-gray-800 flex items-center">
                <i class="fas fa-chart-line text-blue-500 mr-2"></i> Evoluci&oacute;n de Ventas (7 d&iacute;as)
            </h2>
        </div>
        <div class="relative w-full" style="height: 300px;">
            <canvas id="ventasChart"></canvas>
        </div>
    </div>

    <!-- Actividad Reciente -->
    <div class="bg-white rounded-2xl shadow-md p-6 border border-gray-100 flex flex-col">
        <h2 class="text-lg font-semibold text-gray-800 mb-6 flex items-center">
            <i class="fas fa-bolt text-amber-500 mr-2"></i> Actividad Reciente
        </h2>
        <div class="space-y-4 flex-1 overflow-y-auto max-h-[300px] pr-2" id="custom-scrollbar">
            <c:forEach var="item" items="${actividad}">
                <div class="flex items-center gap-3 p-3 bg-gray-50 rounded-xl hover:bg-gray-100 transition duration-200">
                    <div class="w-10 h-10 bg-blue-50 rounded-full flex items-center justify-center flex-shrink-0">
                        <i class="fas ${item.icon} text-blue-500"></i>
                    </div>
                    <div class="flex-1 min-w-0">
                        <p class="text-sm font-medium text-gray-800 truncate">${item.title}</p>
                        <p class="text-xs text-gray-400 truncate">${item.meta}</p>
                    </div>
                    <span class="text-sm font-semibold text-gray-700 whitespace-nowrap">${item.right}</span>
                </div>
            </c:forEach>
            <c:if test="${empty actividad}">
                <div class="text-center py-12 text-gray-400">
                    <i class="fas fa-history text-4xl mb-3"></i>
                    <p class="text-sm">No hay actividad reciente registrada</p>
                </div>
            </c:if>
        </div>
    </div>
</div>

<script>
    document.addEventListener('DOMContentLoaded', function() {
        // Generar dinámicamente los últimos 7 días (de hace 6 días hasta hoy) para el eje X
        var ultimos7Dias = [];
        var hoy = new Date();
        for (var i = 6; i >= 0; i--) {
            var d = new Date();
            d.setDate(hoy.getDate() - i);
            
            // Formatear fecha local YYYY-MM-DD
            var anio = d.getFullYear();
            var mes = ('0' + (d.getMonth() + 1)).slice(-2);
            var dia = ('0' + d.getDate()).slice(-2);
            var fechaStr = anio + '-' + mes + '-' + dia;
            
            // Obtener el día de la semana
            var nombresDias = ['Dom', 'Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb'];
            var nombreDia = nombresDias[d.getDay()];
            
            ultimos7Dias.push({
                fecha: fechaStr,
                label: nombreDia,
                total: 0
            });
        }

        // Obtener datos reales de ventas de la base de datos
        var datosBD = [];
        <c:if test="${not empty ultimos7}">
            <c:forEach var="row" items="${ultimos7}">
                datosBD.push({
                    fecha: '${row[0]}'.substring(0, 10), // Extraer formato YYYY-MM-DD
                    total: parseFloat('${row[1]}') || 0
                });
            </c:forEach>
        </c:if>

        // Cruzar datos de la base de datos con el gráfico
        for (var i = 0; i < ultimos7Dias.length; i++) {
            var diaGrafico = ultimos7Dias[i];
            for (var j = 0; j < datosBD.length; j++) {
                if (datosBD[j].fecha === diaGrafico.fecha) {
                    diaGrafico.total = datosBD[j].total;
                    break;
                }
            }
        }

        var labels = ultimos7Dias.map(function(d) { return d.label; });
        var values = ultimos7Dias.map(function(d) { return d.total; });

        var ctxChart = document.getElementById('ventasChart').getContext('2d');
        new Chart(ctxChart, {
            type: 'line',
            data: {
                labels: labels,
                datasets: [{
                    label: 'Ventas (S/)',
                    data: values,
                    borderColor: '#3b82f6',
                    backgroundColor: 'rgba(59, 130, 246, 0.05)',
                    fill: true,
                    tension: 0.4,
                    borderWidth: 3,
                    pointBackgroundColor: '#3b82f6',
                    pointHoverRadius: 7
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { display: false }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        grid: { color: 'rgba(0, 0, 0, 0.05)' }
                    },
                    x: {
                        grid: { display: false }
                    }
                }
            }
        });
    });

</script>

<%@ include file="../layout/footer.jsp" %>
