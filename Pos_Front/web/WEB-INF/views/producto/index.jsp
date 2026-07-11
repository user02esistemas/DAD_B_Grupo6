<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Productos" scope="request" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     GESTIÓN DE PRODUCTOS
     Migrado desde el diseño Laravel blade:
     - Cabecera con título e iconos destacados en verde
     - Panel de filtros responsivos estilizados en verde suave
     - Tabla responsiva de productos con stock e indicador de criticidad
     - Modal de doble columna con inputs pulidos, focus-ring y overlays desenfocados
     ============================================================ --%>

<div class="bg-white p-6 rounded-2xl shadow-md mb-6 border border-gray-100 animate-fade-in">
    <!-- Título y botones -->
    <div class="flex flex-col gap-4 md:flex-row md:items-center md:justify-between mb-6">
        <div>
            <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
                <i class="fas fa-boxes text-green-600"></i> Gest&oacute;n de Productos
            </h1>
            <p class="text-gray-500 text-sm mt-1">Administra los productos del inventario y controla stock en tiempo real</p>
        </div>
        <div class="flex flex-col sm:flex-row gap-3 w-full sm:w-auto">
            <c:if test="${sessionScope.usuario.tienePermiso('producto-crear')}">
                <button onclick="abrirModalCrear()"
                    class="w-full sm:w-auto flex items-center justify-center px-4 py-2.5 bg-gradient-to-r from-green-600 to-emerald-600 text-white rounded-lg hover:from-green-700 hover:to-emerald-700 transition shadow-sm font-medium">
                    <i class="fas fa-plus-circle mr-2"></i> Agregar Producto
                </button>
            </c:if>
            <a href="${ctx}/crud?tipo=categoria&accion=listar"
                class="w-full sm:w-auto flex items-center justify-center px-4 py-2.5 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded-lg transition font-medium">
                <i class="fas fa-tags mr-2"></i> Ir a Categor&iacute;as
            </a>
        </div>
    </div>

    <!-- Filtros -->
    <div class="bg-green-50/50 p-4 rounded-xl mb-6 border border-green-100">
        <form method="GET" action="${ctx}/productos" class="space-y-4">
            <input type="hidden" name="accion" value="listar">
            <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-12 gap-4 items-end">
                <div class="sm:col-span-2 md:col-span-4">
                    <label class="block text-sm font-medium text-green-700 mb-1">Buscar producto</label>
                    <div class="relative">
                        <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                            <i class="fas fa-search text-green-400"></i>
                        </div>
                        <input type="text" name="texto" value="${fn:escapeXml(param.texto)}" placeholder="Nombre o c&oacute;digo..."
                            class="pl-10 w-full px-4 py-2 border border-green-300 rounded-lg focus:ring-2 focus:ring-green-400 focus:border-transparent outline-none text-sm bg-white">
                    </div>
                </div>
                <div class="sm:col-span-2 md:col-span-4">
                    <label class="block text-sm font-medium text-green-700 mb-1">Categor&iacute;a</label>
                    <select name="categoria_id" class="w-full px-3 py-2 border border-green-300 rounded-lg focus:ring-2 focus:ring-green-400 outline-none text-sm bg-white">
                        <option value="">Todas las categor&iacute;as</option>
                        <c:forEach var="cat" items="${categorias}">
                            <option value="${cat.id}" ${param.categoria_id == cat.id.toString() ? 'selected' : ''}>${cat.nombre}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="sm:col-span-1 md:col-span-2">
                    <label class="block text-sm font-medium text-green-700 mb-1">Estado</label>
                    <select name="estado" class="w-full px-3 py-2 border border-green-300 rounded-lg focus:ring-2 focus:ring-green-400 outline-none text-sm bg-white">
                        <option value="">Todos</option>
                        <option value="1" ${param.estado == '1' ? 'selected' : ''}>Activos</option>
                        <option value="0" ${param.estado == '0' ? 'selected' : ''}>Inactivos</option>
                    </select>
                </div>
                <div class="sm:col-span-2 md:col-span-2 flex gap-2">
                    <button type="submit"
                        class="flex-1 px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg transition font-medium text-sm shadow-sm flex items-center justify-center gap-1">
                        <i class="fas fa-filter"></i> Filtrar
                    </button>
                    <a href="${ctx}/productos?accion=listar"
                        class="flex-1 px-4 py-2 bg-gray-200 hover:bg-gray-300 text-gray-700 rounded-lg transition font-medium text-sm shadow-sm text-center flex items-center justify-center gap-1">
                        <i class="fas fa-sync-alt"></i> Limpiar
                    </a>
                </div>
            </div>
        </form>
    </div>

    <!-- Tabla -->
    <div class="overflow-x-auto rounded-xl border border-gray-200 shadow-sm">
        <table class="min-w-full divide-y divide-gray-200 text-sm">
            <thead class="bg-gray-50 text-xs text-gray-500 uppercase tracking-wider">
                <tr>
                    <th class="px-4 py-3.5 text-left font-semibold">ID</th>
                    <th class="px-4 py-3.5 text-left font-semibold">Nombre</th>
                    <th class="px-4 py-3.5 text-left font-semibold">C&oacute;digo</th>
                    <th class="px-4 py-3.5 text-left font-semibold">Categor&iacute;a</th>
                    <th class="px-4 py-3.5 text-right font-semibold">Precio Venta</th>
                    <th class="px-4 py-3.5 text-right font-semibold">Stock</th>
                    <th class="px-4 py-3.5 text-left font-semibold">Estado</th>
                    <th class="px-4 py-3.5 text-right font-semibold">Acciones</th>
                </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
                <c:forEach var="p" items="${registros}">
                    <tr class="hover:bg-gray-50/50 transition duration-150">
                        <td class="px-4 py-4 whitespace-nowrap font-medium text-gray-700">#${p.id}</td>
                        <td class="px-4 py-4 whitespace-nowrap font-bold text-gray-900">${p.nombre}</td>
                        <td class="px-4 py-4 whitespace-nowrap text-gray-600">${empty p.codigoBarras ? '—' : p.codigoBarras}</td>
                        <td class="px-4 py-4 whitespace-nowrap text-gray-600">${empty p.categoria ? '—' : p.categoria.nombre}</td>
                        <td class="px-4 py-4 whitespace-nowrap text-right font-medium text-green-700">S/ ${p.precio}</td>
                        <td class="px-4 py-4 whitespace-nowrap text-right">
                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-semibold ${p.stock <= 10 ? 'bg-red-100 text-red-800' : 'bg-green-100 text-green-800'}">
                                ${p.stock} ${empty p.unidadMedida ? 'und' : p.unidadMedida.abreviatura}
                            </span>
                        </td>
                        <td class="px-4 py-4 whitespace-nowrap">
                            <c:choose>
                                <c:when test="${p.estado}">
                                    <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-green-100 text-green-800">
                                        <i class="fas fa-check-circle mr-1 mt-0.5"></i> Activo
                                    </span>
                                </c:when>
                                <c:otherwise>
                                    <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-red-100 text-red-800">
                                        <i class="fas fa-times-circle mr-1 mt-0.5"></i> Inactivo
                                    </span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td class="px-4 py-4 whitespace-nowrap text-right text-sm">
                            <div class="flex justify-end gap-2">
                                <c:if test="${sessionScope.usuario.tienePermiso('producto-editar')}">
                                    <button onclick='editarProducto(${p.id})'
                                        class="text-blue-600 hover:text-blue-900 p-1.5 rounded-full hover:bg-blue-50 transition" title="Editar">
                                        <i class="fas fa-edit w-4 h-4"></i>
                                    </button>
                                </c:if>
                                <c:if test="${sessionScope.usuario.tienePermiso('producto-eliminar')}">
                                    <button onclick="eliminarProducto(${p.id})"
                                        class="text-red-600 hover:text-red-900 p-1.5 rounded-full hover:bg-red-50 transition" title="Eliminar">
                                        <i class="fas fa-trash w-4 h-4"></i>
                                    </button>
                                </c:if>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty registros}">
                    <tr>
                        <td colspan="8" class="px-6 py-12 text-center text-gray-500">
                            <div class="flex flex-col items-center justify-center">
                                <i class="fas fa-box-open text-4xl text-gray-300 mb-3"></i>
                                <p class="text-sm font-medium">No hay productos en la categor&iacute;a o filtro seleccionado</p>
                            </div>
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<!-- Modal Crear/Editar -->
<div id="modalProducto" class="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 hidden items-center justify-center p-4">
    <div class="bg-white rounded-2xl shadow-2xl max-w-2xl w-full overflow-hidden border border-gray-100 transform transition-all duration-300 max-h-[90vh] flex flex-col">
        <div class="px-6 py-4 border-b border-gray-200 flex items-center justify-between sticky top-0 bg-white z-10">
            <h3 id="modalTitulo" class="text-lg font-bold text-gray-800">Nuevo producto</h3>
            <button onclick="cerrarModal()" class="text-gray-400 hover:text-gray-600">
                <i class="fas fa-times text-lg"></i>
            </button>
        </div>
        <form id="formProducto" method="POST" action="${ctx}/productos" class="p-6 space-y-4 overflow-y-auto flex-1">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="accion" id="accionInput" value="guardar">
            <input type="hidden" name="id" id="idInput">
            
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div class="col-span-1 sm:col-span-2">
                    <label class="block text-sm font-medium text-gray-700 mb-1">Nombre *</label>
                    <input type="text" name="nombre" id="nombreInput" required maxlength="255"
                           class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent outline-none">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">C&oacute;digo de barras</label>
                    <input type="text" name="codigo_barras" id="codigoInput" maxlength="50"
                           class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent outline-none">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Categor&iacute;a *</label>
                    <select name="categoria_id" id="categoriaInput" required class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 outline-none bg-white">
                        <option value="">Seleccione...</option>
                        <c:forEach var="cat" items="${categorias}">
                            <option value="${cat.id}">${cat.nombre}</option>
                        </c:forEach>
                    </select>
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Unidad de medida</label>
                    <select name="unidad_medida_id" id="unidadInput" class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 outline-none bg-white">
                        <option value="">Sin unidad</option>
                        <c:forEach var="u" items="${unidadesMedida}">
                            <option value="${u.id}">${u.nombre} (${u.abreviatura})</option>
                        </c:forEach>
                    </select>
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Precio venta *</label>
                    <input type="number" step="0.01" min="0" name="precio" id="precioInput" required
                           class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent outline-none">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Precio compra</label>
                    <input type="number" step="0.01" min="0" name="precio_compra" id="precioCInput" value="0"
                           class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent outline-none">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Estado</label>
                    <select name="estado" id="estadoInput" class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 outline-none bg-white">
                        <option value="1">Activo</option>
                        <option value="0">Inactivo</option>
                    </select>
                </div>
            </div>
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Descripci&oacute;n</label>
                <textarea name="descripcion" id="descripcionInput" rows="2" maxlength="1000"
                          class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent outline-none"></textarea>
            </div>
            
            <div class="flex justify-end gap-3 pt-3 border-t border-gray-100 sticky bottom-0 bg-white">
                <button type="button" onclick="cerrarModal()" class="px-5 py-2 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition font-medium">Cancelar</button>
                <button type="submit" class="px-5 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition font-medium flex items-center gap-1">
                    <i class="fas fa-save"></i> Guardar
                </button>
            </div>
        </form>
    </div>
