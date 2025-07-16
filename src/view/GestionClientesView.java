
package view;

import controller.ClienteController;
import model.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class GestionClientesView extends JFrame {
    private ClienteController controller;
    private final JTable table;
    private final DefaultTableModel tableModel;

    public GestionClientesView() {
        this.controller = new ClienteController();
        setTitle("Gestión de Clientes");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(25, 25, 112));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Gestión de Clientes", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        String[] columnNames = {"ID Cliente", "Nombre Completo", "Teléfono", "Dirección"};
        tableModel = new DefaultTableModel(columnNames, 0) {
             @Override
             public boolean isCellEditable(int row, int column) {
                 return false; // hace que la tabla no sea editable
             }
        };
        table = new JTable(tableModel);
        loadClientes();
        
        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setOpaque(false);

        JButton btnNuevo = new JButton("Nuevo Cliente");
        JButton btnEditar = new JButton("Editar Seleccionado");
        JButton btnEliminar = new JButton("Eliminar Seleccionado");
        
        // *estilo de botones*
        btnNuevo.setBackground(new Color(255, 215, 0));
        btnEditar.setBackground(new Color(255, 215, 0));
        btnEliminar.setBackground(Color.RED);
        btnEliminar.setForeground(Color.WHITE);

        buttonPanel.add(btnNuevo);
        buttonPanel.add(btnEditar);
        buttonPanel.add(btnEliminar);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // *acciones de botones*
        btnNuevo.addActionListener(e -> onNuevoCliente());
        btnEditar.addActionListener(e -> onEditarCliente());
        btnEliminar.addActionListener(e -> onEliminarCliente());
        
        add(mainPanel);
    }
    
    private void loadClientes() {
        tableModel.setRowCount(0);
        for (Cliente cliente : controller.getClientes()) {
            tableModel.addRow(new Object[]{
                cliente.getId(), cliente.getNombreCompleto(),
                cliente.getTelefono(), cliente.getDireccion()
            });
        }
    }
    
    private void onNuevoCliente() {
        // creamos los campos de texto para el diálogo
        JTextField idField = new JTextField();
        JTextField nombreField = new JTextField();
        JTextField telefonoField = new JTextField();
        JTextField direccionField = new JTextField();

        // creamos un panel para organizar los componentes del diálogo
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
                controller.agregarCliente(idField.getText(), nombreField.getText(), telefonoField.getText(), direccionField.getText());
                loadClientes(); // refresca la tabla si se agrega correctamente
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al agregar cliente: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void onEditarCliente() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, seleccione un cliente para editar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // obtenemos los datos actuales del cliente seleccionado
        String idOriginal = (String) tableModel.getValueAt(selectedRow, 0);
        String nombreActual = (String) tableModel.getValueAt(selectedRow, 1);
        String telefonoActual = (String) tableModel.getValueAt(selectedRow, 2);
        String direccionActual = (String) tableModel.getValueAt(selectedRow, 3);
        
        // creamos los campos de texto con la información actual
        JTextField nombreField = new JTextField(nombreActual);
        JTextField telefonoField = new JTextField(telefonoActual);
        JTextField direccionField = new JTextField(direccionActual);

        // creamos el panel para el diálogo
        JPanel panelDialogo = new JPanel(new GridLayout(0, 2, 5, 5));
        panelDialogo.add(new JLabel("ID Cliente:"));
        panelDialogo.add(new JLabel(idOriginal)); // el id no se puede editar
        panelDialogo.add(new JLabel("Nombre Completo:"));
        panelDialogo.add(nombreField);
        panelDialogo.add(new JLabel("Teléfono:"));
        panelDialogo.add(telefonoField);
        panelDialogo.add(new JLabel("Dirección:"));
        panelDialogo.add(direccionField);

        int result = JOptionPane.showConfirmDialog(this, panelDialogo, "Editar Cliente", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                controller.modificarCliente(idOriginal, nombreField.getText(), telefonoField.getText(), direccionField.getText());
                loadClientes(); // refresca la tabla con los datos nuevos
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al modificar cliente: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onEliminarCliente() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, seleccione un cliente para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String idCliente = (String) tableModel.getValueAt(selectedRow, 0);
        String nombreCliente = (String) tableModel.getValueAt(selectedRow, 1);
        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de que desea eliminar a '" + nombreCliente + "'?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.eliminarCliente(idCliente);
                loadClientes();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar cliente: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}