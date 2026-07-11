package post_front_jframe;

import com.pos.dto.UsuarioDTO;
import javax.swing.UIManager;

/**
 * Clase Principal y Punto de Entrada del Sistema POS en JFrame.
 * Establece el Look & Feel del sistema operativo e inicia el flujo de Autenticación.
 */
public class Post_Front_JFrame {

    public static void main(String[] args) {
        // 1. Establecer Look & Feel nativo para un aspecto profesional integrado
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignore) {}

        // 2. Ejecutar la UI en el Event Dispatch Thread (EDT) de Swing
        java.awt.EventQueue.invokeLater(() -> {
            // Instanciar y mostrar el diálogo de inicio de sesión
            LoginDialog login = new LoginDialog();
            login.setVisible(true);

            // 3. Verificar si la autenticación fue exitosa
            UsuarioDTO usuario = login.getUsuarioAutenticado();
            if (usuario != null) {
                // Instanciar y abrir la ventana principal con el usuario inyectado
                MainFrame mainFrame = new MainFrame(usuario);
                mainFrame.setVisible(true);
            } else {
                // Si se cerró la ventana sin ingresar, finalizar el proceso
                System.exit(0);
            }
        });
    }
}
// Forzar compilación limpia del proyecto.
