package SistemaBancario;

import javax.swing.*;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class VentanaBancaria extends JFrame {
    private SistemaBancario sistema;
    private JTextArea textAreaColas;
    private JTextField textNumeroEliminar;

    public VentanaBancaria() {
        sistema = new SistemaBancario();
        configurarVentana();
        inicializarComponentes();
        actualizarVista();
    }

    private void configurarVentana() {
        setTitle("Sistema de Gestión de Turnos Bancarios");
        setSize(700, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
    }

    private void inicializarComponentes() {
        // Panel superior para registrar tickets
        JPanel panelRegistro = new JPanel(new FlowLayout());
        panelRegistro.setBorder(BorderFactory.createTitledBorder("Registrar Nuevo Ticket"));
        
        JButton btnGeneral = new JButton("General");
        JButton btnPreferencial = new JButton("Preferencial");
        JButton btnMoneda = new JButton("Cambio de Moneda");
        
        panelRegistro.add(btnGeneral);
        panelRegistro.add(btnPreferencial);
        panelRegistro.add(btnMoneda);
        
        // Panel central para mostrar las colas
        textAreaColas = new JTextArea();
        textAreaColas.setEditable(false);
        textAreaColas.setFont(new Font("Monospaced", Font.BOLD, 14));
        textAreaColas.setMargin(new Insets(10, 10, 10, 10));
        JScrollPane scrollPane = new JScrollPane(textAreaColas);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Estado actual de la fila de espera"));
        
        // Panel inferior para acciones de atender y eliminar
        JPanel panelAcciones = new JPanel(new FlowLayout());
        panelAcciones.setBorder(BorderFactory.createTitledBorder("Acciones de Atención"));
        
        JButton btnAtender = new JButton("Atender Siguiente");
        btnAtender.setBackground(new Color(144, 238, 144)); // Verde claro
        
        JLabel lblEliminar = new JLabel("N° Ticket a eliminar:");
        textNumeroEliminar = new JTextField(5);
        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.setBackground(new Color(255, 182, 193)); // Rojo claro/Rosado
        
        panelAcciones.add(btnAtender);
        panelAcciones.add(Box.createHorizontalStrut(30));
        panelAcciones.add(lblEliminar);
        panelAcciones.add(textNumeroEliminar);
        panelAcciones.add(btnEliminar);
        
        // Añadir a la ventana principal
        add(panelRegistro, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(panelAcciones, BorderLayout.SOUTH);
        
        // --- Eventos ---
        btnGeneral.addActionListener(e -> registrarTicket("GENERAL"));
        btnPreferencial.addActionListener(e -> registrarTicket("PREFERENCIAL"));
        btnMoneda.addActionListener(e -> registrarTicket("MONEDA"));
        btnAtender.addActionListener(e -> atenderTicket());
        btnEliminar.addActionListener(e -> eliminarTicket());
    }

    private void registrarTicket(String tipo) {
        try {
            Ticket t = sistema.registrar(tipo);
            JOptionPane.showMessageDialog(this, "Ticket registrado exitosamente: [" + t.getNumero() + " - " + t.getTipo() + "]", "Registro", JOptionPane.INFORMATION_MESSAGE);
            actualizarVista();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al registrar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atenderTicket() {
        try {
            Ticket t = sistema.atender();
            JOptionPane.showMessageDialog(this, "Llamando al cliente con el ticket: [" + t.getNumero() + " - " + t.getTipo() + "]", "Atención", JOptionPane.INFORMATION_MESSAGE);
            actualizarVista();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void eliminarTicket() {
        try {
            String texto = textNumeroEliminar.getText().trim();
            if (texto.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Debe ingresar un número de ticket.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int numero = Integer.parseInt(texto);
            Ticket t = sistema.eliminar(numero);
            if (t != null) {
                JOptionPane.showMessageDialog(this, "El ticket N° " + numero + " ha sido eliminado y el cliente se ha retirado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "No se encontró el ticket N° " + numero + " en la fila.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
            textNumeroEliminar.setText("");
            actualizarVista();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese un número entero válido.", "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Intercepción de consola sin modificar la clase original SistemaBancario
    private void actualizarVista() {
        PrintStream originalOut = System.out;
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PrintStream ps = new PrintStream(baos);
            System.setOut(ps);
            
            sistema.mostrar();
            
            System.out.flush();
            String salida = baos.toString();
            textAreaColas.setText(salida);
            
        } catch (Exception ex) {
            textAreaColas.setText("Error al actualizar la vista.");
        } finally {
            System.setOut(originalOut);
        }
    }
}
