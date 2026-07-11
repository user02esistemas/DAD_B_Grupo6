<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>500 - Error del Servidor</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        @import url('https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap');
        body { font-family: 'Poppins', sans-serif; }
    </style>
</head>
<body class="min-h-screen bg-gradient-to-br from-slate-50 to-gray-200 flex items-center justify-center p-4">
    <div class="text-center max-w-lg bg-white rounded-3xl p-8 shadow-2xl border border-gray-200/50 animate-fade-in">
        <div class="inline-flex items-center justify-center w-24 h-24 bg-slate-50 rounded-full mb-6">
            <i class="fas fa-bug text-slate-500 text-5xl"></i>
        </div>
        <h1 class="text-6xl font-extrabold text-gray-900 mb-2">500</h1>
        <p class="text-2xl font-bold text-gray-800 mb-3">Error Interno del Servidor</p>
        <p class="text-gray-500 mb-8 leading-relaxed">Ha ocurrido un problema inesperado en el servidor. Por favor, intenta recargar la p&aacute;gina o ponte en contacto con soporte t&eacute;cnico si el problema persiste.</p>
        <a href="${ctx}/dashboard" class="inline-flex items-center gap-2 px-6 py-3.5 bg-gradient-to-r from-slate-700 to-slate-900 text-white rounded-xl shadow-lg hover:shadow-xl hover:from-slate-800 hover:to-black transition duration-300 font-semibold text-sm">
            <i class="fas fa-home"></i> Volver al Dashboard
        </a>
    </div>
</body>
</html>