<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Nueva Devolución" scope="request" />
<%@ include file="../layout/header.jsp" %>
<c:set var="v" value="${requestScope.venta}" />

<%-- ============================================================
     NUEVA DEVOLUCIÓN - Registro
     Migrado desde el diseño Laravel blade:
     - Cabecera premium con botón volver
     - Formulario con motivo de devolución
     - Tabla responsiva con cantidades de productos comprados, devueltos y disponibles
     ============================================================ --%>

<div class="animate-fade-in">
    <!-- Header -->
    <div class="mb-6">
        <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
            <div class="flex items-center gap-2">
                <i class="fas fa-undo text-red-500 text-3xl"></i>
                <h1 class="text-3xl font-bold text-gray-900">Devoluci&oacute;n de Venta #${v.id}</h1>
            </div>
            <div class="flex items-center gap-3">
                <a href="${ctx}/ventas?accion=ver&id=${v.id}"
                   class="px-4 py-2.5 bg-gray-200 hover:bg-gray-300 text-gray-700 rounded-lg transition-colors flex items-center gap-1 font-medium text-sm">
                    <i class="fas fa-arrow-left"></i> Volver a la Venta
                </a>
            </div>
        </div>
        <p class="text-gray-600 mt-2 ml-1 flex items-center text-sm">
            <i class="fas fa-info-circle mr-2 text-red-500"></i>Registra la devoluci&oacute;n de mercader&iacute;a de esta boleta
        </p>
    </div>


        <form id="formDevolucion" class="bg-white rounded-2xl shadow-md p-6 border border-gray-100 space-y-6">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="venta_id" value="${v.id}">

            <div>
                <label class="block text-sm font-semibold text-gray-700 mb-2">Motivo de la devoluci&oacute;n *</label>
                <textarea name="motivo" rows="2" required
                          class="w-full px-4 py-3 border border-gray-300 rounded-xl focus:ring-2 focus:ring-red-500 focus:border-transparent outline-none transition"
                          placeholder="Describa brevemente la raz&oacute;n del cambio o devoluci&oacute;n..."></textarea>
            </div>

            <div>
                <h3 class="font-bold text-lg text-gray-800 mb-3 flex items-center gap-2">
                    <i class="fas fa-list text-red-500"></i> Selecciona los Productos a Devolver
                </h3>
                
                <div class="overflow-x-auto rounded-xl border border-gray-100 shadow-sm mb-4">
                    <table class="min-w-full divide-y divide-gray-200 text-sm">
                        <thead class="bg-gray-50 text-xs text-gray-500 uppercase tracking-wider">
                            <tr>
                                <th class="px-4 py-3 text-left font-semibold">Producto</th>
                                <th class="px-4 py-3 text-right font-semibold">Vendido</th>
                                <th class="px-4 py-3 text-right font-semibold">Devuelto Prev.</th>
                                <th class="px-4 py-3 text-right font-semibold">Disponible</th>
                                <th class="px-4 py-3 text-center font-semibold w-32">Cant. a Devolver</th>
                                <th class="px-4 py-3 text-right font-semibold">P. Unit</th>
                                <th class="px-4 py-3 text-right font-semibold">Subtotal</th>
                            </tr>
                        </thead>
                        <tbody class="bg-white divide-y divide-gray-100">
                            <c:forEach var="d" items="${requestScope.detalles}">
                                <tr class="hover:bg-gray-50/50 transition duration-150">
                                    <td class="px-4 py-3.5 text-gray-900 font-medium">${empty d.producto ? '—' : d.producto.nombre}</td>
                                    <td class="px-4 py-3.5 text-right text-gray-600">${d.cantidad}</td>
                                    <td class="px-4 py-3.5 text-right text-gray-400">${d.cantidadDevuelta}</td>
                                    <td class="px-4 py-3.5 text-right text-green-700 font-bold">${d.cantidad.doubleValue() - d.cantidadDevuelta.doubleValue()}</td>
                                    <td class="px-4 py-3.5 text-center">
                                        <input type="number" name="cantidad_${d.productoId}" min="0" max="${d.cantidad.doubleValue() - d.cantidadDevuelta.doubleValue()}" value="0"
                                               class="w-24 px-2 py-1.5 border border-gray-300 rounded-lg text-center font-semibold focus:ring-2 focus:ring-red-500 outline-none"
                                               onchange="recalcularTotal()">
                                    </td>
                                    <td class="px-4 py-3.5 text-right text-gray-600">S/ ${d.precioUnitario}</td>
                                    <td class="px-4 py-3.5 text-right font-bold text-red-600 subtotal-cell" data-pid="${d.productoId}" data-precio="${d.precioUnitario}">S/ 0.00</td>
                                </tr>
                            </c:forEach>
                        </tbody>
                        <tfoot class="bg-gray-50 font-bold border-t">
                            <tr>
                                <td colspan="6" class="px-4 py-3.5 text-right text-gray-700">TOTAL DEVOLUCI&Oacute;N</td>
                                <td id="totalDev" class="px-4 py-3.5 text-right text-lg text-red-700">S/ 0.00</td>
                            </tr>
                        </tfoot>
                    </table>
                </div>
            </div>

            <div class="pt-4 border-t border-gray-100">
                <button type="button" onclick="procesarDevolucion()"
                        class="w-full py-3.5 bg-gradient-to-r from-red-500 to-rose-600 hover:from-red-600 hover:to-rose-700 text-white font-bold rounded-xl shadow-lg transition flex items-center justify-center gap-2">
                    <i class="fas fa-check-circle"></i> Confirmar y Registrar Devoluci&oacute;n
                </button>
            </div>
        </form>
    </div>
