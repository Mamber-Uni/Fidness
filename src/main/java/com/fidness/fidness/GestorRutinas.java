package com.fidness.fidness;

import java.io.IOException;
import java.util.ArrayList;

public class GestorRutinas {

    public static void guardarRutina(Rutina rutina)
            throws IOException {

        ClienteFidness.guardarRutina(rutina);
    }

    public static ArrayList<Rutina> obtenerRutinas()
            throws IOException {

        return ClienteFidness.obtenerRutinas();
    }
}
