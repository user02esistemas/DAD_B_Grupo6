<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Punto de Venta" scope="request" />
<c:set var="hideSidebar" value="${true}" scope="request" />
<c:set var="hideTopbar" value="${true}" scope="request" />
<%@ include file="../layout/header.jsp" %>

<style>
.product-card { transition: all 0.3s ease; border: 2px solid transparent; }
.product-card:hover { transform: translateY(-2px); box-shadow: 0 8px 25px rgba(0,0,0,0.15); border-color: #3b82f6; }
.cart-item { animation: slideIn 0.3s ease-out; }
@keyframes slideIn { from { opacity: 0; transform: translateX(-20px); } to { opacity: 1; transform: translateX(0); } }
.barcode-input { font-size: 1.2rem; letter-spacing: 2px; font-weight: 600; }
.barcode-input:focus { transform: scale(1.02); box-shadow: 0 0 0 3px rgba(59,130,246,0.3); }
.quantity-input { width: 80px; text-align: center; font-weight: 600; }
.total-display { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; font-weight: bold; text-shadow: 0 2px 4px rgba(0,0,0,0.3); }
.payment-method-btn { transition: all 0.3s ease; border: 2px solid transparent; }
.payment-method-btn:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,0.15); }
.payment-method-btn.active { border-color: #3b82f6; background-color: #eff6ff; color: #1d4ed8; }
.search-results { max-height: 300px; overflow-y: auto; z-index: 50; }
</style>

<div class="min-h-screen bg-gradient-to-br from-slate-50 to-blue-50 p-4">
    <!-- Header POS -->
    <div class="bg-white rounded-xl shadow p-4 mb-4 flex items-center justify-between">
        <div class="flex items-center gap-3">
            <a href="${ctx}/ventas?accion=listar" class="p-2 hover:bg-gray-100 rounded-lg">
                <i class="fas fa-arrow-left text-gray-600"></i>
            </a>
            <div>
                <h2 class="text-xl font-bold text-gray-800"><i class="fas fa-cash-register text-green-600"></i> Punto de Venta</h2>
                <p class="text-xs text-gray-500">${sessionScope.usuario.name} • <c:out value="${sessionScope.usuario.email}"/></p>
            </div>
        </div>
        <div>
            <a href="${ctx}/auth?accion=logout" class="px-3 py-2 bg-red-50 text-red-600 rounded-lg text-sm">
                <i class="fas fa-sign-out-alt"></i> Salir
            </a>
        </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-4">
        <!-- Panel izquierdo: Buscar productos -->
        <div class="lg:col-span-2 bg-white rounded-xl shadow p-4">
            <h3 class="text-lg font-semibold text-gray-800 mb-3"><i class="fas fa-search"></i> Buscar Productos</h3>

            <!-- Input codigo barras -->
            <div class="mb-4">
                <label class="block text-sm text-gray-600 mb-1">Código de barras</label>
                <input type="text" id="barcodeInput" autofocus placeholder="Escanea o escribe el código..."
                       class="barcode-input w-full px-4 py-3 border-2 border-blue-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none">
            </div>

            <!-- Busqueda por nombre -->
            <div class="mb-4">
                <label class="block text-sm text-gray-600 mb-1">Buscar por nombre</label>
                <input type="text" id="searchInput" placeholder="Buscar por nombre..." minlength="2"
                       class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500">
            </div>

            <!-- Resultados -->
            <div id="searchResults" class="grid grid-cols-1 sm:grid-cols-2 gap-2 search-results"></div>
        </div>

        <!-- Panel derecho: Carrito -->
        <div class="bg-white rounded-xl shadow p-4">
            <h3 class="text-lg font-semibold text-gray-800 mb-3"><i class="fas fa-shopping-cart"></i> Carrito</h3>

            <div id="carrito" class="space-y-2 mb-4" style="min-height: 200px; max-height: 400px; overflow-y: auto;">
                <p class="text-gray-500 text-center py-8">Carrito vacío</p>
            </div>

            <!-- Cliente -->
            <div class="mb-3">
                <label class="block text-sm text-gray-600 mb-1">Cliente (opcional)</label>
                <div class="flex gap-2">
                    <input type="text" id="clienteSearch" placeholder="Buscar cliente..." class="flex-1 px-3 py-2 border border-gray-300 rounded-lg">
                    <button onclick="nuevoCliente()" class="px-3 py-2 bg-blue-500 text-white rounded-lg" title="Nuevo cliente"><i class="fas fa-user-plus"></i></button>
                </div>
                <input type="hidden" id="clienteId">
                <div id="clienteSelected" class="mt-1 text-sm text-green-600 hidden"></div>
            </div>

            <!-- Metodo de pago -->
            <div class="mb-3">
                <label class="block text-sm text-gray-600 mb-1">Método de pago</label>
                <div class="grid grid-cols-3 gap-2">
                    <button type="button" onclick="selPago(this, 'efectivo')" class="payment-method-btn px-2 py-2 border rounded-lg text-xs">Efectivo</button>
                    <button type="button" onclick="selPago(this, 'tarjeta')" class="payment-method-btn px-2 py-2 border rounded-lg text-xs">Tarjeta</button>
                    <button type="button" onclick="selPago(this, 'transferencia')" class="payment-method-btn px-2 py-2 border rounded-lg text-xs">Transfer.</button>
                    <button type="button" onclick="selPago(this, 'yape')" class="payment-method-btn px-2 py-2 border rounded-lg text-xs">Yape</button>
                    <button type="button" onclick="selPago(this, 'plin')" class="payment-method-btn px-2 py-2 border rounded-lg text-xs">Plin</button>
                </div>
                <input type="hidden" id="metodoPago" required>
            </div>

            <!-- Total -->
            <div class="total-display rounded-xl p-4 mb-3 text-center">
                <p class="text-sm opacity-80">TOTAL</p>
                <p class="text-3xl font-bold" id="totalDisplay">S/ 0.00</p>
            </div>

            <button onclick="registrarVenta()" class="w-full py-3 bg-gradient-to-r from-green-500 to-emerald-600 text-white font-bold rounded-xl shadow hover:shadow-xl transition">
                <i class="fas fa-check-circle mr-2"></i> COBRAR
            </button>
        </div>
    </div>
</div>

<!-- Modal nuevo cliente -->
<div id="modalNuevoCliente" class="fixed inset-0 bg-black/50 z-50 hidden items-center justify-center p-4">
    <div class="bg-white rounded-2xl shadow-2xl max-w-md w-full">
        <div class="px-6 py-4 border-b flex items-center justify-between">
            <h3 class="text-lg font-bold text-gray-800">Nuevo cliente rápido</h3>
            <button onclick="document.getElementById('modalNuevoCliente').classList.add('hidden')" class="text-gray-400"><i class="fas fa-times"></i></button>
        </div>
        <form id="formNuevoCliente" class="p-6 space-y-3">
            <input type="text" name="nombre" placeholder="Nombre *" required class="w-full px-3 py-2 border rounded-lg">
            <input type="email" name="email" placeholder="Email *" required class="w-full px-3 py-2 border rounded-lg">
            <div class="grid grid-cols-2 gap-3">
                <input type="text" name="documento" placeholder="DNI/RUC (8/11 dígitos)" maxlength="11" class="px-3 py-2 border rounded-lg">
                <input type="text" name="telefono" placeholder="Teléfono (9 dígitos)" maxlength="9" class="px-3 py-2 border rounded-lg">
            </div>
            <input type="text" name="direccion" placeholder="Dirección" class="w-full px-3 py-2 border rounded-lg">
            <div class="flex justify-end gap-2">
                <button type="button" onclick="document.getElementById('modalNuevoCliente').classList.add('hidden')" class="px-4 py-2 bg-gray-200 rounded-lg">Cancelar</button>
                <button type="submit" class="px-4 py-2 bg-blue-600 text-white rounded-lg">Guardar</button>
            </div>
        </form>
    </div>
</div>

<script>
const ctx = '${ctx}';
const csrf = '${sessionScope.csrfToken}';
const carrito = [];
let total = 0;
let metodoPago = '';

function fmt(n) { return parseFloat(n).toFixed(2); }
function renderTotal() { total = carrito.reduce((s,i)=>s + i.cantidad*i.precio, 0); document.getElementById('totalDisplay').textContent = 'S/ ' + fmt(total); }

function renderCarrito() {
    const c = document.getElementById('carrito');
    if (carrito.length === 0) { c.innerHTML = '<p class="text-gray-500 text-center py-8">Carrito vacío</p>'; return; }
    c.innerHTML = carrito.map((it, idx) => `
        <div class="cart-item flex items-center gap-2 p-2 bg-gray-50 rounded-lg">
            <div class="flex-1 min-w-0">
                <p class="text-sm font-medium text-gray-800 truncate">${it.nombre}</p>
                <p class="text-xs text-gray-500">S/ ${fmt(it.precio)} c/u</p>
            </div>
            <input type="number" step="${it.permiteDecimales ? '0.001' : '1'}" min="${it.permiteDecimales ? '0.001' : '1'}" value="${it.cantidad}"
                   onchange="cambiarCant(${idx}, this.value)" class="quantity-input px-2 py-1 border rounded">
            <span class="text-sm font-semibold text-gray-700 w-20 text-right">S/ ${fmt(it.cantidad * it.precio)}</span>
            <button onclick="quitarItem(${idx})" class="text-red-500 hover:text-red-700"><i class="fas fa-times"></i></button>
        </div>
    `).join('');
    renderTotal();
}

function cambiarCant(idx, val) {
    const cant = parseFloat(val);
    if (cant > 0) carrito[idx].cantidad = cant;
    renderCarrito();
}

function quitarItem(idx) { carrito.splice(idx, 1); renderCarrito(); }

function agregarAlCarrito(p) {
    const ex = carrito.find(c => c.id === p.id);
    if (ex) {
        ex.cantidad += 1;
    } else {
        carrito.push({ id: p.id, nombre: p.nombre, precio: parseFloat(p.precio), cantidad: 1, permiteDecimales: p.permite_decimales });
    }
    renderCarrito();
}

document.getElementById('barcodeInput').addEventListener('keypress', function(e) {
    if (e.key === 'Enter') {
        e.preventDefault();
        const codigo = this.value.trim();
        if (!codigo) return;
        fetch(ctx + '/api/pos/buscar-producto?codigo=' + encodeURIComponent(codigo))
            .then(r => r.json())
            .then(j => {
                if (j.success) { agregarAlCarrito(j.producto); this.value = ''; }
                else Swal.fire('Error', j.message, 'warning');
            });
    }
});

let searchTimer;
document.getElementById('searchInput').addEventListener('input', function() {
    clearTimeout(searchTimer);
    const t = this.value.trim();
    if (t.length < 2) { document.getElementById('searchResults').innerHTML = ''; return; }
    searchTimer = setTimeout(() => {
        fetch(ctx + '/api/pos/buscar-productos?termino=' + encodeURIComponent(t))
            .then(r => r.json())
            .then(j => {
                if (j.success) {
                    const html = j.productos.map(p => `
                        <div onclick='agregarAlCarrito(${JSON.stringify(p)})' class="product-card p-3 bg-white border rounded-lg cursor-pointer">
                            <p class="font-medium text-gray-800">${p.nombre}</p>
                            <p class="text-xs text-gray-500">${p.categoria} • ${p.codigo_barras || ''}</p>
                            <div class="flex justify-between items-center mt-1">
                                <span class="text-green-700 font-bold">${p.precio_formateado}</span>
                                <span class="text-xs text-gray-500">Stock: ${p.stock} ${p.unidad_abreviatura}</span>
                            </div>
                        </div>
                    `).join('');
                    document.getElementById('searchResults').innerHTML = html;
                }
            });
    }, 300);
});

let clienteTimer;
document.getElementById('clienteSearch').addEventListener('input', function() {
    clearTimeout(clienteTimer);
    const t = this.value.trim();
    clienteTimer = setTimeout(() => {
        if (t.length < 1) return;
        fetch(ctx + '/api/pos/buscar-cliente?q=' + encodeURIComponent(t))
            .then(r => r.json())
            .then(clientes => {
                if (clientes.length === 1) {
                    seleccionarCliente(clientes[0]);
                }
            });
    }, 500);
});

function seleccionarCliente(c) {
    document.getElementById('clienteId').value = c.id;
    document.getElementById('clienteSearch').value = c.nombre;
    document.getElementById('clienteSelected').textContent = '✓ ' + c.nombre;
    document.getElementById('clienteSelected').classList.remove('hidden');
}

function nuevoCliente() {
    document.getElementById('modalNuevoCliente').classList.remove('hidden');
    document.getElementById('modalNuevoCliente').classList.add('flex');
}

document.getElementById('formNuevoCliente').addEventListener('submit', function(e) {
    e.preventDefault();
    const fd = new FormData(this);
    fetch(ctx + '/api/pos/registrar-cliente', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded', 'X-Requested-With': 'XMLHttpRequest'},
        body: new URLSearchParams(fd)
    }).then(r => r.json()).then(j => {
        if (j.success) {
            seleccionarCliente(j.cliente);
            document.getElementById('modalNuevoCliente').classList.add('hidden');
            this.reset();
            Swal.fire({icon: 'success', title: 'Cliente creado', timer: 1500, showConfirmButton: false});
        } else {
            Swal.fire('Error', j.message || 'No se pudo crear', 'error');
        }
    });
});

