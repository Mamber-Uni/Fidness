package com.fidness.fidness;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ServidorFidness {

    private static final int PUERTO = 5000;

    private static final ConcurrentHashMap<String, Integer>
            sesiones = new ConcurrentHashMap<>();

    public static void main(String[] args) {

        try (ServerSocket servidor = new ServerSocket(
                PUERTO, 50, InetAddress.getLoopbackAddress())) {

            System.out.println("Servidor Fidness iniciado.");
            System.out.println("Puerto: " + PUERTO);
            System.out.println("Esperando clientes...");

            while (true) {

                Socket cliente = servidor.accept();

                Thread hilo = new Thread(
                        () -> atenderCliente(cliente));

                hilo.start();
            }

        } catch (IOException e) {

            System.out.println("Error del servidor:");
            System.out.println(e.getMessage());
        }
    }

    private static void atenderCliente(Socket cliente) {

        String hilo = Thread.currentThread().getName();

        try (Socket conexion = cliente;
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(
                         conexion.getInputStream(),
                         StandardCharsets.UTF_8));
             PrintWriter salida = new PrintWriter(
                     conexion.getOutputStream(),
                     true, StandardCharsets.UTF_8)) {

            conexion.setSoTimeout(10000);

            System.out.println("Cliente conectado: " + hilo);

            String peticion = entrada.readLine();

            if ("EJERCICIOS".equals(peticion)) {

                enviarEjercicios(salida);

            } else if ("LOGIN".equals(peticion)) {

                String usuario = entrada.readLine();
                String contrasena = entrada.readLine();

                validarUsuario(usuario, contrasena, salida);

            } else if ("GUARDAR_RUTINA".equals(peticion)) {

                guardarRutina(entrada, salida);

            } else if ("VER_RUTINAS".equals(peticion)) {

                enviarRutinas(entrada, salida);

            } else if ("LOGOUT".equals(peticion)) {

                String token = entrada.readLine();

                if (token != null) {
                    sesiones.remove(token);
                }

                salida.println("OK");

            } else {

                salida.println("ERROR: Peticion no reconocida.");
            }

            System.out.println("Cliente atendido: " + hilo);

        } catch (IOException e) {

            System.out.println("Error de comunicacion.");
        }
    }

    private static String datosEjercicio(ResultSet resultado)
            throws SQLException {

        return resultado.getInt("id_ejercicio") + " | "
                + resultado.getString("nombre_ejercicio") + " | "
                + resultado.getString("tipo") + " | "
                + resultado.getString("descripcion") + " | "
                + resultado.getString("instrucciones");
    }

    private static void enviarEjercicios(PrintWriter salida) {

        String sql = "SELECT id_ejercicio, "
                + "nombre AS nombre_ejercicio, tipo, "
                + "descripcion, instrucciones FROM ejercicios "
                + "ORDER BY id_ejercicio";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consulta =
                     conexion.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {

            while (resultado.next()) {

                salida.println(datosEjercicio(resultado));
            }

            salida.println("FIN");

        } catch (SQLException e) {

            salida.println("ERROR: No se pudieron consultar los ejercicios.");
            System.out.println(e.getMessage());
        }
    }

    private static void validarUsuario(String usuario,
            String contrasena, PrintWriter salida) {

        String sql = "SELECT id_usuario FROM usuarios "
                + "WHERE usuario = ? "
                + "AND contrasena_hash = SHA2(?, 256)";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consulta =
                     conexion.prepareStatement(sql)) {

            consulta.setString(1, usuario);
            consulta.setString(2, contrasena);

            try (ResultSet resultado = consulta.executeQuery()) {

                if (resultado.next()) {

                    int idUsuario = resultado.getInt("id_usuario");

                    String token = UUID.randomUUID().toString();

                    sesiones.put(token, idUsuario);

                    salida.println("OK");
                    salida.println(token);

                    System.out.println(
                            "Sesion iniciada. ID usuario: "
                            + idUsuario);

                } else {

                    salida.println("DENEGADO");
                }
            }

        } catch (SQLException e) {

            salida.println("ERROR");
            System.out.println(e.getMessage());
        }
    }

    private static void guardarRutina(
            BufferedReader entrada, PrintWriter salida)
            throws IOException {

        String token = entrada.readLine();

        Integer idUsuario = token == null
                ? null : sesiones.get(token);

        if (idUsuario == null) {

            salida.println("ERROR: Sesion no valida.");
            return;
        }

        String nombre = entrada.readLine();

        if (nombre == null || nombre.isBlank()
                || nombre.length() > 100) {

            salida.println("ERROR: Nombre de rutina no valido.");
            return;
        }

        int cantidad;
        int[] ejercicios;

        try {

            cantidad = Integer.parseInt(entrada.readLine());

            if (cantidad < 1 || cantidad > 100) {

                salida.println("ERROR: Cantidad de ejercicios no valida.");
                return;
            }

            ejercicios = new int[cantidad];

            for (int i = 0; i < cantidad; i++) {

                ejercicios[i] =
                        Integer.parseInt(entrada.readLine());

                if (ejercicios[i] <= 0) {

                    salida.println("ERROR: Ejercicio no valido.");
                    return;
                }
            }

        } catch (NumberFormatException e) {

            salida.println("ERROR: Datos incorrectos.");
            return;
        }

        String sqlRutina =
                "INSERT INTO rutinas (id_usuario, nombre) VALUES (?, ?)";

        String sqlDetalle =
                "INSERT INTO rutina_ejercicios "
                + "(id_rutina, id_ejercicio) VALUES (?, ?)";

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                int idRutina;

                try (PreparedStatement consulta =
                        conexion.prepareStatement(
                            sqlRutina,
                            Statement.RETURN_GENERATED_KEYS)) {

                    consulta.setInt(1, idUsuario);
                    consulta.setString(2, nombre.trim());

                    consulta.executeUpdate();

                    try (ResultSet claves =
                            consulta.getGeneratedKeys()) {

                        if (!claves.next()) {
                            throw new SQLException(
                                    "No se obtuvo el ID de la rutina.");
                        }

                        idRutina = claves.getInt(1);
                    }
                }

                try (PreparedStatement detalle =
                        conexion.prepareStatement(sqlDetalle)) {

                    for (int idEjercicio : ejercicios) {

                        detalle.setInt(1, idRutina);
                        detalle.setInt(2, idEjercicio);
                        detalle.executeUpdate();
                    }
                }

                conexion.commit();

                salida.println("OK");

                System.out.println(
                        "Rutina guardada. ID: " + idRutina);

            } catch (SQLException e) {

                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {

            salida.println("ERROR: No se pudo guardar la rutina.");
            System.out.println(e.getMessage());
        }
    }

    private static void enviarRutinas(
            BufferedReader entrada, PrintWriter salida)
            throws IOException {

        String token = entrada.readLine();

        Integer idUsuario = token == null
                ? null : sesiones.get(token);

        if (idUsuario == null) {

            salida.println("ERROR: Sesion no valida.");
            return;
        }

        String sql = "SELECT r.id_rutina, "
                + "r.nombre AS nombre_rutina, "
                + "e.id_ejercicio, e.nombre AS nombre_ejercicio, "
                + "e.tipo, e.descripcion, e.instrucciones "
                + "FROM rutinas r "
                + "LEFT JOIN rutina_ejercicios re "
                + "ON r.id_rutina = re.id_rutina "
                + "LEFT JOIN ejercicios e "
                + "ON re.id_ejercicio = e.id_ejercicio "
                + "WHERE r.id_usuario = ? "
                + "ORDER BY r.id_rutina, re.id_detalle";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consulta =
                     conexion.prepareStatement(sql)) {

            consulta.setInt(1, idUsuario);

            try (ResultSet resultado = consulta.executeQuery()) {

                int idAnterior = -1;

                while (resultado.next()) {

                    int idRutina =
                            resultado.getInt("id_rutina");

                    if (idRutina != idAnterior) {

                        salida.println("RUTINA");
                        salida.println(
                                resultado.getString("nombre_rutina"));

                        idAnterior = idRutina;
                    }

                    if (resultado.getObject("id_ejercicio") != null) {

                        salida.println("EJERCICIO");
                        salida.println(datosEjercicio(resultado));
                    }
                }

                salida.println("FIN");
            }

            System.out.println(
                    "Rutinas consultadas. Usuario: " + idUsuario);

        } catch (SQLException e) {

            salida.println("ERROR: No se pudieron consultar las rutinas.");
            System.out.println(e.getMessage());
        }
    }
}
