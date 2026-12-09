package com.fidness.fidness;

import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JOptionPane;

public class Datos {

    public static ArrayList<Ejercicio> obtenerEjercicios() {

        try {

            return ClienteFidness.obtenerEjercicios();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    null,
                    "No se pudieron cargar los ejercicios.\n"
                    + "Compruebe que el servidor este funcionando.",
                    "Error de conexion",
                    JOptionPane.ERROR_MESSAGE
            );

            return new ArrayList<>();
        }
    }
}
