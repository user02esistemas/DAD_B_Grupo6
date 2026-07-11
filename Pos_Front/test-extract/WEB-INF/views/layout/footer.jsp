</div>
    </main>

    <script>
        (function() {
            const btn = document.getElementById('toggleSidebar');
            const sb = document.getElementById('sidebar');
            const ov = document.getElementById('sidebarOverlay');
            if (btn && sb) {
                btn.addEventListener('click', function() {
                    sb.classList.add('open');
                    if (ov) ov.classList.remove('hidden');
                });
            }
            if (ov) {
                ov.addEventListener('click', function() {
                    sb.classList.remove('open');
                    ov.classList.add('hidden');
                });
            }
        })();
    </script>
    <c:if test="${not empty extraJs}"><script>${extraJs}</script></c:if>
</body>
</html>