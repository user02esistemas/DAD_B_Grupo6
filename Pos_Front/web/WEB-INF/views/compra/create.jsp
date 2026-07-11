<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Nueva Compra" scope="request" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     NUEVA COMPRA - Interfaz completa
     Migrado desde el diseño Laravel blade con funcionalidades:
     - Selección de proveedor con info RUC/teléfono
     - Búsqueda de productos con dropdown de resultados
     - Opción de crear producto nuevo (formulario inline)
     - Panel de productos sin stock / stock bajo
     - Tabla de productos con totales
     ============================================================ --%>

<style>
/* ===== Estilos de Compra ===== */
.search-dropdown { max-height: 250px; overflow-y: auto; z-index: 50; }
.search-dropdown-item { transition: background-color 0.2s ease; cursor: pointer; }
.search-dropdown-item:hover { background-color: #fef3c7; }
.stock-alert { animation: pulseAlert 2s infinite; }
@keyframes pulseAlert { 0%,100% { opacity:1; } 50% { opacity:0.7; } }
.provider-info { transition: all 0.3s ease; }
</style>

<div class="animate-fade-in">
    <!-- ===== Header ===== -->
    <div class="mb-6">
        <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
            <div class="flex items-center gap-2">
                <i class="fas fa-truck text-amber-600 text-3xl"></i>
                <h1 class="text-3xl font-bold text-gray-900">Nueva Compra</h1>
            </div>
            <div class="flex items-center gap-3">
                <a href="${ctx}/compras?accion=listar"
                   class="px-4 py-2.5 bg-gray-200 hover:bg-gray-300 text-gray-700 rounded-lg transition-colors flex items-center gap-1 font-medium text-sm">
                    <i class="fas fa-arrow-left"></i> Volver al Listado
                </a>
            </div>
        </div>
        <p class="text-gray-600 mt-2 ml-1 flex items-center text-sm">
            <i class="fas fa-info-circle mr-2 text-amber-500"></i>Registra una nueva compra a proveedor
        </p>
    </div>


        <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
            <!-- ===== Columna Principal (2/3) ===== -->
            <div class="lg:col-span-2 space-y-6">

                <!-- Datos de la Compra: Proveedor + Fecha -->
                <div class="bg-white rounded-xl shadow-md p-6 border border-gray-100">
                    <h2 class="text-xl font-semibold text-gray-900 mb-4 flex items-center">
                        <i class="fas fa-file-invoice mr-2 text-amber-600"></i> Datos de la Compra
                    </h2>
                    <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                        <div>
                            <label class="block text-sm font-medium text-gray-700 mb-1">
                                <i class="fas fa-handshake mr-1 text-amber-400"></i>Proveedor *
                            </label>
                            <select id="proveedorSelect" required
                                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 focus:border-amber-500">
                                <option value="">Cargando proveedores...</option>
                            </select>
                        </div>
                        <div>
                            <label class="block text-sm font-medium text-gray-700 mb-1">
                                <i class="fas fa-calendar mr-1 text-amber-400"></i>Fecha *
                            </label>
                            <input type="date" id="fechaCompra" required
                                   value="<%= java.time.LocalDate.now() %>"
                                   class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-amber-500 focus:border-amber-500">
                        </div>
                    </div>
                    <!-- Info del proveedor seleccionado -->
                    <div id="proveedorInfo" class="provider-info mt-3 p-3 bg-amber-50 rounded-lg border border-amber-200 hidden">
                        <div class="flex items-center gap-4 text-sm">
                            <span><i class="fas fa-id-card text-amber-600 mr-1"></i>RUC: <strong id="provRuc">-</strong></span>
                            <span><i class="fas fa-phone text-amber-600 mr-1"></i>Tel: <strong id="provTelefono">-</strong></span>
                        </div>
                    </div>
                </div>

                <!-- Agregar Producto -->
                <div class="bg-white rounded-xl shadow-md p-6 border border-gray-100">
                    <div class="flex items-center justify-between mb-4">
                        <h2 class="text-xl font-semibold text-gray-900 flex items-center">
                            <i class="fas fa-plus-circle mr-2 text-blue-600"></i> Agregar Producto
                        </h2>
                        <label class="flex items-center gap-2 text-sm cursor-pointer select-none">
                            <input type="checkbox" id="nuevoProductoFlag" class="rounded border-gray-300 text-blue-600 focus:ring-blue-500">
                            <span class="text-gray-700">&iquest;Producto nuevo?</span>
                        </label>
                    </div>

                    <!-- Buscar producto existente -->
                    <div id="productoExistenteBox">
                        <div class="grid grid-cols-1 sm:grid-cols-12 gap-3 items-end">
                            <div class="sm:col-span-5 relative">
                                <label class="text-xs text-gray-600 mb-1 block">Buscar producto</label>
                                <i class="fas fa-search absolute left-3 top-[2.1rem] text-gray-400"></i>
                                <input type="text" id="buscarProductoInput" autocomplete="off"
                                       placeholder="Nombre o c&oacute;digo de barras..."
                                       class="w-full pl-10 px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500">
                                <!-- Dropdown de resultados de búsqueda -->
                                <div id="productSearchDropdown" class="search-dropdown absolute w-full bg-white border border-gray-200 rounded-lg shadow-lg mt-1 hidden z-50"></div>
                            </div>
                            <div class="sm:col-span-2">
                                <label class="text-xs text-gray-600 mb-1 block">Cantidad</label>
                                <input type="number" step="0.001" min="0.001" id="cantidadInput" value="1"
                                       class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500">
                            </div>
                            <div class="sm:col-span-3">
                                <label class="text-xs text-gray-600 mb-1 block">Precio Unit. Compra</label>
                                <input type="number" step="0.01" min="0" id="precioInput" value="0"
                                       class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500">
                            </div>
                            <div class="sm:col-span-2">
                                <button type="button" onclick="agregarProducto()"
                                        class="w-full px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition flex items-center justify-center gap-1">
                                    <i class="fas fa-plus"></i> Agregar
                                </button>
                            </div>
                        </div>
                        <!-- Producto seleccionado -->
                        <div id="productoSeleccionadoInfo" class="mt-2 text-sm text-blue-600 hidden">
                            <i class="fas fa-check-circle mr-1"></i><span id="productoSelNombre"></span>
                        </div>
                    </div>

                    <!-- Formulario producto nuevo (oculto por defecto) -->
                    <div id="productoNuevoBox" class="hidden mt-4">
                        <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
                            <div>
                                <label class="text-xs text-gray-600 mb-1 block">Nombre del producto *</label>
                                <input type="text" id="np_nombre" class="w-full px-3 py-2 border rounded-lg">
                            </div>
                            <div>
                                <label class="text-xs text-gray-600 mb-1 block">C&oacute;digo de barras *</label>
                                <input type="text" id="np_codigo" class="w-full px-3 py-2 border rounded-lg">
                            </div>
                            <div>
                                <label class="text-xs text-gray-600 mb-1 block">Categor&iacute;a *</label>
                                <select id="np_categoria" class="w-full px-3 py-2 border rounded-lg"></select>
                            </div>
                            <div>
                                <label class="text-xs text-gray-600 mb-1 block">Precio de venta *</label>
                                <input type="number" step="0.01" id="np_precio" class="w-full px-3 py-2 border rounded-lg">
                            </div>
                        </div>
                        <div class="grid grid-cols-1 sm:grid-cols-12 gap-3 items-end mt-3">
                            <div class="sm:col-span-2">
                                <label class="text-xs text-gray-600 mb-1 block">Cantidad</label>
                                <input type="number" step="0.001" min="0.001" id="np_cantidad" value="1"
                                       class="w-full px-3 py-2 border rounded-lg">
                            </div>
                            <div class="sm:col-span-3">
                                <label class="text-xs text-gray-600 mb-1 block">Precio Compra Unit.</label>
                                <input type="number" step="0.01" min="0" id="np_precioCompra" value="0"
                                       class="w-full px-3 py-2 border rounded-lg">
                            </div>
                            <div class="sm:col-span-2">
                                <button type="button" onclick="agregarProductoNuevo()"
                                        class="w-full px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition flex items-center justify-center gap-1">
                                    <i class="fas fa-plus"></i> Agregar
                                </button>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Tabla de Productos Agregados -->
                <div class="bg-white rounded-xl shadow-md border border-gray-100 overflow-hidden">
                    <div class="p-6 border-b border-gray-200">
                        <h2 class="text-xl font-semibold text-gray-900 flex items-center">
                            <i class="fas fa-list mr-2 text-amber-600"></i> Productos de la Compra
                            <span id="productCount" class="ml-2 bg-amber-100 text-amber-700 text-xs font-bold px-2 py-0.5 rounded-full hidden">0</span>
                        </h2>
                    </div>
                    <div class="overflow-x-auto">
                        <table class="min-w-full">
                            <thead class="bg-gray-50">
                                <tr>
                                    <th class="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Producto</th>
                                    <th class="px-4 py-3 text-right text-xs font-medium text-gray-500 uppercase">Cantidad</th>
                                    <th class="px-4 py-3 text-right text-xs font-medium text-gray-500 uppercase">P. Unit</th>
                                    <th class="px-4 py-3 text-right text-xs font-medium text-gray-500 uppercase">Subtotal</th>
                                    <th class="px-4 py-3 text-center text-xs font-medium text-gray-500 uppercase w-16"></th>
                                </tr>
                            </thead>
                            <tbody id="tablaProductos">
                                <tr><td colspan="5" class="px-4 py-8 text-center text-gray-400">Sin productos agregados</td></tr>
                            </tbody>
                            <tfoot class="bg-gray-50 font-bold">
                                <tr>
                                    <td colspan="3" class="px-4 py-3 text-right text-gray-700">TOTAL</td>
                                    <td id="totalCompra" class="px-4 py-3 text-right text-amber-700 text-lg">S/ 0.00</td>
                                    <td></td>
                                </tr>
                            </tfoot>
                        </table>
                    </div>
                    <div class="p-6">
                        <button type="button" onclick="guardarCompra()"
                                class="w-full py-3 bg-gradient-to-r from-amber-500 to-orange-600 text-white font-bold rounded-xl hover:shadow-lg transition flex items-center justify-center gap-2">
                            <i class="fas fa-save"></i> Registrar Compra
                        </button>
                    </div>
                </div>
            </div>

            <!-- ===== Columna lateral (1/3): Alertas de stock ===== -->
            <div class="space-y-6">
                <!-- Productos sin stock -->
                <div class="bg-white rounded-xl shadow-md p-6 border border-gray-100">
                    <h2 class="text-lg font-semibold text-red-700 mb-3 flex items-center">
                        <i class="fas fa-exclamation-triangle mr-2"></i> Sin Stock
                    </h2>
                    <div id="sinStockList" class="space-y-2 max-h-64 overflow-y-auto">
                        <p class="text-sm text-gray-400">Cargando...</p>
                    </div>
                </div>

                <!-- Productos con stock bajo -->
                <div class="bg-white rounded-xl shadow-md p-6 border border-gray-100">
                    <h2 class="text-lg font-semibold text-yellow-700 mb-3 flex items-center">
                        <i class="fas fa-exclamation-circle mr-2"></i> Stock Bajo
                    </h2>
                    <div id="bajoStockList" class="space-y-2 max-h-64 overflow-y-auto">
                        <p class="text-sm text-gray-400">Cargando...</p>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>


<%-- ============================================================
     JAVASCRIPT - Lógica de la Compra
     IMPORTANTE: NO usar template literals (backticks) con ${} porque
     JSP los interpreta como Expression Language. Usar concatenación '+'.
     ============================================================ --%>
<script>
// ===== Variables globales (estas SÍ son EL de JSP) =====
var ctx = '${ctx}';
var csrf = '${sessionScope.csrfToken}';
var productos = [];
var total = 0;
var productoSeleccionado = null;
var proveedoresData = [];

/**
 * Formatea un número a moneda con 2 decimales
 */
function fmt(n) { return parseFloat(n).toFixed(2); }

/**
 * Escapa HTML para prevenir XSS
 */
function escHtml(str) {
    if (!str) return '';
    return String(str).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;').replace(/'/g,'&#39;');
}

