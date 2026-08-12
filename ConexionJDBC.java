package conexionjdbc;

import java.sql.*;
import java.util.Scanner;

public class ConexionJDBC {

    public static void main(String[] args) {

        // Datos de conexión a la base de datos MySQL.
        String usuario = "root";
        String password = "";
        String url = "jdbc:mysql://localhost:3306/cinevo";

        Scanner scanner = new Scanner(System.in);

        try {
            // Carga el controlador JDBC de MySQL.
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Abre la conexión con la base de datos.
            Connection conexion = DriverManager.getConnection(url, usuario, password);

            int opcion;

            // Menú principal del programa.
            do {
                System.out.println("\n==============================");
                System.out.println("       GESTIÓN DE CLIENTES");
                System.out.println("==============================");
                System.out.println("1. Insertar cliente");
                System.out.println("2. Mostrar clientes");
                System.out.println("3. Actualizar cliente");
                System.out.println("4. Eliminar cliente");
                System.out.println("5. Salir");
                System.out.println("==============================");
                System.out.print("Seleccione una opción: ");

                opcion = scanner.nextInt();
                scanner.nextLine();

                switch (opcion) {

                    case 1:
                        // INSERT: agrega un nuevo cliente a la tabla.
                        System.out.print("Ingrese el nombre: ");
                        String nombre = scanner.nextLine();

                        System.out.print("Ingrese el email (opcional): ");
                        String email = scanner.nextLine();

                        String sqlInsert = "INSERT INTO clientes (nombre, email) VALUES (?, ?)";

                        // PreparedStatement permite enviar valores de forma segura.
                        PreparedStatement psInsert = conexion.prepareStatement(sqlInsert);

                        psInsert.setString(1, nombre);

                        // Si el email está vacío, se guarda como NULL.
                        if (email.isEmpty()) {
                            psInsert.setNull(2, Types.VARCHAR);
                        } else {
                            psInsert.setString(2, email);
                        }

                        psInsert.executeUpdate();

                        System.out.println("Cliente insertado correctamente.");
                        psInsert.close();
                        break;

                    case 2:
                        // SELECT: consulta y muestra los clientes almacenados.
                        String sqlSelect = "SELECT * FROM clientes";

                        PreparedStatement psSelect = conexion.prepareStatement(sqlSelect);
                        ResultSet rs = psSelect.executeQuery();

                        System.out.println("\n========= CLIENTES =========");

                        while (rs.next()) {
                            System.out.println(
                                "ID: " + rs.getInt("id_cliente")
                                + " | Nombre: " + rs.getString("nombre")
                                + " | Email: " + rs.getString("email")
                            );
                        }

                        rs.close();
                        psSelect.close();
                        break;

                    case 3:
                        // UPDATE: modifica los datos de un cliente existente.
                        System.out.print("Ingrese el ID del cliente: ");
                        int idActualizar = scanner.nextInt();
                        scanner.nextLine();

                        System.out.print("Ingrese el nuevo nombre: ");
                        String nuevoNombre = scanner.nextLine();

                        System.out.print("Ingrese el nuevo email (opcional): ");
                        String nuevoEmail = scanner.nextLine();

                        String sqlUpdate = "UPDATE clientes SET nombre = ?, email = ? WHERE id_cliente = ?";

                        PreparedStatement psUpdate = conexion.prepareStatement(sqlUpdate);

                        psUpdate.setString(1, nuevoNombre);

                        if (nuevoEmail.isEmpty()) {
                            psUpdate.setNull(2, Types.VARCHAR);
                        } else {
                            psUpdate.setString(2, nuevoEmail);
                        }

                        psUpdate.setInt(3, idActualizar);

                        // Devuelve la cantidad de registros modificados.
                        int filasActualizadas = psUpdate.executeUpdate();

                        if (filasActualizadas > 0) {
                            System.out.println("Cliente actualizado correctamente.");
                        } else {
                            System.out.println("No existe un cliente con ese ID.");
                        }

                        psUpdate.close();
                        break;

                    case 4:
                        // DELETE: elimina un cliente específico.
                        System.out.print("Ingrese el ID del cliente que desea eliminar: ");
                        int idEliminar = scanner.nextInt();
                        scanner.nextLine();

                        System.out.print("¿Está seguro de eliminarlo? (S/N): ");
                        String confirmar = scanner.nextLine();

                        if (confirmar.equalsIgnoreCase("S")) {

                            String sqlDelete = "DELETE FROM clientes WHERE id_cliente = ?";

                            PreparedStatement psDelete = conexion.prepareStatement(sqlDelete);
                            psDelete.setInt(1, idEliminar);

                            // Devuelve la cantidad de registros eliminados.
                            int filasEliminadas = psDelete.executeUpdate();

                            if (filasEliminadas > 0) {
                                System.out.println("Cliente eliminado correctamente.");
                            } else {
                                System.out.println("No existe un cliente con ese ID.");
                            }

                            psDelete.close();

                        } else {
                            System.out.println("Operación cancelada.");
                        }
                        break;

                    case 5:
                        System.out.println("Programa finalizado.");
                        break;

                    default:
                        System.out.println("Opción no válida.");
                }

            } while (opcion != 5);

            // Cierra la conexión con MySQL al terminar el programa.
            conexion.close();
            scanner.close();

        } catch (ClassNotFoundException ex) {
            // Se ejecuta si no se encuentra el controlador JDBC de MySQL.
            System.out.println("No se encontró el controlador JDBC de MySQL.");
            ex.printStackTrace();

        } catch (SQLException ex) {
            // Muestra errores relacionados con la conexión o las consultas SQL.
            System.out.println("Ocurrió un error con la base de datos.");
            ex.printStackTrace();
        }
    }
}
