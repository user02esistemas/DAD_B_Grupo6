package com.pos;

import com.pos.config.ConexionBD;

import java.sql.Connection;

/**
 * Clase principal de prueba del backend JAR.
 * Se usa para verificar que la conexión a SQL Server funciona.
 * En el despliegue real, este JAR se importa al proyecto JSP y se usan los DAOs/Services directamente.
 */
public class PosBackend {

    public static void main(String[] args) {
        try (Connection cn = ConexionBD.getConnection()) {
            System.out.println("OK: Conectado a SQL Server");
            System.out.println("DB: " + cn.getCatalog());
            System.out.println("Driver: " + cn.getMetaData().getDriverName());
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
}