package SistemaBancario;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("==============================================");
        System.out.println("=== SISTEMA DE GESTIÓN DE TURNOS BANCARIOS ===");
        System.out.println("==============================================");
        System.out.println("1. Iniciar en Modo Gráfico (Ventana UI)");
        System.out.println("2. Iniciar en Modo Consola (Terminal)");
        System.out.print("Seleccione una opción: ");
        
        String opcion = scanner.nextLine();
        
        if (opcion.trim().equals("1")) {
            System.out.println("Iniciando Modo Gráfico...");
            // Ejecutamos la UI en el hilo de eventos de Swing para seguridad
            javax.swing.SwingUtilities.invokeLater(() -> {
                System.out.println("Construyendo la ventana...");
                VentanaBancaria ventana = new VentanaBancaria();
                ventana.setVisible(true);
                // Forzar a que la ventana aparezca por encima del IDE
                ventana.setAlwaysOnTop(true);
                ventana.toFront();
                ventana.requestFocus();
                ventana.setAlwaysOnTop(false);
                System.out.println("¡Ventana mostrada! Por favor revisa tu barra de tareas o detrás de tu editor.");
            });
        } else if (opcion.trim().equals("2")) {
            iniciarModoConsola(scanner);
        } else {
            System.out.println("Opción no válida. Saliendo del programa...");
        }
    }

    private static void iniciarModoConsola(Scanner scanner) {
        SistemaBancario sistema = new SistemaBancario();
        boolean ejecutando = true;

        while (ejecutando) {
            System.out.println("\n--- MODO CONSOLA ---");
            System.out.println("Estado actual de la fila:");
            sistema.mostrar();
            
            System.out.println("\nAcciones disponibles:");
            System.out.println("1. Registrar Ticket General");
            System.out.println("2. Registrar Ticket Preferencial");
            System.out.println("3. Registrar Ticket de Cambio de Moneda");
            System.out.println("4. Atender al siguiente cliente");
            System.out.println("5. Eliminar un Ticket (Cliente se retira)");
            System.out.println("6. Salir");
            System.out.print("Seleccione una opción: ");
            
            String op = scanner.nextLine();
            
            try {
                switch (op.trim()) {
                    case "1":
                        Ticket t1 = sistema.registrar("GENERAL");
                        System.out.println(">>> Ticket registrado: [" + t1.getNumero() + " - " + t1.getTipo() + "]");
                        break;
                    case "2":
                        Ticket t2 = sistema.registrar("PREFERENCIAL");
                        System.out.println(">>> Ticket registrado: [" + t2.getNumero() + " - " + t2.getTipo() + "]");
                        break;
                    case "3":
                        Ticket t3 = sistema.registrar("MONEDA");
                        System.out.println(">>> Ticket registrado: [" + t3.getNumero() + " - " + t3.getTipo() + "]");
                        break;
                    case "4":
                        Ticket tAtendido = sistema.atender();
                        System.out.println("\n>>> ATENDIENDO A CLIENTE CON TICKET: [" + tAtendido.getNumero() + " - " + tAtendido.getTipo() + "]\n");
                        break;
                    case "5":
                        System.out.print("Ingrese número de ticket a eliminar: ");
                        int num = Integer.parseInt(scanner.nextLine().trim());
                        Ticket elim = sistema.eliminar(num);
                        if (elim != null) {
                            System.out.println(">>> Ticket " + num + " eliminado correctamente. El cliente se ha retirado.");
                        } else {
                            System.out.println(">>> Error: Ticket " + num + " no encontrado en la fila.");
                        }
                        break;
                    case "6":
                        ejecutando = false;
                        System.out.println("Saliendo del modo consola...");
                        break;
                    default:
                        System.out.println("Opción no válida. Intente nuevamente.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Por favor, ingrese un número válido.");
            } catch (Exception e) {
                System.out.println("Error del Sistema: " + e.getMessage());
            }
        }
    }
}