// ============================================================
// INICIALIZACIÓN
// ============================================================
document.addEventListener('DOMContentLoaded', function() {
    cargarProveedores();
    cargarCategorias();
    cargarAlertasStock();
    setupBusquedaProducto();
    setupToggleNuevoProducto();
    setupProveedorChange();
});

/**
 * Carga la lista de proveedores desde el API
 */
function cargarProveedores() {
    fetch(ctx + '/api/compras/buscar-proveedor?q=')
        .then(function(r) { return r.json(); })
        .then(function(lista) {
            proveedoresData = lista;
            var sel = document.getElementById('proveedorSelect');
            var html = '<option value="">Seleccione un proveedor...</option>';
            for (var i = 0; i < lista.length; i++) {
                var p = lista[i];
                html += '<option value="' + p.id + '" data-ruc="' + escHtml(p.ruc || '') + '" data-tel="' + escHtml(p.telefono || '') + '">'
                    + escHtml(p.nombre) + ' (' + escHtml(p.ruc || 'Sin RUC') + ')</option>';
            }
            sel.innerHTML = html;
        });
}

/**
 * Carga las categorías para el formulario de producto nuevo
 */
function cargarCategorias() {
    fetch(ctx + '/api/categorias')
        .then(function(r) { return r.json(); })
        .then(function(cats) {
            var html = '<option value="">Seleccione...</option>';
            for (var i = 0; i < cats.length; i++) {
                html += '<option value="' + cats[i].id + '">' + escHtml(cats[i].nombre) + '</option>';
            }
            document.getElementById('np_categoria').innerHTML = html;
        });
}

