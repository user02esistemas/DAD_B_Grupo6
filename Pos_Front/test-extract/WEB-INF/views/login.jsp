<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Iniciar Sesión | Sistema POS</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
    <style>
        body { font-family: 'Poppins', sans-serif; }
        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(20px); }
            to { opacity: 1; transform: translateY(0); }
        }
        .animate-fade-in { animation: fadeIn 0.8s ease-out forwards; }
        .glass-effect {
            background: rgba(255, 255, 255, 0.85);
            backdrop-filter: blur(12px);
            -webkit-backdrop-filter: blur(12px);
        }
        .gradient-bg {
            background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 50%, #bbf7d0 100%);
        }
        .input-focus-effect:focus-within {
            transform: translateY(-2px);
            box-shadow: 0 8px 20px rgba(34, 197, 94, 0.15);
        }
    </style>
</head>
<body class="gradient-bg min-h-screen flex items-center justify-center p-4">
    <div class="w-full max-w-md animate-fade-in">
        <div class="text-center mb-8">
            <div class="inline-flex items-center justify-center w-20 h-20 bg-gradient-to-br from-green-500 to-emerald-600 rounded-2xl shadow-lg mb-4">
                <i class="fas fa-store text-white text-3xl"></i>
            </div>
            <h1 class="text-3xl font-bold text-gray-800">Sistema POS</h1>
            <p class="text-gray-600 mt-2">Panel de Administración</p>
        </div>

        <div class="glass-effect rounded-2xl shadow-2xl p-8 border border-white/30">
            <h2 class="text-2xl font-bold text-gray-800 mb-2">Iniciar Sesión</h2>
            <p class="text-gray-500 text-sm mb-6">Ingrese sus credenciales para continuar</p>

            <c:if test="${not empty error}">
                <div class="mb-4 p-3 rounded-lg bg-red-50 border border-red-200 flex items-center gap-2">
                    <i class="fas fa-exclamation-circle text-red-500"></i>
                    <span class="text-red-700 text-sm">${error}</span>
                </div>
            </c:if>

            <form id="loginForm" action="${pageContext.request.contextPath}/auth?accion=login" method="POST" class="space-y-5">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <div class="input-focus-effect transition-all duration-300">
                    <label class="block text-sm font-medium text-gray-700 mb-2">
                        <i class="fas fa-envelope text-gray-400 mr-1"></i> Correo electrónico
                    </label>
                    <input type="email" name="email" id="email" required
                           value="${email}"
                           placeholder="usuario@correo.com"
                           class="w-full px-4 py-3 border border-gray-300 rounded-xl focus:ring-2 focus:ring-green-500 focus:border-transparent outline-none transition">
                </div>

                <div class="input-focus-effect transition-all duration-300">
                    <label class="block text-sm font-medium text-gray-700 mb-2">
                        <i class="fas fa-lock text-gray-400 mr-1"></i> Contraseña
                    </label>
                    <div class="relative">
                        <input type="password" name="password" id="password" required
                               placeholder="••••••••"
                               class="w-full px-4 py-3 border border-gray-300 rounded-xl focus:ring-2 focus:ring-green-500 focus:border-transparent outline-none transition pr-12">
                        <button type="button" id="togglePwd" class="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600">
                            <i class="fas fa-eye"></i>
                        </button>
                    </div>
                </div>

                <button type="submit" id="btnLogin"
                        class="w-full py-3 bg-gradient-to-r from-green-500 to-emerald-600 text-white font-semibold rounded-xl shadow-lg hover:shadow-xl hover:from-green-600 hover:to-emerald-700 transform hover:-translate-y-0.5 transition-all duration-300">
                    <i class="fas fa-sign-in-alt mr-2"></i>
                    <span id="btnText">Ingresar</span>
                </button>
            </form>

            <div class="mt-6 text-center text-xs text-gray-500">
                <p class="font-semibold text-gray-600 mb-1">Usuarios de prueba:</p>
                <p>admin@prueba.com / admin</p>
                <p>manager@prueba.com / manager</p>
                <p>sales@prueba.com / sales</p>
            </div>
        </div>

        <p class="text-center text-gray-500 text-xs mt-6">
            &copy; <%= java.time.Year.now().getValue() %> Sistema POS PAF Web
        </p>
    </div>

    <script>
        document.getElementById('togglePwd').addEventListener('click', function () {
            const p = document.getElementById('password');
            const i = this.querySelector('i');
            if (p.type === 'password') {
                p.type = 'text';
                i.classList.replace('fa-eye', 'fa-eye-slash');
            } else {
                p.type = 'password';
                i.classList.replace('fa-eye-slash', 'fa-eye');
            }
        });
    </script>
</body>
</html>