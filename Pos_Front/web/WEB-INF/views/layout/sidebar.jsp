<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="uri" value="${pageContext.request.requestURI}" />
<c:set var="queryString" value="${pageContext.request.queryString}" />

<style>
    body {
        font-family: 'Poppins', sans-serif;
        transition: background-color 0.3s;
        overflow-x: hidden;
    }

    #custom-scrollbar {
        scrollbar-width: thin;
        scrollbar-color: #2563eb transparent;
    }

    #custom-scrollbar::-webkit-scrollbar {
        width: 8px;
    }

    #custom-scrollbar::-webkit-scrollbar-track {
        background: transparent;
    }

    #custom-scrollbar::-webkit-scrollbar-thumb {
        background-color: #2563eb;
        border-radius: 8px;
    }

    /* Sidebar responsivo */
    @media (max-width: 1024px) {
        .sidebar-mobile {
            position: fixed;
            top: 0;
            left: 0;
            height: 100vh;
            width: 280px;
            max-width: 85vw;
            z-index: 50;
            overflow-y: auto;
            display: block;
            transform: translateX(-100%);
            transition: transform 0.3s ease-in-out;
        }

        .sidebar-mobile.open {
            transform: translateX(0);
            box-shadow: 0 0 0 9999px rgba(0, 0, 0, 0.5);
        }
    }

    @media (min-width: 1025px) {
        .sidebar-header-mobile {
            display: none;
        }

        .close-sidebar-btn {
            display: none;
        }
    }

    @media (max-width: 640px) {
        .sidebar-mobile {
            width: 100vw;
            max-width: 100vw;
        }

        .user-avatar {
            height: 3rem;
            width: 3rem;
        }

        .user-name {
            font-size: 1rem;
        }

        .menu-item {
            padding: 0.75rem 1rem;
        }

        .menu-icon {
            font-size: 1rem;
            width: 1.5rem;
        }
    }

    /* Overlay para sidebar móvil */
    .sidebar-overlay {
        display: none;
        position: fixed;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background-color: rgba(0, 0, 0, 0.5);
        z-index: 40;
    }

    @media (max-width: 1024px) {
        .sidebar-overlay.active {
            display: block;
        }
    }

    /* Bloque usuario */
    .sidebar-user {
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 1.5rem 1rem 1rem 1rem;
        border-bottom: 1px solid rgba(59, 130, 246, 0.08);
    }

    .sidebar-user-avatar {
        width: 64px;
        height: 64px;
        border-radius: 50%;
        background: #0ea5e9;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-bottom: 0.75rem;
        box-shadow: 0 2px 8px rgba(14, 165, 233, 0.08);
    }

    .sidebar-user-avatar i {
        font-size: 2rem;
        color: #fff;
    }

    .sidebar-user-name {
        font-weight: 700;
        color: #fff;
        font-size: 1.1rem;
        margin-bottom: 0.25rem;
        text-align: center;
    }

    .sidebar-user-role {
        font-size: 0.85rem;
        color: #bae6fd;
        background: #0369a1;
        border-radius: 9999px;
        padding: 0.15rem 0.75rem;
        margin-bottom: 0.25rem;
        font-weight: 500;
    }

    .sidebar-user-last {
        font-size: 0.8rem;
        color: #94a3b8;
        margin-top: 0.25rem;
    }

    /* Menú */
    .sidebar-menu {
        padding: 1.2rem 0.5rem 1.2rem 0.5rem;
    }

    .sidebar-menu ul {
        display: flex;
        flex-direction: column;
        gap: 0.25rem;
    }

    .sidebar-menu a {
        display: flex;
        align-items: center;
        gap: 0.9rem;
        padding: 0.7rem 1.2rem;
        border-radius: 0.75rem;
        font-size: 1rem;
        font-weight: 500;
        color: #e0e7ef;
        transition: background 0.18s, color 0.18s, box-shadow 0.18s;
        position: relative;
    }

    .sidebar-menu a:hover {
        color: #fff;
    }

    .sidebar-menu .active {
        background: #1e40af;
        color: #fff;
        border-left: 4px solid #38bdf8;
        box-shadow: 0 2px 8px rgba(59, 130, 246, 0.08);
    }

    .sidebar-menu i.menu-icon {
        font-size: 1.25rem;
        min-width: 1.5rem;
        text-align: center;
    }

    .sidebar-logout {
        padding: 1.2rem 1rem 1.2rem 1rem;
        border-top: 1px solid rgba(59, 130, 246, 0.08);
    }

    .sidebar-logout a {
        display: flex;
        align-items: center;
        gap: 0.7rem;
        color: #f87171;
        font-weight: 600;
        font-size: 1rem;
        border-radius: 0.75rem;
        padding: 0.7rem 1.2rem;
        transition: background 0.18s, color 0.18s;
    }

    .sidebar-logout a:hover {
        background: rgba(239, 68, 68, 0.08);
        color: #dc2626;
    }
</style>

