package com.fidness.fidness;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PruebaEjercicios {

    public static void main(String[] args) {

        String sql = "SELECT * FROM ejercicios ORDER BY id_ejercicio";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {

            System.out.println("=== EJERCICIOS DE FIDNESS ===");

            while (resultado.next()) {

                System.out.println(
                    "ID: " + resultado.getInt("id_ejercicio")
                    + " | Nombre: " + resultado.getString("nombre")
                    + " | Tipo: " + resultado.getString("tipo")
                );
            }

        } catch (SQLException e) {

            System.out.println("Error al consultar los ejercicios:");
            System.out.println(e.getMessage());

        }
    }
}
