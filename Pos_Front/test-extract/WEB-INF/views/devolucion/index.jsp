<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Devoluciones" scope="request" />
<%@ include file="../layout/header.jsp" %>

<div class="mb-6">
    <h2 class="text-2xl font-bold text-gray-800">Devoluciones</h2>
    <p class="text-sm text-gray-500">Listado de devoluciones registradas</p>
</div>

<div class="bg-white rounded-xl shadow overflow-hidden">
    <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
                <tr>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">#</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Venta</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Fecha</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Usuario</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Motivo</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Total devuelto</th>
                    <th class="px-4 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Acciones</th>
                </tr>
            </thead>
            <tbody class="divide-y divide-gray-200">
                <c:forEach var="d" items="${devoluciones}">
                    <tr class="hover:bg-gray-50">
                        <td class="px-4 py-3 text-sm">#${d.id}</td>
                        <td class="px-4 py-3 text-sm">#${d.ventaId}</td>
                        <td class="px-4 py-3 text-sm">${d.fecha.toString().replace('T', ' ')}</td>
                        <td class="px-4 py-3 text-sm">${empty d.usuario ? '—' : d.usuario.name}</td>
                        <td class="px-4 py-3 text-sm text-gray-600 max-w-xs truncate">${empty d.motivo ? '—' : d.motivo}</td>
                        <td class="px-4 py-3 text-sm font-medium text-amber-700">${d.totalFormateado}</td>
                        <td class="px-4 py-3 text-right">
                            <a href="${ctx}/devoluciones?accion=ver&id=${d.id}" class="text-blue-600"><i class="fas fa-eye"></i></a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty devoluciones}">
                    <tr><td colspan="7" class="text-center py-8 text-gray-500">No hay devoluciones registradas</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