/**
 * Carga las alertas de stock bajo y sin stock desde el API
 */
function cargarAlertasStock() {
    // Cargar productos sin stock
    fetch(ctx + '/api/productos/sin-stock')
        .then(function(r) { return r.json(); })
        .then(function(lista) {
            var el = document.getElementById('sinStockList');
            if (!lista || lista.length === 0) {
                el.innerHTML = '<p class="text-sm text-green-600"><i class="fas fa-check-circle mr-1"></i>Todos los productos tienen stock</p>';
            } else {
                var html = '';
                for (var i = 0; i < lista.length; i++) {
                    html += '<div class="stock-alert p-2 bg-red-50 rounded border border-red-200 text-sm">'
                        + '<p class="font-medium text-red-800">' + escHtml(lista[i].nombre) + '</p>'
                        + '<p class="text-xs text-red-600">Stock: ' + lista[i].stock + '</p></div>';
                }
                el.innerHTML = html;
            }
        })
        .catch(function() {
            document.getElementById('sinStockList').innerHTML = '<p class="text-sm text-gray-400">Error al cargar datos</p>';
        });

    // Cargar productos con stock bajo
    fetch(ctx + '/api/productos/bajo-stock')
        .then(function(r) { return r.json(); })
        .then(function(lista) {
            var el = document.getElementById('bajoStockList');
            if (!lista || lista.length === 0) {
                el.innerHTML = '<p class="text-sm text-green-600"><i class="fas fa-check-circle mr-1"></i>Sin alertas de stock bajo</p>';
            } else {
                var html = '';
                for (var i = 0; i < lista.length; i++) {
                    html += '<div class="p-2 bg-yellow-50 rounded border border-yellow-200 text-sm">'
                        + '<p class="font-medium text-yellow-800">' + escHtml(lista[i].nombre) + '</p>'
                        + '<p class="text-xs text-yellow-600">Stock: ' + lista[i].stock + '</p></div>';
                }
                el.innerHTML = html;
            }
        })
        .catch(function() {
            document.getElementById('bajoStockList').innerHTML = '<p class="text-sm text-gray-400">Error al cargar datos</p>';
        });
}

