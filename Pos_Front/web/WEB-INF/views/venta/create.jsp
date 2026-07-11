<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Punto de Venta" scope="request" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     PUNTO DE VENTA - Interfaz POS completa
     Migrado desde el diseño Laravel blade con todas las funcionalidades:
     - Lector de código de barras (escáner físico + cámara móvil)
     - Búsqueda por nombre con dropdown
     - Carrito con cantidades editables
     - Cliente: buscar o registrar nuevo (modal)
     - Método de pago con iconos
     - Subtotal / IGV 18% / Total
     ============================================================ --%>

<style>
/* ===== Estilos del POS ===== */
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
.search-result-item { transition: background-color 0.2s ease; }
.search-result-item:hover { background-color: #f3f4f6; }
.stock-warning { animation: pulse 2s infinite; }
@keyframes pulse { 0%, 100% { opacity: 1; } 50% { opacity: 0.7; } }
.camera-scan-btn { background-color: #eff6ff; border: 1px solid #3b82f6; color: #1d4ed8; padding: 0.6rem 0.8rem; border-radius: 0.5rem; cursor: pointer; transition: all 0.2s; }
.camera-scan-btn:hover { background-color: #dbeafe; }
</style>

<div class="animate-fade-in">
    <!-- ===== Header del POS ===== -->
    <div class="mb-6">
        <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
            <div class="flex items-center gap-2">
                <i class="fas fa-cash-register text-blue-600 text-3xl"></i>
                <h1 class="text-3xl font-bold text-gray-900">Nueva Venta</h1>
            </div>
            <div class="flex items-center gap-3">
                <a href="${ctx}/ventas?accion=listar"
                   class="px-4 py-2.5 bg-gray-200 hover:bg-gray-300 text-gray-700 rounded-lg transition-colors flex items-center gap-1 font-medium text-sm">
                    <i class="fas fa-arrow-left"></i> Volver al Listado
                </a>
            </div>
        </div>
        <p class="text-gray-600 mt-2 ml-1 flex items-center text-sm">
            <i class="fas fa-info-circle mr-2 text-blue-500"></i>Registra una nueva venta con esc&aacute;ner de c&oacute;digo o c&aacute;mara m&oacute;vil
        </p>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <!-- ===== Columna izquierda: Búsqueda y Carrito ===== -->
        <div class="lg:col-span-2 space-y-6">

            <!-- Lector de Código de Barras -->
            <div class="bg-white rounded-xl shadow-md p-6 border border-gray-100">
                <h2 class="text-xl font-semibold text-gray-900 mb-4 flex items-center">
                    <i class="fas fa-barcode mr-2 text-blue-600"></i> Lector de C&oacute;digos de Barras
                </h2>
                <div class="flex items-center gap-2">
                    <div class="relative flex-1">
                        <i class="fas fa-barcode absolute left-3 top-3 text-blue-300"></i>
                        <input type="text" id="barcodeInput" autofocus autocomplete="off"
                               class="barcode-input w-full pl-10 px-4 py-3 border-2 border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 text-center"
                               placeholder="Escanea o ingresa el c&oacute;digo de barras...">
                    </div>
                    <button type="button" id="openCameraBtn" class="camera-scan-btn hidden" title="Escanear con c&aacute;mara">
                        <i class="fas fa-camera text-lg"></i>
                    </button>
                </div>
                <p class="text-sm text-gray-500 mt-2 flex items-center">
                    <i class="fas fa-info-circle mr-1"></i>
                    El lector se activa autom&aacute;ticamente. Usa esc&aacute;ner f&iacute;sico o c&aacute;mara en dispositivos m&oacute;viles.
                </p>
            </div>

            <!-- Búsqueda de Productos por Nombre -->
            <div class="bg-white rounded-xl shadow-md p-6 border border-gray-100">
                <h2 class="text-xl font-semibold text-gray-900 mb-4 flex items-center">
                    <i class="fas fa-search mr-2 text-green-600"></i>
                    B&uacute;squeda de Productos
                </h2>
                <div class="relative">
                    <i class="fas fa-search absolute left-3 top-3 text-green-300"></i>
                    <input type="text" id="productSearchInput" autocomplete="off"
                           class="w-full pl-10 px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-green-500"
                           placeholder="Busca productos por nombre, c&oacute;digo o descripci&oacute;n...">
                    <!-- Dropdown de resultados -->
                    <div id="searchResults"
                         class="search-results absolute w-full bg-white border border-gray-200 rounded-lg shadow-lg mt-1 hidden">
                    </div>
                </div>
            </div>

            <!-- Carrito de Compras -->
            <div class="bg-white rounded-xl shadow-md border border-gray-100">
                <div class="p-6 border-b border-gray-200">
                    <h2 class="text-xl font-semibold text-gray-900 flex items-center">
                        <i class="fas fa-shopping-cart mr-2 text-purple-600"></i>
                        Carrito de Compras
                        <span id="cartCount" class="ml-2 bg-purple-100 text-purple-700 text-xs font-bold px-2 py-0.5 rounded-full hidden">0</span>
                    </h2>
                </div>
                <div class="p-6">
                    <div id="cartItems" class="space-y-4" style="min-height: 150px; max-height: 400px; overflow-y: auto;">
                        <div class="text-center text-gray-500 py-8">
                            <i class="fas fa-shopping-cart text-4xl mb-4"></i>
                            <p class="text-lg font-medium">Carrito vac&iacute;o</p>
                            <p class="text-sm">Escanea productos para comenzar</p>
                        </div>
                    </div>
                </div>
            </div>
        </div>


            <!-- ===== Columna derecha: Cliente, Pago y Total ===== -->
            <div class="space-y-6">

                <!-- Selección de Cliente -->
                <div class="bg-white rounded-xl shadow-md p-6 border border-gray-100">
                    <h2 class="text-xl font-semibold text-gray-900 mb-4 flex items-center">
                        <i class="fas fa-user mr-2 text-indigo-600"></i> Cliente
                    </h2>
                    <div class="space-y-4">
                        <div>
                            <label class="block text-sm font-medium text-gray-700 mb-2 flex items-center">
                                <i class="fas fa-user mr-1 text-indigo-300"></i>Buscar Cliente (DNI o Nombre)
                            </label>
                            <div class="relative">
                                <input type="text" id="clienteSearchInput" autocomplete="off"
                                       class="w-full pl-10 px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                                       placeholder="Escribe el nombre o DNI del cliente...">
                                <i class="fas fa-search absolute left-3 top-3 text-indigo-300"></i>
                                <div id="clienteSearchResults" class="absolute w-full bg-white border border-gray-200 rounded-lg shadow-lg mt-1 hidden z-20"></div>
                                <input type="hidden" id="clienteId">
                            </div>
                            <div id="clienteSelected" class="mt-2 text-sm text-green-600 hidden"></div>
                        </div>
                        <div class="text-center">
                            <span class="text-gray-500 text-sm">o</span>
                        </div>
                        <button type="button" id="registerClientBtn"
                                class="w-full px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition-colors flex items-center justify-center gap-2">
                            <i class="fas fa-user-plus"></i> Registrar Nuevo Cliente
                        </button>
                    </div>
                </div>

                <!-- Método de Pago -->
                <div class="bg-white rounded-xl shadow-md p-6 border border-gray-100">
                    <h2 class="text-xl font-semibold text-gray-900 mb-4 flex items-center">
                        <i class="fas fa-credit-card mr-2 text-green-600"></i> M&eacute;todo de Pago
                    </h2>
                    <div class="grid grid-cols-1 gap-3">
                        <button class="payment-method-btn p-4 border border-gray-200 rounded-lg text-left flex items-center gap-2" data-method="efectivo">
                            <i class="fas fa-money-bill-wave text-green-600 text-xl"></i>
                            <div><div class="font-medium">Efectivo</div><div class="text-sm text-gray-500">Pago en efectivo</div></div>
                        </button>
                        <button class="payment-method-btn p-4 border border-gray-200 rounded-lg text-left flex items-center gap-2" data-method="tarjeta">
                            <i class="fas fa-credit-card text-blue-600 text-xl"></i>
                            <div><div class="font-medium">Tarjeta</div><div class="text-sm text-gray-500">D&eacute;bito o cr&eacute;dito</div></div>
                        </button>
                        <button class="payment-method-btn p-4 border border-gray-200 rounded-lg text-left flex items-center gap-2" data-method="transferencia">
                            <i class="fas fa-university text-purple-600 text-xl"></i>
                            <div><div class="font-medium">Transferencia</div><div class="text-sm text-gray-500">Banca por internet</div></div>
                        </button>
                        <button class="payment-method-btn p-4 border border-gray-200 rounded-lg text-left flex items-center gap-2" data-method="yape">
                            <i class="fas fa-mobile-alt text-purple-700 text-xl"></i>
                            <div><div class="font-medium">Yape</div><div class="text-sm text-gray-500">Billetera digital</div></div>
                        </button>
                        <button class="payment-method-btn p-4 border border-gray-200 rounded-lg text-left flex items-center gap-2" data-method="plin">
                            <i class="fas fa-bolt text-blue-500 text-xl"></i>
                            <div><div class="font-medium">Plin</div><div class="text-sm text-gray-500">Billetera digital</div></div>
                        </button>
                    </div>
                    <input type="hidden" id="metodoPago">
                </div>

                <!-- Total y Acciones -->
                <div class="bg-white rounded-xl shadow-md p-6 border border-gray-100">
                    <div class="space-y-4">
                        <div class="flex justify-between items-center text-lg font-medium">
                            <span><i class="fas fa-money-bill-wave text-green-400 mr-1"></i>Subtotal:</span>
                            <span id="subtotalDisplay">S/ 0.00</span>
                        </div>
                        <div class="flex justify-between items-center text-lg font-medium">
                            <span><i class="fas fa-percentage text-yellow-400 mr-1"></i>IGV (18%):</span>
                            <span id="igvDisplay">S/ 0.00</span>
                        </div>
                        <hr class="border-gray-200">
                        <div class="flex justify-between items-center text-2xl font-bold total-display p-4 rounded-lg">
                            <span><i class="fas fa-coins text-blue-200 mr-1"></i>TOTAL:</span>
                            <span id="totalDisplay">S/ 0.00</span>
                        </div>

                        <div class="space-y-3">
                            <button id="completeSaleBtn" disabled
                                    class="w-full px-6 py-3 bg-green-600 text-white font-medium rounded-lg hover:bg-green-700 transition-colors flex items-center justify-center gap-2 disabled:opacity-50 disabled:cursor-not-allowed">
                                <i class="fas fa-check"></i> Completar Venta
                            </button>
                            <button id="completeAndPrintBtn" disabled
                                    class="w-full px-6 py-3 bg-blue-600 text-white font-medium rounded-lg hover:bg-blue-700 transition-colors flex items-center justify-center gap-2 disabled:opacity-50 disabled:cursor-not-allowed">
                                <i class="fas fa-print"></i> Completar e Imprimir
                            </button>
                            <button id="saveAsPendingBtn" disabled
                                    class="w-full px-6 py-3 bg-yellow-500 text-white font-medium rounded-lg hover:bg-yellow-600 transition-colors flex items-center justify-center gap-2 disabled:opacity-50 disabled:cursor-not-allowed">
                                <i class="fas fa-save"></i> Guardar como Pendiente
                            </button>
                            <button id="cancelSaleBtn"
                                    class="w-full px-6 py-3 bg-red-600 text-white font-medium rounded-lg hover:bg-red-700 transition-colors flex items-center justify-center gap-2">
                                <i class="fas fa-times"></i> Cancelar Venta
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- ===== Modal: Cámara para escanear código ===== -->
<div id="cameraModal" class="fixed inset-0 bg-black/70 backdrop-blur-sm flex items-center justify-center z-50 hidden transition-opacity duration-300">
    <div class="bg-white rounded-lg p-6 max-w-2xl w-full mx-4 overflow-y-auto max-h-[90vh] relative">
        <button id="closeCameraBtn" class="absolute top-2 right-3 text-gray-500 hover:text-red-500">
            <i class="fas fa-times text-xl"></i>
        </button>
        <h3 class="text-lg font-semibold mb-3">Escanear C&oacute;digo de Barras</h3>
        <div id="cameraPreview"></div>
        <p class="text-center text-sm text-gray-600 mt-2">Apunta la c&aacute;mara al c&oacute;digo de barras</p>
    </div>
</div>

<!-- ===== Modal: Registrar Nuevo Cliente ===== -->
<div id="registerClientModal" class="fixed inset-0 bg-black/70 backdrop-blur-sm flex items-center justify-center z-50 hidden transition-opacity duration-300">
    <div class="bg-white rounded-lg p-6 max-w-2xl w-full mx-4 overflow-y-auto max-h-[90vh]">
        <div class="flex items-center justify-between mb-4">
            <h3 class="text-xl font-semibold text-gray-900">Registrar Nuevo Cliente</h3>
            <button id="closeClientModal" class="text-gray-400 hover:text-gray-600">
                <i class="fas fa-times text-xl"></i>
            </button>
        </div>
        <form id="clientForm" class="space-y-6">
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div class="md:col-span-2">
                    <label class="block text-sm font-medium text-gray-700 mb-1">Nombre Completo <span class="text-red-500">*</span></label>
                    <input type="text" name="nombre" required class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Correo Electr&oacute;nico <span class="text-red-500">*</span></label>
                    <input type="email" name="email" required class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Documento (DNI/RUC)</label>
                    <input type="text" name="documento" maxlength="11" class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Tel&eacute;fono</label>
                    <input type="text" name="telefono" maxlength="9" class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Direcci&oacute;n</label>
                    <input type="text" name="direccion" class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500">
                </div>
            </div>
            <div class="flex flex-col sm:flex-row justify-end gap-3 pt-4 border-t border-gray-200">
                <button type="button" id="cancelClientBtn" class="px-5 py-2 bg-gray-200 text-gray-700 rounded-md hover:bg-gray-300">Cancelar</button>
                <button type="submit" class="px-5 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 flex items-center justify-center">
                    <i class="fas fa-save mr-2"></i>Registrar Cliente
                </button>
            </div>
        </form>
    </div>
</div>

<%-- ============================================================
     JAVASCRIPT - Lógica del POS
     IMPORTANTE: NO usar template literals (backticks) con ${} porque
     JSP los interpreta como Expression Language. Usar concatenación '+'.
     ============================================================ --%>
<script>
// ===== Variables globales =====
// Estas SÍ son expresiones EL de JSP (se resuelven en el servidor)
var ctx = '${ctx}';
var csrf = '${sessionScope.csrfToken}';
var cart = [];
var selectedPaymentMethod = null;

/**
 * Formatea un número a moneda con 2 decimales
 */
function fmt(n) { return parseFloat(n).toFixed(2); }

/**
 * Escapa HTML para prevenir XSS al insertar datos dinámicos
 */
function escHtml(str) {
    if (!str) return '';
    return String(str).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;').replace(/'/g,'&#39;');
}

/**
 * Muestra una notificación con SweetAlert2
 */
function showNotification(msg, type) {
    Swal.fire({
        toast: true, position: 'top-end', showConfirmButton: false,
        timer: 3000, timerProgressBar: true,
        icon: type === 'error' ? 'error' : 'success',
        title: msg
    });
}

// ============================================================
// INICIALIZACIÓN al cargar el DOM
// ============================================================
document.addEventListener('DOMContentLoaded', function() {
    document.getElementById('barcodeInput').focus();
    setupBarcodeScanner();
    setupProductSearch();
    setupPaymentMethods();
    setupClientSearch();
    setupClientModal();
    setupSaleActions();
    setupCameraButton();
});

// ============================================================
// LECTOR DE CÓDIGO DE BARRAS
// ============================================================
function setupBarcodeScanner() {
    var barcodeInput = document.getElementById('barcodeInput');

    barcodeInput.addEventListener('keypress', function(e) {
        if (e.key === 'Enter') {
            e.preventDefault();
            var barcode = this.value.trim();
            if (barcode) {
                searchProductByBarcode(barcode);
                this.value = '';
            }
        }
    });

    // Auto-focus inteligente: al hacer click en fondo, volver al input de barras
    document.body.addEventListener('click', function(e) {
        var noRefocus = ['input','select','button','a','.search-result-item','.cart-item','.swal2-container'];
        var shouldRefocus = true;
        for (var i = 0; i < noRefocus.length; i++) {
            if (e.target.closest(noRefocus[i])) { shouldRefocus = false; break; }
        }
        if (shouldRefocus) setTimeout(function() { barcodeInput.focus(); }, 100);
    });
}

/**
 * Busca un producto por su código de barras
 * Respuesta esperada: { success: true, producto: { id, nombre, precio, ... } }
 */
function searchProductByBarcode(barcode) {
    fetch(ctx + '/api/pos/buscar-producto?codigo=' + encodeURIComponent(barcode))
        .then(function(r) {
            return r.json().then(function(data) {
                if (!r.ok) throw new Error(data.message || 'Error ' + r.status);
                return data;
            });
        })
        .then(function(data) {
            if (data.success) {
                addProductToCart(data.producto);
                showNotification('Producto agregado al carrito', 'success');
            } else {
                showNotification(data.message || 'Producto no encontrado', 'error');
            }
        })
        .catch(function(error) {
            var msg = 'Error al buscar producto';
            if (error.message.indexOf('no encontrado') >= 0) msg = 'Codigo "' + barcode + '" no encontrado';
            else if (error.message.indexOf('sin stock') >= 0) msg = 'Producto sin stock disponible';
            else if (error.message.indexOf('no disponible') >= 0) msg = 'Producto no disponible';
            else msg = error.message;
            showNotification(msg, 'error');
        });
}

// ============================================================
// BÚSQUEDA DE PRODUCTOS POR NOMBRE
// ============================================================
function setupProductSearch() {
    var searchInput = document.getElementById('productSearchInput');
    var searchResults = document.getElementById('searchResults');
    var searchTimeout;

    searchInput.addEventListener('input', function() {
        clearTimeout(searchTimeout);
        var query = this.value.trim();
        if (query.length < 2) { searchResults.classList.add('hidden'); return; }
        searchTimeout = setTimeout(function() { searchProducts(query); }, 300);
    });

    // Ocultar dropdown al hacer click fuera
    document.addEventListener('click', function(e) {
        if (!searchInput.contains(e.target) && !searchResults.contains(e.target)) {
            searchResults.classList.add('hidden');
        }
    });
}

/**
 * Busca productos por término
 * Respuesta esperada: { success: true, productos: [ ... ] }
 */
function searchProducts(query) {
    fetch(ctx + '/api/pos/buscar-productos?termino=' + encodeURIComponent(query))
        .then(function(r) {
            return r.json().then(function(data) {
                if (!r.ok) throw new Error(data.message || 'Error ' + r.status);
                return data;
            });
        })
        .then(function(data) {
            if (data.success) {
                displaySearchResults(data.productos);
            } else {
                showNotification(data.message || 'Error al buscar productos', 'error');
            }
        })
        .catch(function(error) { showNotification(error.message, 'error'); });
}

/**
 * Renderiza los resultados de búsqueda en el dropdown.
 * Usa concatenación de strings (NO template literals) para evitar conflicto con JSP EL.
 */
function displaySearchResults(products) {
    var searchResults = document.getElementById('searchResults');
    if (!products || products.length === 0) {
        searchResults.innerHTML = '<div class="p-4 text-center text-gray-500">No se encontraron productos</div>';
    } else {
        // Guardar productos en variable global temporal para acceder desde onclick
        window._searchProducts = products;
        var html = '';
        for (var i = 0; i < products.length; i++) {
            var p = products[i];
            html += '<div class="search-result-item p-3 border-b border-gray-100 cursor-pointer hover:bg-gray-50"'
                  + ' onclick="addProductToCart(window._searchProducts[' + i + ']); document.getElementById(\'searchResults\').classList.add(\'hidden\'); document.getElementById(\'productSearchInput\').value = \'\';">'
                  + '<div class="flex items-center justify-between"><div>'
                  + '<div class="font-medium text-gray-900">' + escHtml(p.nombre) + ' <span class="text-xs text-gray-400">[' + escHtml(p.unidad_abreviatura || 'und') + ']</span></div>'
                  + '<div class="text-sm text-gray-500">' + escHtml(p.codigo_barras || '') + ' - ' + escHtml(p.categoria || '') + '</div>'
                  + '</div><div class="text-right">'
                  + '<div class="font-semibold text-green-600">' + (p.precio_formateado || 'S/ ' + fmt(p.precio)) + '</div>'
                  + '<div class="text-sm text-gray-500">Stock: ' + p.stock + ' ' + escHtml(p.unidad_abreviatura || 'und') + '</div>'
                  + '</div></div></div>';
        }
        searchResults.innerHTML = html;
    }
    searchResults.classList.remove('hidden');
}

// ============================================================
// CARRITO DE COMPRAS
// ============================================================

/**
 * Agrega un producto al carrito. Si ya existe, incrementa cantidad.
 */
function addProductToCart(product) {
    var precio = parseFloat(product.precio);
    var existing = null;
    for (var i = 0; i < cart.length; i++) {
        if (cart[i].id === product.id) { existing = cart[i]; break; }
    }
    if (existing) {
        existing.cantidad += 1;
        existing.subtotal = existing.cantidad * existing.precio_unitario;
    } else {
        cart.push({
            id: product.id,
            nombre: product.nombre,
            codigo_barras: product.codigo_barras,
            precio_unitario: precio,
            cantidad: 1,
            subtotal: precio,
            stock: parseFloat(product.stock) || 999,
            unidad_abreviatura: product.unidad_abreviatura || 'und',
            permite_decimales: product.permite_decimales || false
        });
    }
    renderCart();
}

/**
 * Renderiza el carrito completo con cantidades editables.
 * Usa concatenación de strings para evitar conflicto con JSP EL.
 */
function renderCart() {
    var cartItems = document.getElementById('cartItems');
    var cartCount = document.getElementById('cartCount');

    if (cart.length === 0) {
        cartItems.innerHTML = '<div class="text-center text-gray-500 py-8">'
            + '<i class="fas fa-shopping-cart text-4xl mb-4"></i>'
            + '<p class="text-lg font-medium">Carrito vac\u00edo</p>'
            + '<p class="text-sm">Escanea productos para comenzar</p></div>';
        cartCount.classList.add('hidden');
    } else {
        cartCount.textContent = cart.length;
        cartCount.classList.remove('hidden');
        var html = '';
        for (var i = 0; i < cart.length; i++) {
            var item = cart[i];
            var step = item.permite_decimales ? '0.001' : '1';
            var min = item.permite_decimales ? '0.001' : '1';
            var stockClass = item.cantidad > item.stock ? ' stock-warning' : '';
            html += '<div class="cart-item flex items-center gap-3 p-3 bg-gray-50 rounded-lg' + stockClass + '">'
                + '<div class="flex-1 min-w-0">'
                + '<p class="text-sm font-medium text-gray-800 truncate">' + escHtml(item.nombre) + '</p>'
                + '<p class="text-xs text-gray-500">S/ ' + fmt(item.precio_unitario) + ' c/u \u00b7 ' + escHtml(item.unidad_abreviatura) + '</p>';
            if (item.cantidad > item.stock) {
                html += '<p class="text-xs text-red-500 font-medium">\u26a0 Excede stock (' + item.stock + ')</p>';
            }
            html += '</div>'
                + '<input type="number" step="' + step + '" min="' + min + '" value="' + item.cantidad + '"'
                + ' onchange="updateQuantity(' + i + ', this.value)"'
                + ' class="quantity-input px-2 py-1 border rounded text-center">'
                + '<span class="text-sm font-semibold text-gray-700 w-24 text-right">S/ ' + fmt(item.cantidad * item.precio_unitario) + '</span>'
                + '<button onclick="removeItem(' + i + ')" class="text-red-500 hover:text-red-700 p-1"><i class="fas fa-times"></i></button>'
                + '</div>';
        }
        cartItems.innerHTML = html;
    }
    updateTotals();
    updateActionButtons();
}

/**
 * Actualiza la cantidad de un item del carrito
 */
function updateQuantity(idx, val) {
    var cantidad = parseFloat(val);
    if (cantidad > 0) {
        cart[idx].cantidad = cantidad;
        cart[idx].subtotal = cantidad * cart[idx].precio_unitario;
    }
    renderCart();
}

/**
 * Elimina un item del carrito
 */
function removeItem(idx) {
    cart.splice(idx, 1);
    renderCart();
}

/**
 * Calcula y muestra subtotal, IGV (18%) y total
 */
function updateTotals() {
    var total = 0;
    for (var i = 0; i < cart.length; i++) {
        total += cart[i].cantidad * cart[i].precio_unitario;
    }
    var subtotal = total / 1.18;
    var igv = total - subtotal;
    document.getElementById('subtotalDisplay').textContent = 'S/ ' + fmt(subtotal);
    document.getElementById('igvDisplay').textContent = 'S/ ' + fmt(igv);
    document.getElementById('totalDisplay').textContent = 'S/ ' + fmt(total);
}

/**
 * Habilita/deshabilita botones de acción según estado del carrito
 */
function updateActionButtons() {
    var hasItems = cart.length > 0;
    var hasPayment = !!selectedPaymentMethod;
    var canComplete = hasItems && hasPayment;
    document.getElementById('completeSaleBtn').disabled = !canComplete;
    document.getElementById('completeAndPrintBtn').disabled = !canComplete;
    document.getElementById('saveAsPendingBtn').disabled = !hasItems;
}

// ============================================================
// MÉTODOS DE PAGO
// ============================================================
function setupPaymentMethods() {
    var btns = document.querySelectorAll('.payment-method-btn');
    for (var i = 0; i < btns.length; i++) {
        btns[i].addEventListener('click', function() {
            var all = document.querySelectorAll('.payment-method-btn');
            for (var j = 0; j < all.length; j++) all[j].classList.remove('active');
            this.classList.add('active');
            selectedPaymentMethod = this.getAttribute('data-method');
            document.getElementById('metodoPago').value = selectedPaymentMethod;
            updateActionButtons();
        });
    }
}

// ============================================================
// BÚSQUEDA DE CLIENTE (autocompletar)
// ============================================================
function setupClientSearch() {
    var input = document.getElementById('clienteSearchInput');
    var results = document.getElementById('clienteSearchResults');
    var timeout;

    input.addEventListener('input', function() {
        var q = this.value.trim();
        if (q.length < 2) {
            results.innerHTML = '';
            results.classList.add('hidden');
            document.getElementById('clienteId').value = '';
            return;
        }
        clearTimeout(timeout);
        timeout = setTimeout(function() {
            fetch(ctx + '/api/pos/buscar-cliente?q=' + encodeURIComponent(q))
                .then(function(r) { return r.json(); })
                .then(function(data) {
                    if (data.length === 0) {
                        results.innerHTML = '<div class="p-3 text-gray-500">No se encontraron clientes</div>';
                        results.classList.remove('hidden');
                        return;
                    }
                    // Guardar en variable global para acceso desde onclick
                    window._clienteResults = data;
                    var html = '';
                    for (var i = 0; i < data.length; i++) {
                        var c = data[i];
                        html += '<div class="p-3 hover:bg-indigo-50 cursor-pointer flex flex-col sm:flex-row sm:items-center gap-2 border-b last:border-b-0"'
                            + ' onclick="selectCliente(' + i + ')">'
                            + '<span class="font-semibold text-indigo-700">' + escHtml(c.nombre) + '</span>'
                            + '<span class="text-xs text-gray-500">DNI: ' + escHtml(c.documento || '-') + '</span>'
                            + '<span class="text-xs text-gray-400">' + escHtml(c.email || '') + '</span>'
                            + '</div>';
                    }
                    results.innerHTML = html;
                    results.classList.remove('hidden');
                });
        }, 250);
    });

    // Cerrar dropdown al click fuera
    document.addEventListener('click', function(e) {
        if (!results.contains(e.target) && e.target !== input) results.classList.add('hidden');
    });
}

/**
 * Selecciona un cliente del dropdown de resultados
 */
function selectCliente(idx) {
    var c = window._clienteResults[idx];
    document.getElementById('clienteSearchInput').value = c.nombre;
    document.getElementById('clienteId').value = c.id;
    document.getElementById('clienteSelected').textContent = '\u2713 ' + c.nombre;
    document.getElementById('clienteSelected').classList.remove('hidden');
    document.getElementById('clienteSearchResults').classList.add('hidden');
}

// ============================================================
// MODAL: REGISTRAR NUEVO CLIENTE
// ============================================================
function setupClientModal() {
    var modal = document.getElementById('registerClientModal');
    var form = document.getElementById('clientForm');

    document.getElementById('registerClientBtn').addEventListener('click', function() { modal.classList.remove('hidden'); });
    document.getElementById('closeClientModal').addEventListener('click', function() { modal.classList.add('hidden'); });
    document.getElementById('cancelClientBtn').addEventListener('click', function() { modal.classList.add('hidden'); });

    form.addEventListener('submit', function(e) {
        e.preventDefault();
        var fd = new FormData(this);
        fd.append('csrfToken', csrf);
        fetch(ctx + '/api/pos/registrar-cliente', {
            method: 'POST',
            headers: {'Content-Type': 'application/x-www-form-urlencoded', 'X-Requested-With': 'XMLHttpRequest'},
            body: new URLSearchParams(fd)
        }).then(function(r) { return r.json(); }).then(function(j) {
            if (j.success) {
                document.getElementById('clienteId').value = j.cliente.id;
                document.getElementById('clienteSearchInput').value = j.cliente.nombre;
                document.getElementById('clienteSelected').textContent = '\u2713 ' + j.cliente.nombre;
                document.getElementById('clienteSelected').classList.remove('hidden');
                modal.classList.add('hidden');
                form.reset();
                showNotification('Cliente registrado correctamente', 'success');
            } else {
                Swal.fire('Error', j.message || 'No se pudo crear el cliente', 'error');
            }
        });
    });
}

// ============================================================
// ACCIONES DE VENTA (Completar, Imprimir, Pendiente, Cancelar)
// ============================================================
function setupSaleActions() {
    document.getElementById('completeSaleBtn').addEventListener('click', function() { registrarVenta(false); });
    document.getElementById('completeAndPrintBtn').addEventListener('click', function() { registrarVenta(true); });
    document.getElementById('saveAsPendingBtn').addEventListener('click', function() { guardarPendiente(); });
    document.getElementById('cancelSaleBtn').addEventListener('click', function() { cancelarVenta(); });
}

/**
 * Registra la venta enviando los datos al servidor
 * @param {boolean} imprimir - Si true, redirige a la vista de impresión
 */
function registrarVenta(imprimir) {
    if (cart.length === 0) return Swal.fire('Carrito vac\u00edo', 'Agrega productos antes de cobrar', 'warning');
    if (!selectedPaymentMethod) return Swal.fire('M\u00e9todo de pago', 'Selecciona un m\u00e9todo de pago', 'warning');

    var total = 0;
    var productos = [];
    for (var i = 0; i < cart.length; i++) {
        total += cart[i].cantidad * cart[i].precio_unitario;
        productos.push({ producto_id: cart[i].id, cantidad: cart[i].cantidad, precio_unitario: cart[i].precio_unitario });
    }

    var formData = new URLSearchParams();
    formData.append('csrfToken', csrf);
    formData.append('cliente_id', document.getElementById('clienteId').value || '');
    formData.append('metodo_pago', selectedPaymentMethod);
    formData.append('total', total.toFixed(2));
    formData.append('productos_json', JSON.stringify(productos));

    fetch(ctx + '/ventas?accion=registrar', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded', 'X-Requested-With': 'XMLHttpRequest'},
        body: formData
    }).then(function(r) { return r.json(); }).then(function(j) {
        if (j.success) {
            Swal.fire({icon: 'success', title: '\u00a1Venta registrada!', text: 'Venta #' + j.venta_id, timer: 2000, showConfirmButton: false})
                .then(function() {
                    if (imprimir) {
                        window.open(j.redirect_url, '_blank');
                        window.location.href = ctx + '/ventas?accion=crear';
                    } else {
                        window.location.href = j.redirect_url;
                    }
                });
        } else {
            Swal.fire('Error', j.message, 'error');
        }
    }).catch(function(err) { Swal.fire('Error', 'Error de conexi\u00f3n: ' + err.message, 'error'); });
}

/**
 * Guarda la venta como pendiente (sin completar)
 */
function guardarPendiente() {
    Swal.fire({
        icon: 'info', title: 'Funci\u00f3n en desarrollo',
        text: 'Guardar como pendiente estar\u00e1 disponible pr\u00f3ximamente.',
        timer: 2500, showConfirmButton: false
    });
}

/**
 * Cancela la venta actual y limpia el carrito
 */
function cancelarVenta() {
    if (cart.length === 0) return;
    Swal.fire({
        title: '\u00bfCancelar venta?',
        text: 'Se vaciar\u00e1 el carrito actual.',
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#ef4444',
        confirmButtonText: 'S\u00ed, cancelar',
        cancelButtonText: 'No'
    }).then(function(result) {
        if (result.isConfirmed) {
            cart = [];
            selectedPaymentMethod = null;
            var allBtns = document.querySelectorAll('.payment-method-btn');
            for (var i = 0; i < allBtns.length; i++) allBtns[i].classList.remove('active');
            document.getElementById('metodoPago').value = '';
            document.getElementById('clienteId').value = '';
            document.getElementById('clienteSearchInput').value = '';
            document.getElementById('clienteSelected').classList.add('hidden');
            renderCart();
            showNotification('Venta cancelada', 'success');
            document.getElementById('barcodeInput').focus();
        }
    });
}

// ============================================================
// CÁMARA MÓVIL (solo visible en dispositivos móviles)
// ============================================================
function setupCameraButton() {
    var openBtn = document.getElementById('openCameraBtn');
    var modal = document.getElementById('cameraModal');
    var closeBtn = document.getElementById('closeCameraBtn');

    // Mostrar botón cámara solo en móviles
    if (/Mobi|Android|iPhone|iPad/i.test(navigator.userAgent)) {
        openBtn.classList.remove('hidden');
    }

    openBtn.addEventListener('click', function() {
        modal.classList.remove('hidden');
        if (typeof Html5Qrcode !== 'undefined') {
            startCameraScanner();
        } else {
            Swal.fire('C\u00e1mara', 'Librer\u00eda de c\u00e1mara no disponible. Usa un esc\u00e1ner f\u00edsico.', 'info');
            modal.classList.add('hidden');
        }
    });

    closeBtn.addEventListener('click', function() {
        modal.classList.add('hidden');
        if (window.html5QrCodeScanner) {
            window.html5QrCodeScanner.stop().then(function() {
                document.getElementById('cameraPreview').innerHTML = '';
            }).catch(function() {});
        }
    });
}

/**
 * Inicia el escáner de cámara usando html5-qrcode
 */
function startCameraScanner() {
    var html5QrCode = new Html5Qrcode('cameraPreview');
    window.html5QrCodeScanner = html5QrCode;

    Html5Qrcode.getCameras().then(function(devices) {
        if (devices && devices.length > 0) {
            var rearCamera = null;
            for (var i = 0; i < devices.length; i++) {
                if (/back|rear|environment/i.test(devices[i].label)) { rearCamera = devices[i]; break; }
            }
            if (!rearCamera) rearCamera = devices[0];
            html5QrCode.start(
                rearCamera.id,
                { fps: 10, qrbox: 250 },
                function(decodedText) {
                    document.getElementById('barcodeInput').value = decodedText;
                    searchProductByBarcode(decodedText);
                    document.getElementById('cameraModal').classList.add('hidden');
                    html5QrCode.stop().then(function() { document.getElementById('cameraPreview').innerHTML = ''; });
                },
                function() {} // Errores de escaneo ignorados
            );
        } else {
            Swal.fire('Sin c\u00e1maras', 'No se encontraron c\u00e1maras disponibles', 'warning');
        }
    }).catch(function() {
        Swal.fire('C\u00e1mara no disponible', 'El navegador no permite acceder a la c\u00e1mara.', 'error');
    });
}
</script>

<!-- CDN html5-qrcode para escaneo con cámara (solo se usa en móviles) -->
<script src="https://unpkg.com/html5-qrcode" type="text/javascript" defer></script>

<%@ include file="../layout/footer.jsp" %>