function selPago(btn, m) {
    document.querySelectorAll('.payment-method-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    metodoPago = m;
    document.getElementById('metodoPago').value = m;
}

function registrarVenta() {
    if (carrito.length === 0) return Swal.fire('Carrito vacío', 'Agrega productos antes de cobrar', 'warning');
    if (!metodoPago) return Swal.fire('Método de pago', 'Selecciona un método de pago', 'warning');

    const productos = carrito.map(it => ({ producto_id: it.id, cantidad: it.cantidad, precio_unitario: it.precio }));

    const formData = new URLSearchParams();
    formData.append('csrfToken', csrf);
    formData.append('cliente_id', document.getElementById('clienteId').value || '');
    formData.append('metodo_pago', metodoPago);
    formData.append('total', total.toFixed(2));
    formData.append('productos_json', JSON.stringify(productos));

    fetch(ctx + '/ventas?accion=registrar', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded', 'X-Requested-With': 'XMLHttpRequest'},
        body: formData
    }).then(r => r.json()).then(j => {
        if (j.success) {
            Swal.fire({icon: 'success', title: '¡Venta registrada!', text: 'Venta #' + j.venta_id, timer: 2000, showConfirmButton: false})
                .then(() => window.location.href = j.redirect_url);
        } else {
            Swal.fire('Error', j.message, 'error');
        }
    });
}
</script>

<%@ include file="../layout/footer.jsp" %>