/**
 * Muestra/oculta info del proveedor al cambiar selección
 */
function setupProveedorChange() {
    document.getElementById('proveedorSelect').addEventListener('change', function() {
        var opt = this.options[this.selectedIndex];
        var infoDiv = document.getElementById('proveedorInfo');
        if (this.value) {
            document.getElementById('provRuc').textContent = opt.getAttribute('data-ruc') || '-';
            document.getElementById('provTelefono').textContent = opt.getAttribute('data-tel') || '-';
            infoDiv.classList.remove('hidden');
        } else {
            infoDiv.classList.add('hidden');
        }
    });
}

/**
 * Toggle entre producto existente y nuevo
 */
function setupToggleNuevoProducto() {
    document.getElementById('nuevoProductoFlag').addEventListener('change', function() {
        var esNuevo = this.checked;
        document.getElementById('productoExistenteBox').classList.toggle('hidden', esNuevo);
        document.getElementById('productoNuevoBox').classList.toggle('hidden', !esNuevo);
    });
}

// ============================================================
// BÚSQUEDA DE PRODUCTOS CON DROPDOWN
// Usa concatenación de strings para evitar conflicto JSP EL.
// ============================================================
function setupBusquedaProducto() {
    var input = document.getElementById('buscarProductoInput');
    var dropdown = document.getElementById('productSearchDropdown');
    var timer;

    input.addEventListener('input', function() {
        clearTimeout(timer);
        var t = this.value.trim();
        productoSeleccionado = null;
        document.getElementById('productoSeleccionadoInfo').classList.add('hidden');

        if (t.length < 2) { dropdown.classList.add('hidden'); return; }

        timer = setTimeout(function() {
            fetch(ctx + '/api/compras/buscar-producto?q=' + encodeURIComponent(t))
                .then(function(r) { return r.json(); })
                .then(function(lista) {
                    // Guardar resultados en variable global para acceder desde onclick
                    window._compraSearchResults = lista;
                    if (lista.length === 0) {
                        dropdown.innerHTML = '<div class="p-3 text-center text-gray-500 text-sm">No se encontraron productos</div>';
                    } else {
                        var html = '';
                        for (var i = 0; i < lista.length; i++) {
                            var p = lista[i];
                            html += '<div class="search-dropdown-item p-3 border-b border-gray-100 flex items-center justify-between"'
                                + ' onclick="selectProductoCompra(' + i + ')">'
                                + '<div>'
                                + '<div class="font-medium text-gray-900">' + escHtml(p.nombre) + '</div>'
                                + '<div class="text-xs text-gray-500">' + escHtml(p.codigo || '') + ' \u00b7 ' + escHtml(p.unidad_abreviatura || 'und') + '</div>'
                                + '</div>'
                                + '<div class="text-right">'
                                + '<div class="text-sm font-semibold text-amber-700">S/ ' + fmt(p.precio_compra || 0) + '</div>'
                                + '<div class="text-xs text-gray-500">Stock: ' + p.stock + '</div>'
                                + '</div></div>';
                        }
                        dropdown.innerHTML = html;
                    }
                    dropdown.classList.remove('hidden');
                });
        }, 300);
    });

    // Cerrar dropdown al click fuera
    document.addEventListener('click', function(e) {
        if (!input.contains(e.target) && !dropdown.contains(e.target)) {
            dropdown.classList.add('hidden');
        }
    });
}

