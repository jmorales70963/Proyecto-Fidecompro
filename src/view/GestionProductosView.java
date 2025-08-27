
package view;

import client.ServidorConnector; // usamos el conector
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class GestionProductosView extends JFrame {

    private final DefaultTableModel tableModel;
    private final JTable table;

    public GestionProductosView() {
        // ya no creamos una instancia del controlador aquí
        setTitle("Gestión de Productos");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // --- El resto del diseño de la interfaz se mantiene igual ---
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(60, 63, 65));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel titleLabel = new JLabel("Gestión de Productos", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        String[] columnNames = {"ID Producto", "Descripción", "Precio", "Stock"};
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
        JButton btnNuevo = new JButton("Nuevo Producto");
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
        loadProductos(); // carga los datos iniciales

        btnNuevo.addActionListener(e -> onNuevoProducto());
        btnEditar.addActionListener(e -> onEditarProducto());
        btnEliminar.addActionListener(e -> onEliminarProducto());
    }

    private void loadProductos() {
        tableModel.setRowCount(0); // limpia la tabla
        try {
            String respuesta = ServidorConnector.getInstance().enviarPeticion("LISTAR_PRODUCTOS");
            if (respuesta.startsWith("OK:")) {
                String datos = respuesta.substring(3);
                if (!datos.isEmpty()) {
                    String[] productos = datos.split("\\|");
                    for (String productoData : productos) {
                        String[] info = productoData.split(";");
                        // formateamos el precio para que se vea bien
                        double precio = Double.parseDouble(info[2]);
                        Object[] row = {info[0], info[1], String.format("%.2f", precio), info[3]};
                        tableModel.addRow(row);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, respuesta, "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (HeadlessException | IOException | NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Error de conexión al cargar productos: " + e.getMessage(), "Error de Red", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onNuevoProducto() {
        // la creación del diálogo se mantiene igual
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
                // construimos la petición y la enviamos por el conector
                String peticion = String.join(";", "AGREGAR_PRODUCTO", idField.getText(), descField.getText(), precioField.getText(), stockField.getText());
                String respuesta = ServidorConnector.getInstance().enviarPeticion(peticion);
                if (respuesta.startsWith("OK:")) {
                    loadProductos(); // ¡aquí está la magia! refrescamos la tabla si la respuesta es OK
                } else {
                    JOptionPane.showMessageDialog(this, respuesta, "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (HeadlessException | IOException e) {
                JOptionPane.showMessageDialog(this, "Error de conexión al agregar producto: " + e.getMessage(), "Error de Red", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onEditarProducto() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, seleccione un producto para editar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // la lógica para obtener datos y crear el diálogo es la misma
        String idOriginal = tableModel.getValueAt(selectedRow, 0).toString();
        String descActual = tableModel.getValueAt(selectedRow, 1).toString();
        String precioActual = tableModel.getValueAt(selectedRow, 2).toString().replace(",", "."); // para evitar problemas de formato regional
        String stockActual = tableModel.getValueAt(selectedRow, 3).toString();
        JTextField descField = new JTextField(descActual);
        JTextField precioField = new JTextField(precioActual);
        JTextField stockField = new JTextField(stockActual);
        JPanel panelDialogo = new JPanel(new GridLayout(0, 2, 5, 5));
        panelDialogo.add(new JLabel("Descripción:"));
        panelDialogo.add(descField);
        panelDialogo.add(new JLabel("Precio:"));
        panelDialogo.add(precioField);
        panelDialogo.add(new JLabel("Stock:"));
        panelDialogo.add(stockField);
        int result = JOptionPane.showConfirmDialog(this, panelDialogo, "Editar Producto", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String peticion = String.join(";", "MODIFICAR_PRODUCTO", idOriginal, descField.getText(), precioField.getText(), stockField.getText());
                String respuesta = ServidorConnector.getInstance().enviarPeticion(peticion);
                if (respuesta.startsWith("OK:")) {
                    loadProductos(); // refrescamos la tabla
                } else {
                    JOptionPane.showMessageDialog(this, respuesta, "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (HeadlessException | IOException e) {
                JOptionPane.showMessageDialog(this, "Error de conexión al modificar producto: " + e.getMessage(), "Error de Red", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onEliminarProducto() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, seleccione un producto para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idProducto = tableModel.getValueAt(selectedRow, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de que desea eliminar este producto?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String peticion = "ELIMINAR_PRODUCTO;" + idProducto;
                String respuesta = ServidorConnector.getInstance().enviarPeticion(peticion);
                if (respuesta.startsWith("OK:")) {
                    loadProductos(); // refrescamos la tabla
                } else {
                    JOptionPane.showMessageDialog(this, respuesta, "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (HeadlessException | IOException e) {
                JOptionPane.showMessageDialog(this, "Error de conexión al eliminar: " + e.getMessage(), "Error de Red", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}


