<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>404 - No Encontrado</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>body { font-family: 'Poppins', sans-serif; }</style>
</head>
<body class="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-50 flex items-center justify-center p-4">
    <div class="text-center max-w-md">
        <div class="inline-block mb-4">
            <i class="fas fa-map-signs text-blue-500 text-7xl"></i>
        </div>
        <h1 class="text-6xl font-bold text-gray-800 mb-2">404</h1>
        <p class="text-xl text-gray-700 mb-4">Página no encontrada</p>
        <p class="text-gray-600 mb-6">La ruta solicitada no existe.</p>
        <a href="${pageContext.request.contextPath}/dashboard" class="inline-block px-6 py-3 bg-gradient-to-r from-blue-500 to-indigo-600 text-white rounded-xl shadow hover:shadow-lg transition">
            <i class="fas fa-home mr-2"></i> Volver al inicio
        </a>
    </div>
</body>
</html>