/**
 * Selecciona un producto del dropdown de búsqueda
 */
function selectProductoCompra(idx) {
    var p = window._compraSearchResults[idx];
    productoSeleccionado = p;
    document.getElementById('buscarProductoInput').value = p.nombre;
    document.getElementById('precioInput').value = p.precio_compra || 0;
    document.getElementById('productoSelNombre').textContent = p.nombre + ' (Stock: ' + p.stock + ')';
    document.getElementById('productoSeleccionadoInfo').classList.remove('hidden');
    document.getElementById('productSearchDropdown').classList.add('hidden');
}

// ============================================================
// AGREGAR PRODUCTO A LA TABLA
// ============================================================

/**
 * Agrega un producto existente (seleccionado del dropdown)
 */
function agregarProducto() {
    if (!productoSeleccionado) {
        return Swal.fire('Selecciona un producto', 'Busca y selecciona un producto de la lista desplegable', 'warning');
    }
    var cant = parseFloat(document.getElementById('cantidadInput').value);
    var precio = parseFloat(document.getElementById('precioInput').value);
    if (!cant || cant <= 0) return Swal.fire('Cantidad inv\u00e1lida', 'Ingresa una cantidad v\u00e1lida', 'warning');
    if (precio < 0) return Swal.fire('Precio inv\u00e1lido', 'Ingresa un precio v\u00e1lido', 'warning');

    productos.push({
        producto_id: productoSeleccionado.id,
        nombre: productoSeleccionado.nombre,
        cantidad: cant,
        precio_unitario: precio,
        es_nuevo: false
    });

    // Limpiar campos
    document.getElementById('buscarProductoInput').value = '';
    document.getElementById('cantidadInput').value = '1';
    document.getElementById('precioInput').value = '0';
    document.getElementById('productoSeleccionadoInfo').classList.add('hidden');
    productoSeleccionado = null;
    renderTabla();
}

/**
 * Agrega un producto nuevo (formulario inline)
 */
