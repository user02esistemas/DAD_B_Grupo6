<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Configuración - Usuarios" scope="request" />
<%@ include file="../layout/header.jsp" %>

<%-- ============================================================
     GESTIÓN DE USUARIOS
     Migrado desde el diseño Laravel blade:
     - Cabecera con título destacado y botón de nuevo empleado
     - Buscador responsivo
     - Tabla con badges de roles coloridos y bordes redondeados
     - Modal de doble columna con inputs modernos y selectores de roles
     ============================================================ --%>

<div class="bg-white p-6 rounded-2xl shadow-md mb-6 border border-gray-100 animate-fade-in">
    <!-- Título y botones -->
    <div class="flex flex-col gap-4 md:flex-row md:items-center md:justify-between mb-6">
        <div>
            <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
                <i class="fas fa-users-cog text-blue-600"></i> Gest&oacute;n de Usuarios
            </h1>
            <p class="text-gray-500 text-sm mt-1">Administra los empleados del sistema y sus roles de acceso</p>
        </div>
        <div class="flex flex-col sm:flex-row gap-3 w-full sm:w-auto">
            <button onclick="abrirModalCrear()"
                class="w-full sm:w-auto flex items-center justify-center px-4 py-2.5 bg-gradient-to-r from-blue-500 to-blue-600 text-white rounded-lg hover:from-blue-600 hover:to-blue-700 transition shadow-sm font-medium">
                <i class="fas fa-user-plus mr-2"></i> Nuevo Empleado
            </button>
        </div>
    </div>

    <!-- Filtros -->
    <div class="bg-gray-50 p-4 rounded-xl mb-6 border border-gray-200">
        <form method="GET" action="${ctx}/configuracion" class="flex flex-col sm:flex-row gap-3">
            <input type="hidden" name="accion" value="listar">
            <div class="relative flex-1">
                <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                    <i class="fas fa-search text-gray-400"></i>
                </div>
                <input type="text" name="texto" value="${fn:escapeXml(param.texto)}" placeholder="Buscar por nombre..."
                    class="pl-10 w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none text-sm bg-white">
            </div>
            <div class="flex gap-2 sm:w-auto w-full">
                <button type="submit"
                    class="flex-1 sm:flex-initial px-6 py-2.5 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition font-medium text-sm shadow-sm flex items-center justify-center gap-1">
                    <i class="fas fa-search"></i> Buscar
                </button>
                <a href="${ctx}/configuracion?accion=listar"
                    class="flex-1 sm:flex-initial px-6 py-2.5 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 transition font-medium text-sm shadow-sm text-center flex items-center justify-center gap-1">
                    <i class="fas fa-sync-alt"></i> Limpiar
                </a>
            </div>
        </form>
    </div>

    <!-- Tabla -->
    <div class="overflow-x-auto rounded-xl border border-gray-200 shadow-sm">
        <table class="min-w-full divide-y divide-gray-200 text-sm">
            <thead class="bg-gray-50 text-xs text-gray-500 uppercase tracking-wider">
                <tr>
                    <th class="px-6 py-3.5 text-left font-semibold">ID</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Nombre</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Email</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Documento</th>
                    <th class="px-6 py-3.5 text-left font-semibold">Roles</th>
                    <th class="px-6 py-3.5 text-right font-semibold">Acciones</th>
                </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
                <c:forEach var="u" items="${usuarios}">
                    <tr class="hover:bg-gray-50/50 transition duration-150">
                        <td class="px-6 py-4 whitespace-nowrap font-medium text-gray-700">#${u.id}</td>
                        <td class="px-6 py-4 whitespace-nowrap font-bold text-gray-900">${u.name}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-600">${u.email}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-600">${u.documento}</td>
                        <td class="px-6 py-4 whitespace-nowrap">
                            <c:forEach var="rol" items="${u.roles}">
                                <span class="px-2.5 py-0.5 inline-flex text-xs font-semibold rounded-full bg-blue-100 text-blue-800 mr-1">
                                    ${rol}
                                </span>
                            </c:forEach>
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-right text-sm">
                            <div class="flex justify-end gap-2">
                                <button onclick='editarUsuario(${u.id})'
                                    class="text-blue-600 hover:text-blue-900 p-1.5 rounded-full hover:bg-blue-50 transition" title="Editar">
                                    <i class="fas fa-edit w-4 h-4"></i>
                                </button>
                                <button onclick="eliminarUsuario(${u.id})"
                                    class="text-red-600 hover:text-red-900 p-1.5 rounded-full hover:bg-red-50 transition" title="Eliminar">
                                    <i class="fas fa-trash w-4 h-4"></i>
                                </button>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty usuarios}">
                    <tr>
                        <td colspan="6" class="px-6 py-12 text-center text-gray-500">
                            <div class="flex flex-col items-center justify-center">
                                <i class="fas fa-users-slash text-4xl text-gray-300 mb-3"></i>
                                <p class="text-sm font-medium">No se encontraron empleados registrados</p>
                            </div>
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<!-- Modal Crear/Editar -->
<div id="modalUsuario" class="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 hidden items-center justify-center p-4">
    <div class="bg-white rounded-2xl shadow-2xl max-w-2xl w-full overflow-hidden border border-gray-100 transform transition-all duration-300 max-h-[90vh] flex flex-col">
        <div class="px-6 py-4 border-b border-gray-200 flex items-center justify-between sticky top-0 bg-white z-10">
            <h3 id="modalTitulo" class="text-lg font-bold text-gray-800">Nuevo empleado</h3>
            <button onclick="cerrarModal()" class="text-gray-400 hover:text-gray-600">
                <i class="fas fa-times text-lg"></i>
            </button>
        </div>
        <form id="formUsuario" method="POST" action="${ctx}/configuracion" class="p-6 space-y-4 overflow-y-auto flex-1">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="accion" id="accionInput" value="guardar">
            <input type="hidden" name="id" id="idInput">
            
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Nombre completo *</label>
                    <input type="text" name="name" id="nameInput" required maxlength="255"
                           class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Email *</label>
                    <input type="email" name="email" id="emailInput" required maxlength="255"
                           class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Documento *</label>
                    <input type="text" name="documento" id="documentoInput" required maxlength="11"
                           class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Tel&eacute;fono *</label>
                    <input type="text" name="telefono" id="telefonoInput" required maxlength="9"
                           class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none">
                </div>
                <div class="col-span-1 sm:col-span-2">
                    <label class="block text-sm font-medium text-gray-700 mb-1">Direcci&oacute;n *</label>
                    <input type="text" name="direccion" id="direccionInput" required maxlength="500"
                           class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none">
                </div>
                <div class="col-span-1 sm:col-span-2">
                    <label class="block text-sm font-medium text-gray-700 mb-1">Contrase&ntilde;a <span class="text-gray-500 text-xs" id="pwdHint">(m&iacute;nimo 8 caracteres)</span></label>
                    <input type="password" name="password" id="passwordInput" maxlength="255"
                           class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none">
                </div>
                <div class="col-span-1 sm:col-span-2">
                    <label class="block text-sm font-medium text-gray-700 mb-2">Roles *</label>
                    <div class="grid grid-cols-1 sm:grid-cols-3 gap-3" id="rolesContainer">
                        <label class="flex items-center gap-2 p-3 border rounded-xl hover:bg-gray-50 cursor-pointer select-none">
                            <input type="checkbox" name="roles" value="1" class="rolChk text-blue-600 border-gray-300 rounded focus:ring-blue-500">
                            <span class="text-sm font-semibold text-gray-700">Administrador</span>
                        </label>
                        <label class="flex items-center gap-2 p-3 border rounded-xl hover:bg-gray-50 cursor-pointer select-none">
                            <input type="checkbox" name="roles" value="2" class="rolChk text-blue-600 border-gray-300 rounded focus:ring-blue-500">
                            <span class="text-sm font-semibold text-gray-700">Manager</span>
                        </label>
                        <label class="flex items-center gap-2 p-3 border rounded-xl hover:bg-gray-50 cursor-pointer select-none">
                            <input type="checkbox" name="roles" value="3" class="rolChk text-blue-600 border-gray-300 rounded focus:ring-blue-500">
                            <span class="text-sm font-semibold text-gray-700">Vendedor</span>
                        </label>
                    </div>
                </div>
            </div>
            
            <div class="flex justify-end gap-3 pt-3 border-t border-gray-100 sticky bottom-0 bg-white">
                <button type="button" onclick="cerrarModal()" class="px-5 py-2 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition font-medium">Cancelar</button>
                <button type="submit" class="px-5 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition font-medium flex items-center gap-1">
                    <i class="fas fa-save"></i> Guardar
                </button>
            </div>
        </form>
    </div>
