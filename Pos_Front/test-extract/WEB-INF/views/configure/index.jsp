<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="Configuración - Usuarios" scope="request" />
<%@ include file="../layout/header.jsp" %>

<div class="flex flex-col sm:flex-row sm:items-center sm:justify-between mb-6 gap-3">
    <div>
        <h2 class="text-2xl font-bold text-gray-800">Gestión de Usuarios</h2>
        <p class="text-sm text-gray-500">Empleados y roles del sistema</p>
    </div>
    <button onclick="abrirModalCrear()" class="inline-flex items-center gap-2 px-4 py-2.5 bg-gradient-to-r from-blue-500 to-blue-600 text-white rounded-lg shadow">
        <i class="fas fa-user-plus"></i> Nuevo empleado
    </button>
</div>

<div class="bg-white rounded-xl shadow p-4 mb-6">
    <form method="GET" action="${ctx}/configuracion" class="flex gap-3">
        <input type="hidden" name="accion" value="listar">
        <input type="text" name="texto" value="${param.texto}" placeholder="Buscar por nombre..."
               class="flex-1 px-3 py-2 border border-gray-300 rounded-lg">
        <button type="submit" class="px-4 py-2 bg-gray-700 text-white rounded-lg"><i class="fas fa-search"></i></button>
    </form>
</div>

<div class="bg-white rounded-xl shadow overflow-hidden">
    <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
                <tr>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">ID</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Nombre</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Email</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Documento</th>
                    <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase">Roles</th>
                    <th class="px-4 py-3 text-right text-xs font-semibold text-gray-500 uppercase">Acciones</th>
                </tr>
            </thead>
            <tbody class="divide-y divide-gray-200">
                <c:forEach var="u" items="${usuarios}">
                    <tr class="hover:bg-gray-50">
                        <td class="px-4 py-3 text-sm">${u.id}</td>
                        <td class="px-4 py-3 text-sm font-medium text-gray-900">${u.name}</td>
                        <td class="px-4 py-3 text-sm text-gray-600">${u.email}</td>
                        <td class="px-4 py-3 text-sm text-gray-600">${u.documento}</td>
                        <td class="px-4 py-3 text-sm">
                            <c:forEach var="rol" items="${u.roles}">
                                <span class="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800 mr-1">${rol}</span>
                            </c:forEach>
                        </td>
                        <td class="px-4 py-3 text-right">
                            <button onclick='editarUsuario(${u.id})' class="text-blue-600 hover:text-blue-800 mr-3"><i class="fas fa-edit"></i></button>
                            <button onclick="eliminarUsuario(${u.id})" class="text-red-600 hover:text-red-800"><i class="fas fa-trash"></i></button>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<div id="modalUsuario" class="fixed inset-0 bg-black/50 z-50 hidden items-center justify-center p-4">
    <div class="bg-white rounded-2xl shadow-2xl max-w-2xl w-full max-h-[90vh] overflow-y-auto">
        <div class="px-6 py-4 border-b border-gray-200 flex items-center justify-between sticky top-0 bg-white">
            <h3 id="modalTitulo" class="text-lg font-bold text-gray-800">Nuevo empleado</h3>
            <button onclick="cerrarModal()" class="text-gray-400 hover:text-gray-600"><i class="fas fa-times"></i></button>
        </div>
        <form id="formUsuario" method="POST" action="${ctx}/configuracion" class="p-6 space-y-4">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="accion" id="accionInput" value="guardar">
            <input type="hidden" name="id" id="idInput">
            <div class="grid grid-cols-2 gap-4">
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Nombre completo *</label>
                    <input type="text" name="name" id="nameInput" required class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Email *</label>
                    <input type="email" name="email" id="emailInput" required class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Documento *</label>
                    <input type="text" name="documento" id="documentoInput" required maxlength="11" class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Teléfono *</label>
                    <input type="text" name="telefono" id="telefonoInput" required maxlength="9" class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                </div>
                <div class="col-span-2">
                    <label class="block text-sm font-medium text-gray-700 mb-1">Dirección *</label>
                    <input type="text" name="direccion" id="direccionInput" required class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                </div>
                <div class="col-span-2">
                    <label class="block text-sm font-medium text-gray-700 mb-1">Contraseña <span class="text-gray-500 text-xs" id="pwdHint">(mínimo 8 caracteres)</span></label>
                    <input type="password" name="password" id="passwordInput" class="w-full px-3 py-2 border border-gray-300 rounded-lg">
                </div>
                <div class="col-span-2">
                    <label class="block text-sm font-medium text-gray-700 mb-2">Roles *</label>
                    <div class="grid grid-cols-3 gap-2" id="rolesContainer">
                        <label class="flex items-center gap-2 p-2 border rounded-lg hover:bg-gray-50">
                            <input type="checkbox" name="roles" value="1" class="rolChk"> <span>Administrador</span>
                        </label>
                        <label class="flex items-center gap-2 p-2 border rounded-lg hover:bg-gray-50">
                            <input type="checkbox" name="roles" value="2" class="rolChk"> <span>Manager</span>
                        </label>
                        <label class="flex items-center gap-2 p-2 border rounded-lg hover:bg-gray-50">
                            <input type="checkbox" name="roles" value="3" class="rolChk"> <span>Vendedor</span>
                        </label>
                    </div>
                </div>
            </div>
            <div class="flex justify-end gap-2 pt-2">
                <button type="button" onclick="cerrarModal()" class="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg">Cancelar</button>
                <button type="submit" class="px-4 py-2 bg-blue-600 text-white rounded-lg">Guardar</button>
            </div>
        </form>
    </div>
