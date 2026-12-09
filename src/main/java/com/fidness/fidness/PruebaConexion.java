package com.fidness.fidness;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {

        try (Connection conexion = ConexionBD.conectar()) {

            System.out.println("Conexion exitosa con Fidness.");

        } catch (SQLException e) {

            System.out.println("Error de conexion:");
            System.out.println(e.getMessage());

        }
    }
}
