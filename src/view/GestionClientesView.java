
package view;

import client.ServidorConnector;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class GestionClientesView extends JFrame {

    private final DefaultTableModel tableModel;
    private final JTable table;

    public GestionClientesView() {
        setTitle("Gestión de Clientes");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // --- Diseño de la interfaz (se mantiene igual) ---
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(60, 63, 65));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel titleLabel = new JLabel("Gestión de Clientes", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        String[] columnNames = {"ID Cliente", "Nombre Completo", "Teléfono", "Dirección"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton btnNuevo = new JButton("Nuevo Cliente");
        JButton btnEditar = new JButton("Editar Seleccionado");
        JButton btnEliminar = new JButton("Eliminar Seleccionado");
        btnEliminar.setBackground(Color.RED);
        btnEliminar.setForeground(Color.WHITE);
        buttonPanel.add(btnNuevo);
        buttonPanel.add(btnEditar);
        buttonPanel.add(btnEliminar);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);

        // --- Lógica de comunicación con el servidor ---
        loadClientes();

        btnNuevo.addActionListener(e -> onNuevoCliente());
        btnEditar.addActionListener(e -> onEditarCliente());
        btnEliminar.addActionListener(e -> onEliminarCliente());
    }

    private void loadClientes() {
        tableModel.setRowCount(0);
        try {
            String respuesta = ServidorConnector.getInstance().enviarPeticion("LISTAR_CLIENTES");
            if (respuesta.startsWith("OK:")) {
                String datos = respuesta.substring(3);
                if (!datos.isEmpty()) {
                    String[] clientes = datos.split("\\|");
                    for (String clienteData : clientes) {
                        tableModel.addRow(clienteData.split(";"));
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, respuesta, "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (HeadlessException | IOException e) {
            JOptionPane.showMessageDialog(this, "Error de conexión al cargar clientes: " + e.getMessage(), "Error de Red", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onNuevoCliente() {
        JTextField idField = new JTextField();
        JTextField nombreField = new JTextField();
        JTextField telefonoField = new JTextField();
        JTextField direccionField = new JTextField();
        JPanel panelDialogo = new JPanel(new GridLayout(0, 2, 5, 5));
        panelDialogo.add(new JLabel("ID Cliente:"));
        panelDialogo.add(idField);
        panelDialogo.add(new JLabel("Nombre Completo:"));
        panelDialogo.add(nombreField);
        panelDialogo.add(new JLabel("Teléfono:"));
        panelDialogo.add(telefonoField);
        panelDialogo.add(new JLabel("Dirección:"));
        panelDialogo.add(direccionField);

        int result = JOptionPane.showConfirmDialog(this, panelDialogo, "Agregar Nuevo Cliente", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                String peticion = String.join(";", "AGREGAR_CLIENTE", idField.getText(), nombreField.getText(), telefonoField.getText(), direccionField.getText());
                String respuesta = ServidorConnector.getInstance().enviarPeticion(peticion);
                if (respuesta.startsWith("OK:")) {
                    loadClientes();
                } else {
                    JOptionPane.showMessageDialog(this, respuesta, "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (HeadlessException | IOException e) {
                JOptionPane.showMessageDialog(this, "Error de conexión al agregar cliente: " + e.getMessage(), "Error de Red", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onEditarCliente() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, seleccione un cliente para editar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idOriginal = tableModel.getValueAt(selectedRow, 0).toString();
        String nombreActual = tableModel.getValueAt(selectedRow, 1).toString();
        String telefonoActual = tableModel.getValueAt(selectedRow, 2).toString();
        String direccionActual = tableModel.getValueAt(selectedRow, 3).toString();
        JTextField nombreField = new JTextField(nombreActual);
        JTextField telefonoField = new JTextField(telefonoActual);
        JTextField direccionField = new JTextField(direccionActual);
        JPanel panelDialogo = new JPanel(new GridLayout(0, 2, 5, 5));
        panelDialogo.add(new JLabel("Nombre Completo:"));
        panelDialogo.add(nombreField);
        panelDialogo.add(new JLabel("Teléfono:"));
        panelDialogo.add(telefonoField);
        panelDialogo.add(new JLabel("Dirección:"));
        panelDialogo.add(direccionField);
        
        int result = JOptionPane.showConfirmDialog(this, panelDialogo, "Editar Cliente", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                String peticion = String.join(";", "MODIFICAR_CLIENTE", idOriginal, nombreField.getText(), telefonoField.getText(), direccionField.getText());
                String respuesta = ServidorConnector.getInstance().enviarPeticion(peticion);
                if (respuesta.startsWith("OK:")) {
                    loadClientes();
                } else {
                    JOptionPane.showMessageDialog(this, respuesta, "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error de conexión al modificar cliente: " + e.getMessage(), "Error de Red", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onEliminarCliente() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, seleccione un cliente para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idCliente = tableModel.getValueAt(selectedRow, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de que desea eliminar este cliente?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String peticion = "ELIMINAR_CLIENTE;" + idCliente;
                String respuesta = ServidorConnector.getInstance().enviarPeticion(peticion);
                if (respuesta.startsWith("OK:")) {
                    loadClientes();
                } else {
                    JOptionPane.showMessageDialog(this, respuesta, "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (HeadlessException | IOException e) {
                JOptionPane.showMessageDialog(this, "Error de conexión al eliminar cliente: " + e.getMessage(), "Error de Red", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}