</div>

<script>
function abrirModalCrear() {
    document.getElementById('modalTitulo').textContent = 'Nuevo empleado';
    document.getElementById('accionInput').value = 'guardar';
    document.getElementById('idInput').value = '';
    ['name','email','documento','telefono','direccion','password'].forEach(f => document.getElementById(f+'Input').value = '');
    document.getElementById('passwordInput').required = true;
    document.getElementById('pwdHint').textContent = '(mínimo 8 caracteres)';
    document.querySelectorAll('.rolChk').forEach(c => c.checked = false);
    document.getElementById('modalUsuario').classList.remove('hidden');
    document.getElementById('modalUsuario').classList.add('flex');
}
function cerrarModal() {
    document.getElementById('modalUsuario').classList.add('hidden');
    document.getElementById('modalUsuario').classList.remove('flex');
}
function editarUsuario(id) {
    fetch('${ctx}/configuracion?accion=api_editar&id=' + id).then(r => r.json()).then(j => {
        if (!j.success) return Swal.fire('Error', j.message, 'error');
        const u = j.data;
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
        document.querySelectorAll('.rolChk').forEach(c => c.checked = false);
        // Marcar roles
        const rolesAsignados = u.roles || [];
        const mapeoRoles = { 'Administrador': '1', 'Manager': '2', 'Vendedor': '3' };
        rolesAsignados.forEach(rol => {
            const id = mapeoRoles[rol];
            if (id) document.querySelector('.rolChk[value="' + id + '"]').checked = true;
        });
        document.getElementById('modalUsuario').classList.remove('hidden');
        document.getElementById('modalUsuario').classList.add('flex');
    });
}
function eliminarUsuario(id) {
    Swal.fire({title: '¿Eliminar empleado?', icon: 'warning', showCancelButton: true,
        confirmButtonColor: '#dc2626', cancelButtonColor: '#6b7280',
        confirmButtonText: 'Sí, eliminar'}).then(r => {
        if (r.isConfirmed) {
            window.location.href = '${ctx}/configuracion?accion=eliminar&id=' + id;
        }
    });
}
</script>

<%@ include file="../layout/footer.jsp" %>