</div>

<script>
function abrirModalCrear() {
    document.getElementById('modalTitulo').textContent = 'Nuevo producto';
    document.getElementById('accionInput').value = 'guardar';
    var fields = ['id','nombre','codigo','categoria','unidad','precio','precioC','estado','descripcion'];
    for(var i=0; i<fields.length; i++) {
        var el = document.getElementById(fields[i]+'Input');
        if (el) el.value = (fields[i] === 'estado') ? '1' : '';
    }
    document.getElementById('modalProducto').classList.remove('hidden');
    document.getElementById('modalProducto').classList.add('flex');
}
function cerrarModal() {
    document.getElementById('modalProducto').classList.add('hidden');
    document.getElementById('modalProducto').classList.remove('flex');
}
function editarProducto(id) {
    fetch('${ctx}/productos?accion=api_editar&id=' + id, {credentials: 'same-origin'})
        .then(function(r) { return r.text().then(function(t) { return {status: r.status, text: t}; }); })
        .then(function(r) {
            if (!r.text) {
                Swal.fire('Error', 'Respuesta vacía del servidor (status ' + r.status + ')', 'error');
                return;
            }
            var j;
            try { j = JSON.parse(r.text); }
            catch (e) {
                Swal.fire('Error', 'JSON inválido: ' + r.text.substring(0, 200), 'error');
                return;
            }
            if (!j.success) return Swal.fire('Error', j.message, 'error');
            var p = j.data;
            document.getElementById('modalTitulo').textContent = 'Editar producto';
            document.getElementById('accionInput').value = 'actualizar';
            document.getElementById('idInput').value = p.id;
            document.getElementById('nombreInput').value = p.nombre || '';
            document.getElementById('codigoInput').value = p.codigoBarras || '';
            document.getElementById('categoriaInput').value = p.categoriaId || '';
            document.getElementById('unidadInput').value = p.unidadMedidaId || '';
            document.getElementById('precioInput').value = p.precio || '';
            document.getElementById('precioCInput').value = p.precioCompra || 0;
            document.getElementById('estadoInput').value = p.estado ? '1' : '0';
            document.getElementById('descripcionInput').value = p.descripcion || '';
            document.getElementById('modalProducto').classList.remove('hidden');
            document.getElementById('modalProducto').classList.add('flex');
        }).catch(function(err) { Swal.fire('Error', 'Fetch falló: ' + err.message, 'error'); });
}
function eliminarProducto(id) {
    Swal.fire({
        title: '¿Eliminar producto?',
        text: 'Esta acción no se puede deshacer',
        icon: 'warning', 
        showCancelButton: true,
        confirmButtonColor: '#dc2626', 
        cancelButtonColor: '#6b7280',
        confirmButtonText: 'Sí, eliminar',
        cancelButtonText: 'Cancelar'
    }).then(function(r) {
        if (r.isConfirmed) {
            fetch('${ctx}/productos?accion=eliminar', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded', 'X-Requested-With': 'XMLHttpRequest'},
                body: 'csrfToken=${sessionScope.csrfToken}&id=' + id
            }).then(function(res) { return res.json(); }).then(function(j) {
                if (j.success) location.reload();
                else Swal.fire('Error', j.message, 'error');
            });
        }
    });
}
</script>

<%@ include file="../layout/footer.jsp" %>
