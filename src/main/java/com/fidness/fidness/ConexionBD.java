package com.fidness.fidness;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL =
            "jdbc:mysql://localhost:3306/fidness";

    private static final String USUARIO = "fidness_app";

    public static Connection conectar() throws SQLException {

        String contrasena =
                System.getenv("FIDNESS_DB_PASSWORD");

        if (contrasena == null) {

            throw new SQLException(
                    "Falta configurar la contraseña de MySQL.");
        }

        return DriverManager.getConnection(
                URL, USUARIO, contrasena);
    }
}