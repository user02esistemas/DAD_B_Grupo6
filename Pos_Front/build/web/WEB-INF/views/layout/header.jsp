<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="${empty pageTitle ? 'Panel' : pageTitle}" scope="request" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="csrf-token" content="${sessionScope.csrfToken}">
    <title>${pageTitle} | Sistema POS</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
    <style>
        @import url('https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap');
        body { font-family: 'Poppins', sans-serif; }
    </style>
    <c:if test="${not empty extraCss}"><style>${extraCss}</style></c:if>
</head>
<body class="bg-gray-100 min-h-screen">
    <!-- Header móvil solo en móvil -->
    <header class="lg:hidden bg-gradient-to-r from-sky-900 to-blue-900 text-white shadow-xl sticky top-0 z-50 backdrop-blur-md">
        <div class="flex items-center justify-between px-4 py-3 relative">
            <!-- Botón ☰ a la izquierda -->
            <div class="absolute left-4 top-1/2 -translate-y-1/2">
                <button id="mobileMenuBtn" class="p-2 rounded-lg hover:bg-blue-800/50 transition-colors focus:outline-none focus:ring-2 focus:ring-blue-400">
                    <i id="mobileMenuIcon" class="fas fa-bars text-2xl"></i>
                </button>
            </div>
            <!-- Título perfectamente centrado -->
            <div class="mx-auto">
                <h1 class="flex items-center gap-2 text-base font-bold tracking-wide leading-none">
                    <i class="fas fa-store text-blue-200 text-base align-middle"></i>
                    <span class="align-middle">Sistema POS</span>
                </h1>
            </div>
            <!-- Espaciador simétrico derecho -->
            <div class="invisible w-10"></div>
        </div>
    </header>

    <!-- Sidebar Overlay solo en móvil, z-40 -->
    <div id="sidebarOverlay" class="sidebar-overlay lg:hidden z-40"></div>

    <div class="min-h-screen flex">
        <c:if test="${empty hideSidebar}">
            <div id="sidebarContainer" class="sidebar-mobile">
                <%@ include file="sidebar.jsp" %>
            </div>
        </c:if>
        <main class="main-content flex-1 w-full transition-all duration-300">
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