<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Nueva Compra" scope="request" />
<c:set var="hideSidebar" value="${true}" scope="request" />
<c:set var="hideTopbar" value="${true}" scope="request" />
<%@ include file="../layout/header.jsp" %>

<div class="min-h-screen bg-gradient-to-br from-slate-50 to-amber-50 p-4">
    <div class="bg-white rounded-xl shadow p-4 mb-4 flex items-center justify-between">
        <div class="flex items-center gap-3">
            <a href="${ctx}/compras?accion=listar" class="p-2 hover:bg-gray-100 rounded-lg"><i class="fas fa-arrow-left text-gray-600"></i></a>
            <h2 class="text-xl font-bold text-gray-800"><i class="fas fa-truck text-amber-600"></i> Nueva Compra</h2>
        </div>
        <a href="${ctx}/auth?accion=logout" class="px-3 py-2 bg-red-50 text-red-600 rounded-lg text-sm"><i class="fas fa-sign-out-alt"></i> Salir</a>
    </div>

    <form id="formCompra" class="bg-white rounded-xl shadow p-4">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">

        <div class="grid grid-cols-1 sm:grid-cols-3 gap-4 mb-4">
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Proveedor *</label>
                <select name="proveedor_id" id="proveedorSelect" required class="w-full px-3 py-2 border rounded-lg"></select>
            </div>
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Fecha *</label>
                <input type="date" name="fecha" required value="<%= java.time.LocalDate.now() %>" class="w-full px-3 py-2 border rounded-lg">
            </div>
            <div class="flex items-end">
                <label class="flex items-center gap-2 text-sm">
                    <input type="checkbox" id="nuevoProductoFlag"> <span>¿Producto nuevo?</span>
                </label>
            </div>
        </div>

        <!-- Buscar o nuevo producto -->
        <div class="border rounded-lg p-3 mb-4">
            <h3 class="font-semibold mb-2">Agregar producto</h3>
            <div id="productoExistenteBox" class="grid grid-cols-1 sm:grid-cols-4 gap-3 items-end">
                <div class="sm:col-span-2">
                    <label class="text-xs text-gray-600">Buscar producto</label>
                    <input type="text" id="buscarProductoInput" placeholder="Nombre o código..." class="w-full px-3 py-2 border rounded-lg">
                </div>
                <div>
                    <label class="text-xs text-gray-600">Cantidad</label>
                    <input type="number" step="0.001" min="0.001" id="cantidadInput" value="1" class="w-full px-3 py-2 border rounded-lg">
                </div>
                <div>
                    <label class="text-xs text-gray-600">Precio Unit.</label>
                    <div class="flex gap-2">
                        <input type="number" step="0.01" min="0" id="precioInput" value="0" class="flex-1 px-3 py-2 border rounded-lg">
                        <button type="button" onclick="agregarProducto()" class="px-3 py-2 bg-blue-500 text-white rounded-lg"><i class="fas fa-plus"></i></button>
                    </div>
                </div>
            </div>
            <div id="productoNuevoBox" class="hidden grid grid-cols-1 sm:grid-cols-2 gap-3 mt-2">
                <div><label class="text-xs">Nombre *</label><input type="text" id="np_nombre" class="w-full px-3 py-2 border rounded-lg"></div>
                <div><label class="text-xs">Código *</label><input type="text" id="np_codigo" class="w-full px-3 py-2 border rounded-lg"></div>
                <div><label class="text-xs">Categoría *</label><select id="np_categoria" class="w-full px-3 py-2 border rounded-lg"></select></div>
                <div><label class="text-xs">Precio venta *</label><input type="number" step="0.01" id="np_precio" class="w-full px-3 py-2 border rounded-lg"></div>
            </div>
        </div>

        <!-- Tabla productos -->
        <table class="min-w-full mb-4">
            <thead class="bg-gray-50">
                <tr>
                    <th class="px-3 py-2 text-left text-xs">Producto</th>
                    <th class="px-3 py-2 text-right text-xs">Cantidad</th>
                    <th class="px-3 py-2 text-right text-xs">P. Unit</th>
                    <th class="px-3 py-2 text-right text-xs">Subtotal</th>
                    <th class="px-3 py-2"></th>
                </tr>
            </thead>
            <tbody id="tablaProductos"></tbody>
            <tfoot class="bg-gray-50 font-bold">
                <tr><td colspan="3" class="px-3 py-2 text-right">TOTAL</td><td id="totalCompra" class="px-3 py-2 text-right text-amber-700 text-lg">S/ 0.00</td><td></td></tr>
            </tfoot>
        </table>

        <button type="button" onclick="guardarCompra()" class="w-full py-3 bg-gradient-to-r from-amber-500 to-orange-600 text-white font-bold rounded-xl">
            <i class="fas fa-save mr-2"></i> Registrar compra
        </button>
    </form>
</div>

<script>
const ctx = '${ctx}';
const csrf = '${sessionScope.csrfToken}';
const productos = [];
let total = 0;
let esNuevo = false;
let productoSeleccionado = null;