<!-- Inicializar booleanos de roles según el usuario logueado en la sesión Java -->
<c:set var="esAdmin" value="false" />
<c:set var="esManager" value="false" />
<c:set var="esVendedor" value="false" />
<c:forEach var="r" items="${sessionScope.usuario.roles}">
    <c:if test="${r == 'Administrador'}"><c:set var="esAdmin" value="true" /></c:if>
    <c:if test="${r == 'Manager'}"><c:set var="esManager" value="true" /></c:if>
    <c:if test="${r == 'Vendedor'}"><c:set var="esVendedor" value="true" /></c:if>
</c:forEach>

<!-- Sidebar Navigation -->
<aside class="w-full lg:w-72 bg-gradient-to-b from-sky-900 to-blue-900 shadow-2xl lg:h-screen lg:sticky lg:top-0 transition-all duration-300 transform hover:shadow-xl lg:flex lg:flex-col">

    <!-- Botón cerrar solo en móvil -->
    <div class="sidebar-header-mobile lg:hidden" id="sidebar-header-mobile">
        <button class="close-sidebar-btn" id="closeSidebarBtn">
            <i class="fas fa-times"></i>
        </button>
    </div>

    <!-- Desktop Header -->
    <div class="p-6 border-b border-blue-700 lg:block hidden">
        <h1 class="text-2xl font-bold text-white flex items-center">
            <i class="fas fa-store mr-3 text-blue-300"></i>
            <a href="${ctx}/dashboard" class="hover:text-blue-200 transition-colors">Sistema POS</a>
        </h1>
    </div>

    <!-- User Info -->
    <div class="sidebar-user">
        <div class="sidebar-user-avatar">
            <i class="fas fa-user-circle"></i>
        </div>
        <div class="sidebar-user-name">Hola, ${sessionScope.usuario.name}</div>
        <div class="sidebar-user-role">
            <i class="fas fa-user-shield mr-1"></i>
            <c:forEach var="rol" items="${sessionScope.usuario.roles}" varStatus="status">
                ${rol}<c:if test="${not status.last}">, </c:if>
            </c:forEach>
        </div>
        <div class="sidebar-user-last">
            <i class="far fa-clock mr-1"></i>
            &Uacute;ltimo acceso: <%= java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd MMM YYYY")) %>
        </div>
    </div>

    <!-- Menu Links (Mismo orden y diseño exacto de la Sidebar de Laravel) -->
    <nav class="sidebar-menu flex-1 overflow-y-auto min-h-0" id="custom-scrollbar">
        <ul>
            <!-- 1. Dashboard (roles: Administrador, Manager, Vendedor) -->
            <c:if var="permDashboard" test="${esAdmin || esManager || esVendedor}">
                <c:set var="actDashboard" value="${fn:contains(uri, '/dashboard')}" />
                <li>
                    <a href="${ctx}/dashboard" class="menu-item ${actDashboard ? 'active' : ''} hover:bg-blue-800/50">
                        <i class="fas fa-tachometer-alt menu-icon text-blue-300"></i>
                        <span>Dashboard</span>
                        <c:if test="${actDashboard}">
                            <span class="ml-auto h-2 w-2 rounded-full bg-blue-400 animate-pulse"></span>
                        </c:if>
                    </a>
                </li>
            </c:if>

            <!-- 2. Ventas (roles: Administrador, Manager, Vendedor) -->
            <c:if var="permVentas" test="${esAdmin || esManager || esVendedor}">
                <c:set var="actVentas" value="${fn:contains(uri, '/ventas') || fn:contains(uri, '/devoluciones')}" />
                <li>
                    <a href="${ctx}/ventas?accion=listar" class="menu-item ${actVentas ? 'active' : ''} hover:bg-emerald-800/30">
                        <i class="fas fa-cash-register menu-icon text-emerald-300"></i>
                        <span>Ventas</span>
                        <c:if test="${actVentas}">
                            <span class="ml-auto h-2 w-2 rounded-full bg-blue-400 animate-pulse"></span>
                        </c:if>
                    </a>
                </li>
            </c:if>

            <!-- 3. Compras (roles: Administrador, Manager) -->
            <c:if var="permCompras" test="${esAdmin || esManager}">
                <c:set var="actCompras" value="${fn:contains(uri, '/compras')}" />
                <li>
                    <a href="${ctx}/compras?accion=listar" class="menu-item ${actCompras ? 'active' : ''} hover:bg-purple-800/30">
                        <i class="fas fa-shopping-cart menu-icon text-purple-300"></i>
                        <span>Compras</span>
                        <c:if test="${actCompras}">
                            <span class="ml-auto h-2 w-2 rounded-full bg-blue-400 animate-pulse"></span>
                        </c:if>
                    </a>
                </li>
            </c:if>

            <!-- 4. Inventario (roles: Administrador, Manager) -->
            <c:if var="permInventario" test="${esAdmin || esManager}">
                <c:set var="actInventario" value="${fn:contains(uri, '/productos') || fn:contains(queryString, 'tipo=categoria') || fn:contains(queryString, 'tipo=unidad')}" />
                <li>
                    <a href="${ctx}/productos?accion=listar" class="menu-item ${actInventario ? 'active' : ''} hover:bg-cyan-800/30">
                        <i class="fas fa-boxes menu-icon text-cyan-300"></i>
                        <span>Inventario</span>
                        <c:if test="${actInventario}">
                            <span class="ml-auto h-2 w-2 rounded-full bg-blue-400 animate-pulse"></span>
                        </c:if>
                    </a>
                </li>
            </c:if>

            <!-- 5. Clientes (roles: Administrador, Manager, Vendedor) -->
            <c:if var="permClientes" test="${esAdmin || esManager || esVendedor}">
                <c:set var="actClientes" value="${fn:contains(queryString, 'tipo=cliente')}" />
                <li>
                    <a href="${ctx}/crud?tipo=cliente&accion=listar" class="menu-item ${actClientes ? 'active' : ''} hover:bg-indigo-800/30">
                        <i class="fas fa-users menu-icon text-indigo-300"></i>
                        <span>Clientes</span>
                        <c:if test="${actClientes}">
                            <span class="ml-auto h-2 w-2 rounded-full bg-blue-400 animate-pulse"></span>
                        </c:if>
                    </a>
                </li>
            </c:if>

            <!-- 6. Proveedores (roles: Administrador, Manager) -->
            <c:if var="permProveedores" test="${esAdmin || esManager}">
                <c:set var="actProveedores" value="${fn:contains(queryString, 'tipo=proveedor')}" />
                <li>
                    <a href="${ctx}/crud?tipo=proveedor&accion=listar" class="menu-item ${actProveedores ? 'active' : ''} hover:bg-amber-800/30">
                        <i class="fas fa-truck menu-icon text-amber-300"></i>
                        <span>Proveedores</span>
                        <c:if test="${actProveedores}">
                            <span class="ml-auto h-2 w-2 rounded-full bg-blue-400 animate-pulse"></span>
                        </c:if>
                    </a>
                </li>
            </c:if>

            <!-- 7. Reportes (roles: Administrador, Manager) -->
            <c:if var="permReportes" test="${esAdmin || esManager}">
                <c:set var="actReportes" value="${fn:contains(uri, '/reportes')}" />
                <li>
                    <a href="${ctx}/reportes" class="menu-item ${actReportes ? 'active' : ''} hover:bg-blue-800/40">
                        <i class="fas fa-chart-line menu-icon text-blue-200"></i>
                        <span>Reportes</span>
                        <c:if test="${actReportes}">
                            <span class="ml-auto h-2 w-2 rounded-full bg-blue-400 animate-pulse"></span>
                        </c:if>
                    </a>
                </li>
            </c:if>


            <!-- 8. Configuración (roles: Administrador) -->
            <c:if var="permConfig" test="${esAdmin}">
                <c:set var="actConfig" value="${fn:contains(uri, '/configuracion')}" />
                <li>
                    <a href="${ctx}/configuracion?accion=listar" class="menu-item ${actConfig ? 'active' : ''} hover:bg-gray-800/30">
                        <i class="fas fa-cog menu-icon text-gray-300"></i>
                        <span>Configuraci&oacute;n</span>
                        <c:if test="${actConfig}">
                            <span class="ml-auto h-2 w-2 rounded-full bg-blue-400 animate-pulse"></span>
                        </c:if>
                    </a>
                </li>
            </c:if>
        </ul>
    </nav>

    <!-- Logout Button -->
    <div class="sidebar-logout">
        <a href="#" id="logoutBtn">
            <i class="fas fa-sign-out-alt"></i>
            Cerrar sesi&oacute;n
        </a>
    </div>
