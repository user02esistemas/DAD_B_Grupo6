<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>500 - Error del servidor</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>body { font-family: 'Poppins', sans-serif; }</style>
</head>
<body class="min-h-screen bg-gradient-to-br from-gray-100 to-slate-200 flex items-center justify-center p-4">
    <div class="text-center max-w-md">
        <div class="inline-block mb-4">
            <i class="fas fa-bug text-gray-600 text-7xl"></i>
        </div>
        <h1 class="text-6xl font-bold text-gray-800 mb-2">500</h1>
        <p class="text-xl text-gray-700 mb-4">Error interno del servidor</p>
        <p class="text-gray-600 mb-6">Ocurrió un error inesperado. Por favor contacte al administrador.</p>
        <a href="${pageContext.request.contextPath}/dashboard" class="inline-block px-6 py-3 bg-gradient-to-r from-gray-600 to-slate-800 text-white rounded-xl shadow">
            <i class="fas fa-home mr-2"></i> Volver al inicio
        </a>
    </div>
</body>
</html>