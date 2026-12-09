package com.fidness.fidness;

import java.io.*;
import java.net.Socket;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class ClienteFidness {

    private static final String HOST = "localhost";
    private static final int PUERTO = 5000;

    private static String tokenSesion;

    private static Socket conectar() throws IOException {

        Socket cliente = new Socket();

        try {

            cliente.connect(
                    new InetSocketAddress(HOST, PUERTO), 5000);

            cliente.setSoTimeout(10000);

            return cliente;

        } catch (IOException e) {

            cliente.close();
            throw e;
        }
    }

    private static Ejercicio convertirEjercicio(String respuesta)
            throws IOException {

        String[] datos = respuesta.split(" \\| ", 5);

        if (datos.length != 5) {
            throw new IOException("Respuesta no valida.");
        }

        int id;

        try {

            id = Integer.parseInt(datos[0]);

        } catch (NumberFormatException e) {

            throw new IOException("Identificador no valido.", e);
        }

        String nombre = datos[1];
        String tipo = datos[2];
        String descripcion = datos[3];
        String instrucciones = datos[4];

        Ejercicio ejercicio;

        switch (tipo) {

            case "Pierna":
                ejercicio = new EjercicioPierna(
                        nombre, descripcion, instrucciones);
                break;

            case "Brazo":
                ejercicio = new EjercicioBrazo(
                        nombre, descripcion, instrucciones);
                break;

            case "Espalda":
                ejercicio = new EjercicioEspalda(
                        nombre, descripcion, instrucciones);
                break;

            default:
                ejercicio = new Ejercicio(
                        nombre, tipo, descripcion, instrucciones);
                break;
        }

        ejercicio.setIdEjercicio(id);

        return ejercicio;
    }

    public static ArrayList<Ejercicio> obtenerEjercicios()
            throws IOException {

        ArrayList<Ejercicio> ejercicios = new ArrayList<>();

        try (Socket cliente = conectar();
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(
                         cliente.getInputStream(),
                         StandardCharsets.UTF_8));
             PrintWriter salida = new PrintWriter(
                     cliente.getOutputStream(),
                     true, StandardCharsets.UTF_8)) {

            salida.println("EJERCICIOS");

            String respuesta;

            while ((respuesta = entrada.readLine()) != null) {

                if ("FIN".equals(respuesta)) {
                    return ejercicios;
                }

                if (respuesta.startsWith("ERROR:")) {
                    throw new IOException(respuesta);
                }

                ejercicios.add(convertirEjercicio(respuesta));
            }

            throw new IOException("Respuesta incompleta.");
        }
    }

    public static boolean iniciarSesion(String usuario,
            String contrasena) throws IOException {

        cerrarSesion();

        try (Socket cliente = conectar();
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(
                         cliente.getInputStream(),
                         StandardCharsets.UTF_8));
             PrintWriter salida = new PrintWriter(
                     cliente.getOutputStream(),
                     true, StandardCharsets.UTF_8)) {

            salida.println("LOGIN");
            salida.println(usuario);
            salida.println(contrasena);

            String respuesta = entrada.readLine();

            if ("OK".equals(respuesta)) {

                String token = entrada.readLine();

                if (token == null || token.isBlank()) {
                    throw new IOException("Sesion no valida.");
                }

                tokenSesion = token;

                return true;
            }

            if ("DENEGADO".equals(respuesta)) {
                return false;
            }

            throw new IOException("No se pudo validar el usuario.");
        }
    }

    public static void guardarRutina(Rutina rutina)
            throws IOException {

        if (tokenSesion == null) {
            throw new IOException("Debe iniciar sesion.");
        }

        String nombre = rutina.getNombreRutina().trim();

        if (nombre.isEmpty() || nombre.length() > 100
                || nombre.contains("\n") || nombre.contains("\r")) {

            throw new IOException("Nombre de rutina no valido.");
        }

        if (rutina.getListaEjercicios().isEmpty()
                || rutina.getListaEjercicios().size() > 100) {

            throw new IOException("Cantidad de ejercicios no valida.");
        }

        try (Socket cliente = conectar();
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(
                         cliente.getInputStream(),
                         StandardCharsets.UTF_8));
             PrintWriter salida = new PrintWriter(
                     cliente.getOutputStream(),
                     true, StandardCharsets.UTF_8)) {

            salida.println("GUARDAR_RUTINA");
            salida.println(tokenSesion);
            salida.println(nombre);

            salida.println(
                    rutina.getListaEjercicios().size());

            for (Ejercicio ejercicio :
                    rutina.getListaEjercicios()) {

                salida.println(ejercicio.getIdEjercicio());
            }

            String respuesta = entrada.readLine();

            if (!"OK".equals(respuesta)) {

                throw new IOException(
                        respuesta == null
                        ? "No se recibio confirmacion del servidor."
                        : respuesta);
            }
        }
    }

    public static ArrayList<Rutina> obtenerRutinas()
            throws IOException {

        if (tokenSesion == null) {
            throw new IOException("Debe iniciar sesion.");
        }

        ArrayList<Rutina> rutinas = new ArrayList<>();

        try (Socket cliente = conectar();
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(
                         cliente.getInputStream(),
                         StandardCharsets.UTF_8));
             PrintWriter salida = new PrintWriter(
                     cliente.getOutputStream(),
                     true, StandardCharsets.UTF_8)) {

            salida.println("VER_RUTINAS");
            salida.println(tokenSesion);

            Rutina rutinaActual = null;

            String respuesta;

            while ((respuesta = entrada.readLine()) != null) {

                if ("FIN".equals(respuesta)) {
                    return rutinas;
                }

                if (respuesta.startsWith("ERROR:")) {
                    throw new IOException(respuesta);
                }

                if ("RUTINA".equals(respuesta)) {

                    String nombre = entrada.readLine();

                    if (nombre == null) {
                        throw new IOException("Rutina incompleta.");
                    }

                    rutinaActual = new Rutina(nombre);

                    rutinas.add(rutinaActual);

                } else if ("EJERCICIO".equals(respuesta)) {

                    String datos = entrada.readLine();

                    if (rutinaActual == null || datos == null) {
                        throw new IOException("Respuesta no valida.");
                    }

                    rutinaActual.agregarEjercicio(
                            convertirEjercicio(datos));

                } else {

                    throw new IOException("Respuesta no reconocida.");
                }
            }

            throw new IOException("Respuesta incompleta.");
        }
    }

    public static void cerrarSesion() {

        String token = tokenSesion;

        tokenSesion = null;

        if (token == null) {
            return;
        }

        try (Socket cliente = conectar();
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(
                         cliente.getInputStream(),
                         StandardCharsets.UTF_8));
             PrintWriter salida = new PrintWriter(
                     cliente.getOutputStream(),
                     true, StandardCharsets.UTF_8)) {

            salida.println("LOGOUT");
            salida.println(token);

            entrada.readLine();

        } catch (IOException e) {

            System.out.println("No se pudo notificar el cierre de sesion.");
        }
    }

    public static void main(String[] args) {

        try {

            for (Ejercicio ejercicio : obtenerEjercicios()) {

                System.out.println(
                        "ID: " + ejercicio.getIdEjercicio());

                System.out.println(
                        ejercicio.mostrarInformacion());

                System.out.println("--------------------");
            }

        } catch (IOException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}
