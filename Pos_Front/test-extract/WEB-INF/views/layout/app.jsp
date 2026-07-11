<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="csrf-token" content="${sessionScope.csrfToken}">
    <title>${empty pageTitle ? 'Panel de Control' : pageTitle} | Sistema POS</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
    <style>
        body { font-family: 'Poppins', sans-serif; }
    </style>
    <c:if test="${not empty extraCss}">
        <style>${extraCss}</style>
    </c:if>
</head>
<body class="bg-gray-100 min-h-screen">
    <!-- Sidebar -->
    <c:if test="${empty hideSidebar}">
        <%@ include file="sidebar.jsp" %>
    </c:if>

    <!-- Main Content -->
    <main class="${empty hideSidebar ? 'lg:ml-64' : ''} min-h-screen transition-all duration-300">
        <!-- Top bar -->
        <c:if test="${empty hideTopbar}">
        <header class="bg-white shadow-sm border-b border-gray-200 sticky top-0 z-30">
            <div class="px-4 sm:px-6 py-3 flex items-center justify-between">
                <div class="flex items-center gap-3">
                    <button id="toggleSidebar" class="lg:hidden p-2 rounded-lg hover:bg-gray-100">
                        <i class="fas fa-bars text-gray-600"></i>
                    </button>
                    <h1 class="text-xl font-semibold text-gray-800">${empty pageTitle ? 'Panel de Control' : pageTitle}</h1>
                </div>
                <div class="flex items-center gap-3">
                    <span class="hidden sm:inline text-sm text-gray-600">Hola, <strong>${sessionScope.usuario.name}</strong></span>
                    <a href="${pageContext.request.contextPath}/auth?accion=logout"
                       class="text-sm bg-red-50 text-red-600 hover:bg-red-100 px-3 py-1.5 rounded-lg transition flex items-center gap-1">
                        <i class="fas fa-sign-out-alt"></i>
                        <span class="hidden sm:inline">Salir</span>
                    </a>
                </div>
            </div>
        </header>
        </c:if>

        <!-- Content section -->
        <div class="p-4 sm:p-6">
            <!-- Mensajes flash -->
            <c:if test="${not empty requestScope.ok}">
                <div class="mb-4 p-4 rounded-lg bg-green-50 border border-green-200 flex items-center gap-2">
                    <i class="fas fa-check-circle text-green-500"></i>
                    <span class="text-green-700 text-sm">${requestScope.ok}</span>
                </div>
            </c:if>
            <c:if test="${not empty param.ok}">
                <div class="mb-4 p-4 rounded-lg bg-green-50 border border-green-200 flex items-center gap-2">
                    <i class="fas fa-check-circle text-green-500"></i>
                    <span class="text-green-700 text-sm">${param.ok}</span>
                </div>
            </c:if>
            <c:if test="${not empty requestScope.error}">
                <div class="mb-4 p-4 rounded-lg bg-red-50 border border-red-200 flex items-center gap-2">
                    <i class="fas fa-exclamation-circle text-red-500"></i>
                    <span class="text-red-700 text-sm">${requestScope.error}</span>
                </div>
            </c:if>
            <c:if test="${not empty param.error}">
                <div class="mb-4 p-4 rounded-lg bg-red-50 border border-red-200 flex items-center gap-2">
                    <i class="fas fa-exclamation-circle text-red-500"></i>
                    <span class="text-red-700 text-sm">${param.error}</span>
                </div>
            </c:if>

            <jsp:include page="${contentInclude}" />
        </div>
    </main>

    <script>
        const toggleBtn = document.getElementById('toggleSidebar');
        const sidebar = document.getElementById('sidebar');
        if (toggleBtn && sidebar) {
            toggleBtn.addEventListener('click', () => {
                sidebar.classList.toggle('open');
            });
        }
    </script>
    <c:if test="${not empty extraJs}">
        <script>${extraJs}</script>
    </c:if>
</body>
</html>