<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Devoluciones" scope="request" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     HISTORIAL DE DEVOLUCIONES
     Migrado desde el diseño Laravel blade:
     - Cabecera premium en color rojo/rosa (alerta de devolución)
     - Tabla responsiva con bordes redondeados y tipografía estilizada
     ============================================================ --%>

<div class="bg-white p-6 rounded-2xl shadow-md mb-6 border border-gray-100 animate-fade-in">
    <!-- Título y botones -->
    <div class="flex flex-col gap-4 md:flex-row md:items-center md:justify-between mb-6">
        <div>
            <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
                <i class="fas fa-undo text-red-500"></i> Devoluciones de Venta
            </h1>
            <p class="text-gray-500 text-sm mt-1">Consulta y administra las devoluciones de productos por parte de clientes</p>
        </div>
    </div>

    <!-- Tabla -->
    <div class="overflow-x-auto rounded-xl border border-gray-200 shadow-sm">
        <table class="min-w-full divide-y divide-gray-200 text-sm">
            <thead class="bg-gray-50 text-xs text-gray-500 uppercase tracking-wider">
                <tr>
                    <th class="px-6 py-3.5 text-left font-semibold">#</th>
                    <th class="px-6 py-3.5 text-left font-semibold"># Venta</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Fecha</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Registrado Por</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Motivo</th>
                    <th class="px-6 py-3.5 text-right font-semibold">Total Devuelto</th>
                    <th class="px-6 py-3.5 text-right font-semibold">Acciones</th>
                </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
                <c:forEach var="d" items="${devoluciones}">
                    <tr class="hover:bg-gray-50/50 transition duration-150">
                        <td class="px-6 py-4 whitespace-nowrap font-medium text-gray-900">#${d.id}</td>
                        <td class="px-6 py-4 whitespace-nowrap font-semibold text-blue-600">
                            <a href="${ctx}/ventas?accion=ver&id=${d.ventaId}" class="hover:underline">#${d.ventaId}</a>
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-600">${d.fecha.toString().replace('T', ' ')}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-600">${empty d.usuario ? '—' : d.usuario.name}</td>
                        <td class="px-6 py-4 text-gray-500 max-w-xs truncate" title="${d.motivo}">${empty d.motivo ? '—' : d.motivo}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-right font-bold text-red-600">${d.totalFormateado}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-right text-sm">
                            <div class="flex justify-end gap-2">
                                <a href="${ctx}/devoluciones?accion=ver&id=${d.id}"
                                   class="text-blue-600 hover:text-blue-900 p-1.5 rounded-full hover:bg-blue-50 transition" title="Ver Detalle">
                                    <i class="fas fa-eye w-4 h-4"></i>
                                </a>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty devoluciones}">
                    <tr>
                        <td colspan="7" class="px-6 py-12 text-center text-gray-500">
                            <div class="flex flex-col items-center justify-center">
                                <i class="fas fa-undo-alt text-4xl text-gray-300 mb-3"></i>
                                <p class="text-sm font-medium">No se encontraron devoluciones registradas</p>
                            </div>
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