</div>

<script>
function recalcularTotal() {
    var t = 0;
    var inputs = document.querySelectorAll('input[name^="cantidad_"]');
    for (var i = 0; i < inputs.length; i++) {
        var inp = inputs[i];
        var cant = parseFloat(inp.value) || 0;
        var pid = inp.name.replace('cantidad_', '');
        var cell = document.querySelector('.subtotal-cell[data-pid="' + pid + '"]');
        var precio = parseFloat(cell.getAttribute('data-precio'));
        var sub = cant * precio;
        cell.textContent = 'S/ ' + sub.toFixed(2);
        t += sub;
    }
    document.getElementById('totalDev').textContent = 'S/ ' + t.toFixed(2);
}

function procesarDevolucion() {
    var productos = [];
    var inputs = document.querySelectorAll('input[name^="cantidad_"]');
    for (var i = 0; i < inputs.length; i++) {
        var inp = inputs[i];
        var cant = parseInt(inp.value) || 0;
        if (cant > 0) {
            var pid = parseInt(inp.name.replace('cantidad_', ''));
            productos.push({ producto_id: pid, cantidad: cant });
        }
    }
    if (productos.length === 0) {
        return Swal.fire('Sin cantidades', 'Indica la cantidad a devolver para al menos un producto', 'warning');
    }

    var fd = new URLSearchParams();
    fd.append('csrfToken', '${sessionScope.csrfToken}');
    fd.append('venta_id', '${v.id}');
    fd.append('motivo', document.querySelector('textarea[name="motivo"]').value);
    fd.append('productos_json', JSON.stringify(productos));

    fetch('${ctx}/devoluciones?accion=guardar', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded', 'X-Requested-With': 'XMLHttpRequest'},
        body: fd
    }).then(function(r) { return r.json(); }).then(function(j) {
        if (j.success) {
            Swal.fire({icon: 'success', title: 'Devolución registrada', timer: 1500, showConfirmButton: false})
                .then(function() { window.location.href = '${ctx}/ventas?accion=ver&id=${v.id}'; });
        } else {
            Swal.fire('Error', j.message, 'error');
        }
    });
}
</script>

<%@ include file="../layout/footer.jsp" %>
