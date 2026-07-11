<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Nueva Devolución" scope="request" />
<c:set var="hideSidebar" value="${true}" scope="request" />
<c:set var="hideTopbar" value="${true}" scope="request" />
<%@ include file="../layout/header.jsp" %>
<c:set var="v" value="${requestScope.venta}" />

<div class="min-h-screen bg-gradient-to-br from-slate-50 to-amber-50 p-4">
    <div class="bg-white rounded-xl shadow p-4 mb-4 flex items-center justify-between">
        <div class="flex items-center gap-3">
            <a href="${ctx}/ventas?accion=ver&id=${v.id}" class="p-2 hover:bg-gray-100 rounded-lg"><i class="fas fa-arrow-left text-gray-600"></i></a>
            <h2 class="text-xl font-bold text-gray-800"><i class="fas fa-undo text-amber-600"></i> Devolución de Venta #${v.id}</h2>
        </div>
        <a href="${ctx}/auth?accion=logout" class="px-3 py-2 bg-red-50 text-red-600 rounded-lg text-sm"><i class="fas fa-sign-out-alt"></i> Salir</a>
    </div>

    <form id="formDevolucion" class="bg-white rounded-xl shadow p-4">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
        <input type="hidden" name="venta_id" value="${v.id}">

        <div class="mb-4">
            <label class="block text-sm font-medium text-gray-700 mb-1">Motivo de la devolución</label>
            <textarea name="motivo" rows="2" class="w-full px-3 py-2 border rounded-lg" placeholder="Describa el motivo..."></textarea>
        </div>

        <h3 class="font-semibold mb-2">Productos a devolver</h3>
        <table class="min-w-full mb-4">
            <thead class="bg-gray-50">
                <tr>
                    <th class="px-3 py-2 text-left text-xs">Producto</th>
                    <th class="px-3 py-2 text-right text-xs">Vendido</th>
                    <th class="px-3 py-2 text-right text-xs">Devuelto prev.</th>
                    <th class="px-3 py-2 text-right text-xs">Disponible</th>
                    <th class="px-3 py-2 text-right text-xs">Cantidad a devolver</th>
                    <th class="px-3 py-2 text-right text-xs">P. Unit</th>
                    <th class="px-3 py-2 text-right text-xs">Subtotal</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="d" items="${requestScope.detalles}">
                    <tr class="border-b">
                        <td class="px-3 py-2 text-sm">${empty d.producto ? '—' : d.producto.nombre}</td>
                        <td class="px-3 py-2 text-sm text-right">${d.cantidad}</td>
                        <td class="px-3 py-2 text-sm text-right text-gray-500">${d.cantidadDevuelta}</td>
                        <td class="px-3 py-2 text-sm text-right text-green-700 font-medium">${d.cantidad.doubleValue() - d.cantidadDevuelta.doubleValue()}</td>
                        <td class="px-3 py-2 text-right">
                            <input type="number" name="cantidad_${d.productoId}" min="0" max="${d.cantidad.doubleValue() - d.cantidadDevuelta.doubleValue()}" value="0"
                                   class="w-20 px-2 py-1 border rounded text-right" onchange="recalcularTotal()">
                        </td>
                        <td class="px-3 py-2 text-sm text-right">S/ ${d.precioUnitario}</td>
                        <td class="px-3 py-2 text-sm text-right font-medium subtotal-cell" data-pid="${d.productoId}" data-precio="${d.precioUnitario}">S/ 0.00</td>
                    </tr>
                </c:forEach>
            </tbody>
            <tfoot class="bg-gray-50 font-bold">
                <tr><td colspan="6" class="px-3 py-2 text-right">TOTAL DEVOLUCIÓN:</td><td id="totalDev" class="px-3 py-2 text-right text-lg text-amber-700">S/ 0.00</td></tr>
            </tfoot>
        </table>

        <button type="button" onclick="procesarDevolucion()" class="w-full py-3 bg-gradient-to-r from-amber-500 to-orange-600 text-white font-bold rounded-xl">
            <i class="fas fa-check mr-2"></i> Confirmar devolución
        </button>
    </form>
</div>

<script>
function recalcularTotal() {
    let t = 0;
    document.querySelectorAll('input[name^="cantidad_"]').forEach(inp => {
        const cant = parseFloat(inp.value) || 0;
        const pid = inp.name.replace('cantidad_', '');
        const cell = document.querySelector('.subtotal-cell[data-pid="'+pid+'"]');
        const precio = parseFloat(cell.getAttribute('data-precio'));
        const sub = cant * precio;
        cell.textContent = 'S/ ' + sub.toFixed(2);
        t += sub;
    });
    document.getElementById('totalDev').textContent = 'S/ ' + t.toFixed(2);
}

function procesarDevolucion() {
    const productos = [];
    document.querySelectorAll('input[name^="cantidad_"]').forEach(inp => {
        const cant = parseInt(inp.value) || 0;
        if (cant > 0) {
            const pid = parseInt(inp.name.replace('cantidad_', ''));
            productos.push({ producto_id: pid, cantidad: cant });
        }
    });
    if (productos.length === 0) return Swal.fire('Sin cantidades', 'Indica la cantidad a devolver para al menos un producto', 'warning');

    const fd = new URLSearchParams();
    fd.append('csrfToken', '${sessionScope.csrfToken}');
    fd.append('venta_id', '${v.id}');
    fd.append('motivo', document.querySelector('textarea[name="motivo"]').value);
    fd.append('productos_json', JSON.stringify(productos));

    fetch('${ctx}/devoluciones?accion=guardar', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded', 'X-Requested-With': 'XMLHttpRequest'},
        body: fd
    }).then(r => r.json()).then(j => {
        if (j.success) {
            Swal.fire({icon:'success', title:'Devolución registrada', timer:1500, showConfirmButton:false})
                .then(()=> window.location.href = '${ctx}/ventas?accion=ver&id=${v.id}');
        } else {
            Swal.fire('Error', j.message, 'error');
        }
    });
}
</script>

<%@ include file="../layout/footer.jsp" %>
