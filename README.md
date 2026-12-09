# Fidness



Proyecto final — Programación Cliente Servidor Concurrente

Fidness es una aplicación académica de escritorio que permite consultar ejercicios por grupo muscular, revisar sus instrucciones, crear rutinas de entrenamiento y recuperar las rutinas guardadas.

## 

## Tecnologías



* Java 25 y Java Swing.
* Apache NetBeans y Maven.
* MySQL Server 8.0 y MySQL Connector/J 8.4.0 (JDBC).
* Socket y ServerSocket (TCP/IP, puerto 5000).
* Hilos de Java para atender múltiples conexiones.

## 

## Instalación



1. Instalar JDK 25, Apache NetBeans, MySQL Server y MySQL Workbench.
2. Abrir la carpeta Fidness como proyecto Maven en NetBeans.
3. En MySQL Workbench, conectarse como administrador, abrir `fidness.sql` y ejecutar el script completo. Se crearán las cuatro tablas, los siete ejercicios y el usuario de demostración. El script no elimina rutinas existentes.
4. En una pestaña SQL nueva, crear la cuenta de acceso de la aplicación. Sustituir el marcador por una contraseña propia y segura antes de ejecutar:

```sql
CREATE USER 'fidness\\\_app'@'localhost'
IDENTIFIED BY 'REEMPLAZAR\\\_CON\\\_CONTRASENA\\\_SEGURA';
GRANT SELECT, INSERT ON fidness.\\\* TO 'fidness\\\_app'@'localhost';
```

Si la cuenta ya existe y funciona, no es necesario volver a crearla. La contraseña configurada en Windows debe coincidir con la de esa cuenta.

5. En Windows, abrir las variables de entorno del usuario (Windows + R, ejecutar `rundll32 sysdm.cpl,EditEnvironmentVariables`). Crear o editar `FIDNESS\\\_DB\\\_PASSWORD` con la contraseña de la cuenta `fidness\\\_app`. Cerrar y volver a abrir NetBeans.
6. En NetBeans, seleccionar Clean and Build. Maven descargará el controlador JDBC.

## 

## Ejecución



1. Verificar que MySQL Server esté en funcionamiento (puerto 3306).
2. Ejecutar `PruebaConexion.java` mediante Run File (Shift + F6) para verificar JDBC.
3. Ejecutar `ServidorFidness.java` mediante Run File. Dejar el servidor activo.
4. Ejecutar `Fidness.java` mediante Run File, sin detener el servidor.
5. Iniciar sesión con el usuario de demostración `admin` y la contraseña `1234`.

Estas credenciales corresponden al usuario académico de Fidness, no al usuario de MySQL.

## 

## Funciones y pruebas



* Consultar los siete ejercicios y filtrarlos por grupo muscular.
* Crear una rutina con nombre y al menos un ejercicio.
* Consultar las rutinas guardadas desde Mis rutinas.
* Cerrar la aplicación y el servidor, volver a ejecutarlos e iniciar sesión para verificar la persistencia.
* Ejecutar `PruebaConcurrencia.java` mientras el servidor está activo para generar tres conexiones desde hilos distintos. La prueba inicial con espera artificial permitió observar conexiones simultáneas; la versión final no incluye esa espera.
* Cerrar sesión desde el menú principal.

## 

## Estructura



* `Fidness`, `Login`, `MenuPrincipal`, `VentanaEjercicios`, `CrearRutina`, `VerRutinas`: entrada e interfaces gráficas.
* `Ejercicio` y sus subclases, `Rutina`, `Usuario`: modelos de datos.
* `Datos`, `GestorRutinas`: acceso a las operaciones del cliente.
* `ClienteFidness`: comunicación TCP con el servidor.
* `ServidorFidness`: procesamiento concurrente, autenticación y operaciones de base de datos.
* `ConexionBD`: conexión JDBC.
* `fidness.sql`: preparación de la base de datos.

