
package view;

import controller.ProductoController;
import model.Producto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class GestionProductosView extends JFrame {
    private ProductoController controller;
    private final JTable table;
    private final DefaultTableModel tableModel;

    public GestionProductosView() {
        this.controller = new ProductoController();
        setTitle("Gestión de Productos");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(25, 25, 112));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Gestión de Productos", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        String[] columnNames = {"ID Producto", "Descripción", "Precio", "Stock"};
        tableModel = new DefaultTableModel(columnNames, 0) {
             @Override
             public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        loadProductos();
        
        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setOpaque(false);

        JButton btnNuevo = new JButton("Nuevo Producto");
        JButton btnEditar = new JButton("Editar Seleccionado");
        JButton btnEliminar = new JButton("Eliminar Seleccionado");
        
        btnNuevo.setBackground(new Color(255, 215, 0));
        btnEditar.setBackground(new Color(255, 215, 0));
        btnEliminar.setBackground(Color.RED);
        btnEliminar.setForeground(Color.WHITE);

        buttonPanel.add(btnNuevo);
        buttonPanel.add(btnEditar);
        buttonPanel.add(btnEliminar);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // --- acciones ---
        btnNuevo.addActionListener(e -> onNuevoProducto());
        btnEditar.addActionListener(e -> onEditarProducto());
        btnEliminar.addActionListener(e -> onEliminarProducto());
        
        add(mainPanel);
    }
    
    private void loadProductos() {
        tableModel.setRowCount(0);
        for (Producto producto : controller.getProductos()) {
            tableModel.addRow(new Object[]{
                producto.getId(), producto.getDescripcion(),
                String.format("%.2f", producto.getPrecio()), // formatea el precio
                producto.getCantidadEnStock()
            });
        }
    }

    private void onNuevoProducto() {
        JTextField idField = new JTextField();
        JTextField descField = new JTextField();
        JTextField precioField = new JTextField();
        JTextField stockField = new JTextField();

        JPanel panelDialogo = new JPanel(new GridLayout(0, 2, 5, 5));
        panelDialogo.add(new JLabel("ID Producto:"));
        panelDialogo.add(idField);
        panelDialogo.add(new JLabel("Descripción:"));
        panelDialogo.add(descField);
        panelDialogo.add(new JLabel("Precio:"));
        panelDialogo.add(precioField);
        panelDialogo.add(new JLabel("Stock:"));
        panelDialogo.add(stockField);

        int result = JOptionPane.showConfirmDialog(this, panelDialogo, "Agregar Nuevo Producto", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                controller.agregarProducto(idField.getText(), descField.getText(), precioField.getText(), stockField.getText());
                loadProductos();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al agregar producto: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onEditarProducto() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, seleccione un producto para editar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idOriginal = (String) tableModel.getValueAt(selectedRow, 0);
        String descActual = (String) tableModel.getValueAt(selectedRow, 1);
        String precioActual = (String) tableModel.getValueAt(selectedRow, 2);
        String stockActual = String.valueOf(tableModel.getValueAt(selectedRow, 3));

        JTextField descField = new JTextField(descActual);
        JTextField precioField = new JTextField(precioActual);
        JTextField stockField = new JTextField(stockActual);

        JPanel panelDialogo = new JPanel(new GridLayout(0, 2, 5, 5));
        panelDialogo.add(new JLabel("ID Producto:"));
        panelDialogo.add(new JLabel(idOriginal));
        panelDialogo.add(new JLabel("Descripción:"));
        panelDialogo.add(descField);
        panelDialogo.add(new JLabel("Precio:"));
        panelDialogo.add(precioField);
        panelDialogo.add(new JLabel("Stock:"));
        panelDialogo.add(stockField);

        int result = JOptionPane.showConfirmDialog(this, panelDialogo, "Editar Producto", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                controller.modificarProducto(idOriginal, descField.getText(), precioField.getText(), stockField.getText());
                loadProductos();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al modificar producto: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void onEliminarProducto() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, seleccione un producto para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String idProducto = (String) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de que desea eliminar este producto?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.eliminarProducto(idProducto);
                loadProductos();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}