</aside>

<!-- Logout Modal -->
<div id="logoutModal" class="fixed inset-0 bg-black/70 backdrop-blur-sm flex items-center justify-center z-50 hidden transition-opacity duration-300">
    <div class="bg-gradient-to-br from-slate-800 to-slate-900 rounded-xl p-6 max-w-sm w-full border-t-4 border-red-500 shadow-2xl transform transition-all duration-300 scale-95 opacity-0" id="modalContent">
        <div class="flex justify-between items-center mb-4">
            <div class="flex items-center">
                <i class="fas fa-exclamation-circle text-red-400 mr-2 text-xl"></i>
                <h3 class="text-xl font-semibold text-white">Cerrar sesi&oacute;n</h3>
            </div>
            <button id="closeModal" class="cursor-pointer text-slate-400 hover:text-white transition-colors">
                <i class="fas fa-times"></i>
            </button>
        </div>
        <p class="mb-6 text-slate-300">&iquest;Est&aacute;s seguro que deseas salir del sistema?</p>
        <div class="flex justify-end space-x-3">
            <button id="cancelLogout" class="cursor-pointer px-4 py-2 rounded-lg border border-slate-600 text-slate-300 hover:bg-slate-700/50 hover:text-white transition-colors">
                Cancelar
            </button>
            <a href="${ctx}/auth?accion=logout" class="cursor-pointer px-4 py-2 rounded-lg bg-gradient-to-r from-red-500 to-red-600 text-white hover:from-red-600 hover:to-red-700 shadow-md transition-all flex items-center">
                <i class="fas fa-sign-out-alt mr-2"></i> Salir
            </a>
        </div>
    </div>
</div>