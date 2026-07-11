package com.pos.web.listener;

import com.pos.config.ConexionBD;
import com.pos.dao.DAOFactory;
import com.pos.dto.CategoriaDTO;
import com.pos.dao.CategoriaDAO;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Listener de inicio/fin de la aplicacion.
 * Inicializa el pool de conexiones y cierra al apagar.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger LOGGER = Logger.getLogger(AppContextListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        LOGGER.log(Level.INFO, "========================================");
        LOGGER.log(Level.INFO, "Sistema POS PAF Web - Iniciando...");
        LOGGER.log(Level.INFO, "========================================");
        try {
            // Forzar carga del pool de conexiones
            CategoriaDAO dao = DAOFactory.get(CategoriaDAO.class);
            int total = dao.countAll(null, null);
            LOGGER.log(Level.INFO, "BD OK. Categorias registradas: {0}", total);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "ERROR conectando a BD: " + e.getMessage(), e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        LOGGER.info("Aplicacion finalizada.");
    }
}