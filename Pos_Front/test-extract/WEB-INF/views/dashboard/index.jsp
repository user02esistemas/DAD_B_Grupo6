<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<%@ include file="../layout/header.jsp" %>

<c:set var="data" value="${requestScope.data}" />
<c:set var="ventasHoy" value="${data.ventasHoy}" />
<c:set var="ventasAyer" value="${data.ventasAyer}" />
<c:set var="comprasHoy" value="${data.comprasHoy}" />
<c:set var="comprasAyer" value="${data.comprasAyer}" />
<c:set var="ventasPendientes" value="${data.ventasPendientes}" />
<c:set var="productosBajoStock" value="${data.productosBajoStock}" />
<c:set var="ultimos7" value="${data.ventasUltimos7Dias}" />
<c:set var="actividad" value="${data.actividad}" />

<div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
    <div class="bg-white rounded-xl shadow p-5 border-l-4 border-emerald-500">
        <div class="flex items-center justify-between">
            <div>
                <p class="text-sm text-gray-500">Ventas hoy</p>
                <p class="text-2xl font-bold text-gray-800">S/ <c:out value="${fn:replace(ventasHoy.toString(), '.00', '')}" default="0.00"/></p>
            </div>
            <div class="w-12 h-12 bg-emerald-50 rounded-full flex items-center justify-center">
                <i class="fas fa-cash-register text-emerald-500 text-xl"></i>
            </div>
        </div>
    </div>
    <div class="bg-white rounded-xl shadow p-5 border-l-4 border-amber-500">
        <div class="flex items-center justify-between">
            <div>
                <p class="text-sm text-gray-500">Compras hoy</p>
                <p class="text-2xl font-bold text-gray-800">S/ <c:out value="${fn:replace(comprasHoy.toString(), '.00', '')}" default="0.00"/></p>
            </div>
            <div class="w-12 h-12 bg-amber-50 rounded-full flex items-center justify-center">
                <i class="fas fa-truck text-amber-500 text-xl"></i>
            </div>
        </div>
    </div>
    <div class="bg-white rounded-xl shadow p-5 border-l-4 border-yellow-500">
        <div class="flex items-center justify-between">
            <div>
                <p class="text-sm text-gray-500">Ventas pendientes</p>
                <p class="text-2xl font-bold text-gray-800">${ventasPendientes}</p>
            </div>
            <div class="w-12 h-12 bg-yellow-50 rounded-full flex items-center justify-center">
                <i class="fas fa-hourglass-half text-yellow-500 text-xl"></i>
            </div>
        </div>
    </div>
    <div class="bg-white rounded-xl shadow p-5 border-l-4 ${productosBajoStock > 0 ? 'border-rose-500' : 'border-slate-500'}">
        <div class="flex items-center justify-between">
            <div>
                <p class="text-sm text-gray-500">Stock bajo</p>
                <p class="text-2xl font-bold ${productosBajoStock > 0 ? 'text-rose-600' : 'text-gray-800'}">${productosBajoStock}</p>
            </div>
            <div class="w-12 h-12 ${productosBajoStock > 0 ? 'bg-rose-50' : 'bg-slate-50'} rounded-full flex items-center justify-center">
                <i class="fas fa-triangle-exclamation ${productosBajoStock > 0 ? 'text-rose-500' : 'text-slate-500'} text-xl"></i>
            </div>
        </div>
    </div>
</div>

<div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
    <div class="bg-white rounded-xl shadow p-6 lg:col-span-2">
        <h2 class="text-lg font-semibold text-gray-800 mb-4">
            <i class="fas fa-chart-line text-blue-500 mr-2"></i>Ventas últimos 7 días
        </h2>
        <canvas id="ventasChart" height="100"></canvas>
    </div>

    <div class="bg-white rounded-xl shadow p-6">
        <h2 class="text-lg font-semibold text-gray-800 mb-4">
            <i class="fas fa-bolt text-amber-500 mr-2"></i>Actividad reciente
        </h2>
        <div class="space-y-3">
            <c:forEach var="item" items="${actividad}">
                <div class="flex items-center gap-3 p-3 bg-gray-50 rounded-lg">
                    <div class="w-10 h-10 bg-blue-50 rounded-full flex items-center justify-center">
                        <i class="fas ${item.icon} text-blue-500"></i>
                    </div>
                    <div class="flex-1 min-w-0">
                        <p class="text-sm font-medium text-gray-800 truncate">${item.title}</p>
                        <p class="text-xs text-gray-500 truncate">${item.meta}</p>
                    </div>
                    <span class="text-sm font-semibold text-gray-700">${item.right}</span>
                </div>
            </c:forEach>
            <c:if test="${empty actividad}">
                <p class="text-sm text-gray-500 text-center py-4">No hay actividad reciente</p>
            </c:if>
        </div>
    </div>
</div>

<script>
(function() {
    const data = <c:choose><c:when test="${not empty ultimos7}"><c:set var="datosJson" value="[" /><c:forEach var="row" items="${ultimos7}" varStatus="st"><c:set var="datosJson" value="${datosJson}${st.first ? '' : ','}[${row[0].time}, ${row[1]}]" /></c:forEach><c:set var="datosJson" value="${datosJson}]" />${datosJson}</c:when><c:otherwise>[]</c:otherwise></c:choose>;
    const labels = data.map(d => {
        const d2 = new Date(d[0]);
        return ['Dom','Lun','Mar','Mie','Jue','Vie','Sab'][d2.getDay()];
    });
    const values = data.map(d => parseFloat(d[1]));
    new Chart(document.getElementById('ventasChart'), {
        type: 'line',
        data: {
            labels: labels,
            datasets: [{
                label: 'Ventas',
                data: values,
                borderColor: '#3b82f6',
                backgroundColor: 'rgba(59,130,246,0.1)',
                fill: true,
                tension: 0.4
            }]
        },
        options: {
            responsive: true,
            plugins: { legend: { display: false } },
            scales: { y: { beginAtZero: true } }
        }
    });
})();
</script>

<%@ include file="../layout/footer.jsp" %>