function agregarProductoNuevo() {
    var nombre = document.getElementById('np_nombre').value.trim();
    var codigo = document.getElementById('np_codigo').value.trim();
    var categoriaId = document.getElementById('np_categoria').value;
    var precioVenta = parseFloat(document.getElementById('np_precio').value);
    var cant = parseFloat(document.getElementById('np_cantidad').value);
    var precioCompra = parseFloat(document.getElementById('np_precioCompra').value);

    if (!nombre || !codigo || !categoriaId || isNaN(precioVenta)) {
        return Swal.fire('Datos incompletos', 'Completa todos los campos del producto nuevo', 'warning');
    }

    productos.push({
        es_nuevo: true,
        nombre: nombre,
        codigo: codigo,
        categoria_id: parseInt(categoriaId),
        precio: precioVenta,
        cantidad: cant,
        precio_unitario: precioCompra
    });

    // Limpiar campos
    document.getElementById('np_nombre').value = '';
    document.getElementById('np_codigo').value = '';
    document.getElementById('np_precio').value = '';
    document.getElementById('np_cantidad').value = '1';
    document.getElementById('np_precioCompra').value = '0';
    renderTabla();
}

/**
 * Renderiza la tabla de productos con totales.
 * Usa concatenación de strings para evitar conflicto JSP EL.
 */
function renderTabla() {
    total = 0;
    for (var i = 0; i < productos.length; i++) {
        total += productos[i].cantidad * productos[i].precio_unitario;
    }
    var tbody = document.getElementById('tablaProductos');
    var countEl = document.getElementById('productCount');

    if (productos.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="px-4 py-8 text-center text-gray-400">Sin productos agregados</td></tr>';
        countEl.classList.add('hidden');
    } else {
        countEl.textContent = productos.length;
        countEl.classList.remove('hidden');
        var html = '';
        for (var i = 0; i < productos.length; i++) {
            var p = productos[i];
            var nuevoTag = p.es_nuevo ? ' <span class="ml-1 text-xs bg-green-100 text-green-700 px-1.5 py-0.5 rounded">NUEVO</span>' : '';
            html += '<tr class="border-b hover:bg-gray-50 transition">'
                + '<td class="px-4 py-3 text-sm"><span class="font-medium">' + escHtml(p.nombre) + '</span>' + nuevoTag + '</td>'
                + '<td class="px-4 py-3 text-sm text-right">' + p.cantidad + '</td>'
                + '<td class="px-4 py-3 text-sm text-right">S/ ' + fmt(p.precio_unitario) + '</td>'
                + '<td class="px-4 py-3 text-sm text-right font-semibold">S/ ' + fmt(p.cantidad * p.precio_unitario) + '</td>'
                + '<td class="px-4 py-3 text-center">'
                + '<button onclick="quitarProducto(' + i + ')" class="text-red-500 hover:text-red-700 p-1" title="Quitar">'
                + '<i class="fas fa-times"></i></button></td></tr>';
        }
        tbody.innerHTML = html;
    }
    document.getElementById('totalCompra').textContent = 'S/ ' + fmt(total);
}

/**
 * Elimina un producto de la tabla
 */
function quitarProducto(i) {
    productos.splice(i, 1);
    renderTabla();
}

// ============================================================
// GUARDAR COMPRA
// ============================================================
function guardarCompra() {
    var proveedorId = document.getElementById('proveedorSelect').value;
    if (!proveedorId) return Swal.fire('Proveedor requerido', 'Selecciona un proveedor', 'warning');
    if (productos.length === 0) return Swal.fire('Sin productos', 'Agrega al menos un producto', 'warning');

    var fd = new URLSearchParams();
    fd.append('csrfToken', csrf);
    fd.append('proveedor_id', proveedorId);
    fd.append('fecha', document.getElementById('fechaCompra').value);
    fd.append('productos_json', JSON.stringify(productos));

    fetch(ctx + '/compras?accion=guardar', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded', 'X-Requested-With': 'XMLHttpRequest'},
        body: fd
    }).then(function(r) { return r.json(); }).then(function(j) {
        if (j.success) {
            Swal.fire({icon: 'success', title: 'Compra registrada', text: 'Compra #' + j.data.id, timer: 2000, showConfirmButton: false})
                .then(function() { window.location.href = ctx + '/compras?accion=ver&id=' + j.data.id; });
        } else {
            Swal.fire('Error', j.message, 'error');
        }
    }).catch(function(err) { Swal.fire('Error', 'Error de conexi\u00f3n: ' + err.message, 'error'); });
}
</script>

<%@ include file="../layout/footer.jsp" %>
