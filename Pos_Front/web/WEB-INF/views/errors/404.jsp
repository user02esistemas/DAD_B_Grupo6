<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>404 - No Encontrado</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        @import url('https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap');
        body { font-family: 'Poppins', sans-serif; }
    </style>
</head>
<body class="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 flex items-center justify-center p-4">
    <div class="text-center max-w-lg bg-white rounded-3xl p-8 shadow-2xl border border-indigo-100/50 animate-fade-in">
        <div class="inline-flex items-center justify-center w-24 h-24 bg-blue-50 rounded-full mb-6">
            <i class="fas fa-compass text-blue-500 text-5xl"></i>
        </div>
        <h1 class="text-6xl font-extrabold text-gray-900 mb-2">404</h1>
        <p class="text-2xl font-bold text-gray-800 mb-3">P&aacute;gina No Encontrada</p>
        <p class="text-gray-500 mb-8 leading-relaxed">Lo sentimos, la ruta o p&aacute;gina que buscas no existe o ha sido movida temporalmente. Aseg&uacute;rate de haber escrito bien la direcci&oacute;n URL.</p>
        <a href="${ctx}/dashboard" class="inline-flex items-center gap-2 px-6 py-3.5 bg-gradient-to-r from-blue-500 to-indigo-600 text-white rounded-xl shadow-lg hover:shadow-xl hover:from-blue-600 hover:to-indigo-700 transition duration-300 font-semibold text-sm">
            <i class="fas fa-home"></i> Volver al Dashboard
        </a>
    </div>
</body>
</html>