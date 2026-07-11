<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="uri" value="${pageContext.request.requestURI}" />
<aside id="sidebar" class="fixed inset-y-0 left-0 z-40 w-64 bg-gradient-to-b from-slate-900 to-slate-800 text-white shadow-xl -translate-x-full lg:translate-x-0 transition-transform duration-300">
    <!-- Header del sidebar -->
    <div class="flex items-center gap-3 px-6 py-5 border-b border-slate-700">
        <div class="w-10 h-10 bg-gradient-to-br from-blue-500 to-cyan-500 rounded-xl flex items-center justify-center">
            <i class="fas fa-store text-white"></i>
        </div>
        <div>
            <h2 class="font-bold text-lg">Sistema POS</h2>
            <p class="text-xs text-slate-400">v1.0.0</p>
        </div>
    </div>

    <!-- Menu -->
    <nav class="px-3 py-4 space-y-1 overflow-y-auto h-[calc(100vh-180px)]" id="custom-scrollbar">
        <!-- Dashboard -->
        <c:if test="${sessionScope.usuario.tienePermiso('reporte-ver')}">
            <a href="${ctx}/dashboard" class="flex items-center gap-3 px-4 py-2.5 rounded-lg ${fn:contains(uri, '/dashboard') ? 'bg-blue-600 text-white shadow-lg' : 'text-slate-300 hover:bg-slate-700'}">
                <i class="fas fa-chart-line w-5"></i><span>Dashboard</span>
            </a>
        </c:if>

        <!-- Inventario -->
        <c:if test="${sessionScope.usuario.tienePermiso('categoria-listar') or sessionScope.usuario.tienePermiso('producto-listar')}">
            <p class="px-4 pt-4 pb-1 text-xs font-semibold text-slate-500 uppercase tracking-wider">Inventario</p>
            <c:if test="${sessionScope.usuario.tienePermiso('categoria-listar')}">
                <a href="${ctx}/crud?tipo=categoria&accion=listar" class="flex items-center gap-3 px-4 py-2.5 rounded-lg ${fn:contains(uri, 'categoria') ? 'bg-blue-600 text-white' : 'text-slate-300 hover:bg-slate-700'}">
                    <i class="fas fa-tags w-5"></i><span>Categorías</span>
                </a>
            </c:if>
            <c:if test="${sessionScope.usuario.tienePermiso('producto-listar')}">
                <a href="${ctx}/productos?accion=listar" class="flex items-center gap-3 px-4 py-2.5 rounded-lg ${fn:contains(uri, 'producto') ? 'bg-blue-600 text-white' : 'text-slate-300 hover:bg-slate-700'}">
                    <i class="fas fa-box w-5"></i><span>Productos</span>
                </a>
            </c:if>
            <c:if test="${sessionScope.usuario.tienePermiso('producto-listar')}">
                <a href="${ctx}/crud?tipo=unidad&accion=listar" class="flex items-center gap-3 px-4 py-2.5 rounded-lg ${fn:contains(uri, 'unidad') ? 'bg-blue-600 text-white' : 'text-slate-300 hover:bg-slate-700'}">
                    <i class="fas fa-ruler w-5"></i><span>Unidades de Medida</span>
                </a>
            </c:if>
        </c:if>

        <!-- Ventas -->
        <c:if test="${sessionScope.usuario.tienePermiso('venta-listar') or sessionScope.usuario.tienePermiso('devolucion-listar')}">
            <p class="px-4 pt-4 pb-1 text-xs font-semibold text-slate-500 uppercase tracking-wider">Ventas</p>
            <c:if test="${sessionScope.usuario.tienePermiso('venta-listar')}">
                <a href="${ctx}/ventas?accion=listar" class="flex items-center gap-3 px-4 py-2.5 rounded-lg ${fn:contains(uri, '/ventas') ? 'bg-blue-600 text-white' : 'text-slate-300 hover:bg-slate-700'}">
                    <i class="fas fa-cash-register w-5"></i><span>Ventas</span>
                </a>
            </c:if>
            <c:if test="${sessionScope.usuario.tienePermiso('devolucion-listar')}">
                <a href="${ctx}/devoluciones?accion=listar" class="flex items-center gap-3 px-4 py-2.5 rounded-lg ${fn:contains(uri, 'devolucion') ? 'bg-blue-600 text-white' : 'text-slate-300 hover:bg-slate-700'}">
                    <i class="fas fa-undo w-5"></i><span>Devoluciones</span>
                </a>
            </c:if>
        </c:if>

        <!-- Compras -->
        <c:if test="${sessionScope.usuario.tienePermiso('compra-listar') or sessionScope.usuario.tienePermiso('proveedor-listar') or sessionScope.usuario.tienePermiso('cliente-listar')}">
            <p class="px-4 pt-4 pb-1 text-xs font-semibold text-slate-500 uppercase tracking-wider">Compras & Contactos</p>
            <c:if test="${sessionScope.usuario.tienePermiso('compra-listar')}">
                <a href="${ctx}/compras?accion=listar" class="flex items-center gap-3 px-4 py-2.5 rounded-lg ${fn:contains(uri, '/compras') ? 'bg-blue-600 text-white' : 'text-slate-300 hover:bg-slate-700'}">
                    <i class="fas fa-truck w-5"></i><span>Compras</span>
                </a>
            </c:if>
            <c:if test="${sessionScope.usuario.tienePermiso('proveedor-listar')}">
                <a href="${ctx}/crud?tipo=proveedor&accion=listar" class="flex items-center gap-3 px-4 py-2.5 rounded-lg ${fn:contains(uri, 'proveedor') ? 'bg-blue-600 text-white' : 'text-slate-300 hover:bg-slate-700'}">
                    <i class="fas fa-handshake w-5"></i><span>Proveedores</span>
                </a>
            </c:if>
            <c:if test="${sessionScope.usuario.tienePermiso('cliente-listar')}">
                <a href="${ctx}/crud?tipo=cliente&accion=listar" class="flex items-center gap-3 px-4 py-2.5 rounded-lg ${fn:contains(uri, 'cliente') ? 'bg-blue-600 text-white' : 'text-slate-300 hover:bg-slate-700'}">
                    <i class="fas fa-users w-5"></i><span>Clientes</span>
                </a>
            </c:if>
        </c:if>

        <!-- Reportes -->
        <c:if test="${sessionScope.usuario.tienePermiso('reporte-ver')}">
            <p class="px-4 pt-4 pb-1 text-xs font-semibold text-slate-500 uppercase tracking-wider">Reportes</p>
            <a href="${ctx}/reportes?tipo=ventas" class="flex items-center gap-3 px-4 py-2.5 rounded-lg text-slate-300 hover:bg-slate-700">
                <i class="fas fa-chart-bar w-5"></i><span>Reporte de Ventas</span>
            </a>
            <a href="${ctx}/reportes?tipo=compras" class="flex items-center gap-3 px-4 py-2.5 rounded-lg text-slate-300 hover:bg-slate-700">
                <i class="fas fa-chart-area w-5"></i><span>Reporte de Compras</span>
            </a>
            <a href="${ctx}/reportes?tipo=ganancias" class="flex items-center gap-3 px-4 py-2.5 rounded-lg text-slate-300 hover:bg-slate-700">
                <i class="fas fa-dollar-sign w-5"></i><span>Ganancias</span>
            </a>
            <a href="${ctx}/reportes?tipo=inventario" class="flex items-center gap-3 px-4 py-2.5 rounded-lg text-slate-300 hover:bg-slate-700">
                <i class="fas fa-warehouse w-5"></i><span>Inventario</span>
            </a>
        </c:if>

        <!-- Configuracion -->
        <c:if test="${sessionScope.usuario.tienePermiso('usuario-listar')}">
            <p class="px-4 pt-4 pb-1 text-xs font-semibold text-slate-500 uppercase tracking-wider">Sistema</p>
            <a href="${ctx}/configuracion?accion=listar" class="flex items-center gap-3 px-4 py-2.5 rounded-lg ${fn:contains(uri, '/configuracion') ? 'bg-blue-600 text-white' : 'text-slate-300 hover:bg-slate-700'}">
                <i class="fas fa-cog w-5"></i><span>Usuarios / Roles</span>
            </a>
        </c:if>
    </nav>

    <!-- User info al pie -->
    <div class="absolute bottom-0 left-0 right-0 p-4 border-t border-slate-700 bg-slate-900">
        <div class="flex items-center gap-3">
            <div class="w-10 h-10 bg-gradient-to-br from-emerald-500 to-teal-600 rounded-full flex items-center justify-center text-white font-bold">
                ${fn:substring(sessionScope.usuario.name, 0, 1)}
            </div>
            <div class="flex-1 min-w-0">
                <p class="text-sm font-medium truncate">${sessionScope.usuario.name}</p>
                <p class="text-xs text-slate-400 truncate">
                    <c:forEach var="rol" items="${sessionScope.usuario.roles}" varStatus="status">
                        ${rol}<c:if test="${not status.last}">, </c:if>
                    </c:forEach>
                </p>
            </div>
        </div>
    </div>
</aside>

<!-- Sidebar overlay para movil -->
<div id="sidebarOverlay" class="fixed inset-0 bg-black/50 z-30 hidden lg:hidden"></div>