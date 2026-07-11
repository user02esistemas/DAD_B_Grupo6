</div> <!-- Cierre de class="p-4 sm:p-6" -->
        </main>
    </div> <!-- Cierre de class="min-h-screen flex" -->

    <!-- Scripts de Layout General (Sidebar Móvil y Logout Modal) -->
    <script>
        // Interceptor global de peticiones Fetch para detectar expiración de sesión (401)
        (function() {
            var originalFetch = window.fetch;
            window.fetch = function() {
                return originalFetch.apply(this, arguments).then(function(response) {
                    if (response.status === 401) {
                        if (typeof Swal !== 'undefined') {
                            Swal.fire({
                                icon: 'warning',
                                title: 'Sesión Expirada',
                                text: 'Tu sesión ha terminado. Por favor, inicia sesión nuevamente para continuar.',
                                confirmButtonText: 'Iniciar Sesión',
                                allowOutsideClick: false
                            }).then(function() {
                                window.location.href = '${ctx}/auth?accion=login';
                            });
                        } else {
                            alert('Tu sesión ha expirado. Por favor, inicia sesión de nuevo.');
                            window.location.href = '${ctx}/auth?accion=login';
                        }
                        throw new Error('Sesión expirada');
                    }
                    return response;
                });
            };
        })();

        document.addEventListener('DOMContentLoaded', function() {
            var logoutBtn = document.getElementById('logoutBtn');
            var logoutModal = document.getElementById('logoutModal');
            var modalContent = document.getElementById('modalContent');

            var closeModal = document.getElementById('closeModal');
            var cancelLogout = document.getElementById('cancelLogout');
            var closeSidebarBtn = document.getElementById('closeSidebarBtn');
            var mobileMenuBtn = document.getElementById('mobileMenuBtn');
            var sidebarContainer = document.getElementById('sidebarContainer');
            var sidebarOverlay = document.getElementById('sidebarOverlay');

            // --- Lógica del Modal de Logout ---
            function showLogoutModal() {
                if (logoutModal && modalContent) {
                    logoutModal.classList.remove('hidden');
                    setTimeout(function() {
                        modalContent.classList.remove('scale-95', 'opacity-0');
                        modalContent.classList.add('scale-100', 'opacity-100');
                    }, 10);
                }
            }

            function hideLogoutModal() {
                if (modalContent) {
                    modalContent.classList.remove('scale-100', 'opacity-100');
                    modalContent.classList.add('scale-95', 'opacity-0');
                    setTimeout(function() {
                        logoutModal.classList.add('hidden');
                    }, 300);
                }
            }

            if (logoutBtn) {
                logoutBtn.addEventListener('click', function(e) {
                    e.preventDefault();
                    showLogoutModal();
                });
            }

            if (closeModal) closeModal.addEventListener('click', hideLogoutModal);
            if (cancelLogout) cancelLogout.addEventListener('click', hideLogoutModal);

            if (logoutModal) {
                logoutModal.addEventListener('click', function(e) {
                    if (e.target === logoutModal) hideLogoutModal();
                });
            }

            // --- Lógica de la Sidebar Móvil ---
            window.closeMobileSidebar = function() {
                if (sidebarContainer && sidebarOverlay) {
                    sidebarContainer.classList.remove('open');
                    sidebarOverlay.classList.remove('active');
                    document.body.style.overflow = '';
                }
            };

            if (closeSidebarBtn) {
                closeSidebarBtn.addEventListener('click', closeMobileSidebar);
            }

            if (mobileMenuBtn && sidebarContainer && sidebarOverlay) {
                mobileMenuBtn.addEventListener('click', function() {
                    sidebarContainer.classList.toggle('open');
                    sidebarOverlay.classList.toggle('active');
                    document.body.style.overflow = sidebarContainer.classList.contains('open') ? 'hidden' : '';
                });

                sidebarOverlay.addEventListener('click', closeMobileSidebar);
            }

            window.addEventListener('resize', function() {
                if (window.innerWidth >= 1024) {
                    closeMobileSidebar();
                }
            });
        });
    </script>
    <c:if test="${not empty extraJs}"><script>${extraJs}</script></c:if>
</body>
</html>