</div>

<script>
function abrirModalCrear() {
    document.getElementById('modalTitulo').textContent = 'Nuevo empleado';
    document.getElementById('accionInput').value = 'guardar';
    document.getElementById('idInput').value = '';
    var fields = ['name','email','documento','telefono','direccion','password'];
    for(var i=0; i<fields.length; i++) {
        var el = document.getElementById(fields[i]+'Input');
        if (el) el.value = '';
    }
    document.getElementById('passwordInput').required = true;
    document.getElementById('pwdHint').textContent = '(mínimo 8 caracteres)';
    var chks = document.querySelectorAll('.rolChk');
    for(var i=0; i<chks.length; i++) chks[i].checked = false;
    document.getElementById('modalUsuario').classList.remove('hidden');
    document.getElementById('modalUsuario').classList.add('flex');
}
function cerrarModal() {
    document.getElementById('modalUsuario').classList.add('hidden');
    document.getElementById('modalUsuario').classList.remove('flex');
}
function editarUsuario(id) {
    fetch('${ctx}/configuracion?accion=api_editar&id=' + id)
        .then(function(r) { return r.json(); })
        .then(function(j) {
            if (!j.success) return Swal.fire('Error', j.message, 'error');
            var u = j.data;
            document.getElementById('modalTitulo').textContent = 'Editar empleado';
            document.getElementById('accionInput').value = 'actualizar';
            document.getElementById('idInput').value = u.id;
            document.getElementById('nameInput').value = u.name || '';
            document.getElementById('emailInput').value = u.email || '';
            document.getElementById('documentoInput').value = u.documento || '';
            document.getElementById('telefonoInput').value = u.telefono || '';
            document.getElementById('direccionInput').value = u.direccion || '';
            document.getElementById('passwordInput').value = '';
            document.getElementById('passwordInput').required = false;
            document.getElementById('pwdHint').textContent = '(dejar vacío para no cambiar)';
            
            var chks = document.querySelectorAll('.rolChk');
            for(var i=0; i<chks.length; i++) chks[i].checked = false;
            
            var rolesAsignados = u.roles || [];
            var mapeoRoles = { 'Administrador': '1', 'Manager': '2', 'Vendedor': '3' };
            for(var i=0; i<rolesAsignados.length; i++) {
                var rol = rolesAsignados[i];
                var idRol = mapeoRoles[rol];
                if (idRol) {
                    var chk = document.querySelector('.rolChk[value="' + idRol + '"]');
                    if (chk) chk.checked = true;
                }
            }
            document.getElementById('modalUsuario').classList.remove('hidden');
            document.getElementById('modalUsuario').classList.add('flex');
        });
}
function eliminarUsuario(id) {
    Swal.fire({
        title: '¿Eliminar empleado?',
        text: 'Se eliminará el acceso de este usuario al sistema.',
        icon: 'warning', 
        showCancelButton: true,
        confirmButtonColor: '#dc2626', 
        cancelButtonColor: '#6b7280',
        confirmButtonText: 'Sí, eliminar',
        cancelButtonText: 'Cancelar'
    }).then(function(r) {
        if (r.isConfirmed) {
            window.location.href = '${ctx}/configuracion?accion=eliminar&id=' + id;
        }
    });
}
</script>

<%@ include file="../layout/footer.jsp" %>