function fmt(n) { return parseFloat(n).toFixed(2); }

document.getElementById('nuevoProductoFlag').addEventListener('change', function() {
    esNuevo = this.checked;
    document.getElementById('productoExistenteBox').classList.toggle('hidden', esNuevo);
    document.getElementById('productoNuevoBox').classList.toggle('hidden', !esNuevo);
});

fetch(ctx + '/api/compras/buscar-proveedor?q=').then(r => r.json()).then(lista => {
    const sel = document.getElementById('proveedorSelect');
    sel.innerHTML = '<option value="">Seleccione...</option>' +
        lista.map(p => '<option value="'+p.id+'">'+p.nombre+' ('+p.ruc+')</option>').join('');
});
fetch(ctx + '/api/categorias').then(r => r.json()).then(cats => {
    document.getElementById('np_categoria').innerHTML = '<option value="">Seleccione...</option>' +
        cats.map(c => '<option value="'+c.id+'">'+c.nombre+'</option>').join('');
});

let searchTimer;
document.getElementById('buscarProductoInput').addEventListener('input', function() {
    clearTimeout(searchTimer);
    const t = this.value.trim();
    if (t.length < 2) { productoSeleccionado = null; return; }
    searchTimer = setTimeout(() => {
        fetch(ctx + '/api/compras/buscar-producto?q=' + encodeURIComponent(t))
            .then(r => r.json()).then(lista => {
                if (lista.length === 1) {
                    productoSeleccionado = lista[0];
                    document.getElementById('precioInput').value = lista[0].precio_compra || 0;
                }
            });
    }, 300);
});

function agregarProducto() {
    const cant = parseFloat(document.getElementById('cantidadInput').value);
    const precio = parseFloat(document.getElementById('precioInput').value);
    if (esNuevo) {
        const nombre = document.getElementById('np_nombre').value.trim();
        const codigo = document.getElementById('np_codigo').value.trim();
        const categoriaId = document.getElementById('np_categoria').value;
        const precioVenta = parseFloat(document.getElementById('np_precio').value);
        if (!nombre || !codigo || !categoriaId || isNaN(precioVenta)) return Swal.fire('Datos incompletos', 'Completa todos los campos del producto nuevo', 'warning');
        productos.push({ es_nuevo: true, nombre, codigo, categoria_id: parseInt(categoriaId), precio: precioVenta, cantidad: cant, precio_unitario: precio });
        document.getElementById('np_nombre').value=''; document.getElementById('np_codigo').value=''; document.getElementById('np_precio').value='';
    } else {
        if (!productoSeleccionado) return Swal.fire('Selecciona un producto', 'Busca y selecciona un producto de la lista', 'warning');
        productos.push({ producto_id: productoSeleccionado.id, nombre: productoSeleccionado.nombre, cantidad: cant, precio_unitario: precio, es_nuevo: false });
    }
    renderTabla();
}

function renderTabla() {
    total = productos.reduce((s,p) => s + p.cantidad * p.precio_unitario, 0);
    document.getElementById('tablaProductos').innerHTML = productos.map((p,i) => `
        <tr class="border-b">
            <td class="px-3 py-2 text-sm">${p.nombre}</td>
            <td class="px-3 py-2 text-sm text-right">${p.cantidad}</td>
            <td class="px-3 py-2 text-sm text-right">S/ ${fmt(p.precio_unitario)}</td>
            <td class="px-3 py-2 text-sm text-right">S/ ${fmt(p.cantidad * p.precio_unitario)}</td>
            <td class="px-3 py-2 text-right"><button onclick="quitarProducto(${i})" class="text-red-500"><i class="fas fa-times"></i></button></td>
        </tr>
    `).join('');
    document.getElementById('totalCompra').textContent = 'S/ ' + fmt(total);
}

function quitarProducto(i) { productos.splice(i, 1); renderTabla(); }

function guardarCompra() {
    if (!document.getElementById('proveedorSelect').value) return Swal.fire('Proveedor requerido', '', 'warning');
    if (productos.length === 0) return Swal.fire('Sin productos', '', 'warning');

    const fd = new URLSearchParams();
    fd.append('csrfToken', csrf);
    fd.append('proveedor_id', document.getElementById('proveedorSelect').value);
    fd.append('fecha', document.querySelector('input[name="fecha"]').value);
    fd.append('productos_json', JSON.stringify(productos));

    fetch(ctx + '/compras?accion=guardar', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded', 'X-Requested-With': 'XMLHttpRequest'},
        body: fd
    }).then(r => r.json()).then(j => {
        if (j.success) {
            Swal.fire({icon:'success', title:'Compra registrada', timer:1500, showConfirmButton:false})
                .then(()=> window.location.href = ctx + '/compras?accion=ver&id=' + j.data.id);
        } else {
            Swal.fire('Error', j.message, 'error');
        }
    });
}
</script>

<%@ include file="../layout/footer.jsp" %>
