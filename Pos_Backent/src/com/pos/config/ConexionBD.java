package com.pos.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Clase para gestionar la conexion a SQL Server.
 * Patron inspirado en Conexion de proyectos referenciales.
 * Carga la configuracion desde db.properties en el classpath.
 */
public class ConexionBD {

    private static final Logger LOGGER = Logger.getLogger(ConexionBD.class.getName());

    private static String url;
    private static String driver;
    private static String usr;
    private static String pwd;

    static {
        try {
            Properties props = cargarPropiedades();
            url    = props.getProperty("db.url");
            driver = props.getProperty("db.driver");
            usr    = props.getProperty("db.username");
            pwd    = props.getProperty("db.password");

            // Cargar el driver JDBC explicitamente
            try {
                Class.forName(driver);
            } catch (ClassNotFoundException e) {
                LOGGER.log(Level.SEVERE, "No se encontro el driver JDBC: " + driver, e);
                throw new RuntimeException("Driver JDBC no encontrado: " + driver, e);
            }

            LOGGER.log(Level.INFO, "Conexion configurada: {0}", url);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "No se pudo cargar db.properties", e);
            throw new RuntimeException("No se pudo cargar la configuracion de BD", e);
        }
    }

    private ConexionBD() {
    }

    /**
     * Abre y devuelve una nueva conexion a SQL Server.
     * Cada llamada obtiene una conexion independiente.
     * El caller debe cerrarla con try-with-resources.
     */
    public static Connection getConnection() throws SQLException {
        try {
            Connection cn = DriverManager.getConnection(url, usr, pwd);
            return cn;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al conectar a la BD: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Cierra una conexion de forma segura.
     */
    public static void cerrar(Connection cn) {
        if (cn != null) {
            try {
                if (!cn.isClosed()) cn.close();
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error al cerrar conexion", e);
            }
        }
    }

    private static Properties cargarPropiedades() throws IOException {
        Properties props = new Properties();
        try (InputStream in = ConexionBD.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IOException("No se encontro db.properties en el classpath");
            }
            props.load(in);
        }
        return props;
    }
}