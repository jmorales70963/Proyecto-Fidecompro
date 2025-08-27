
package view;

import client.ServidorConnector;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class NuevaFacturaView extends JFrame {

    private final DefaultTableModel tableModel;
    private final JLabel totalLabel;
    private double totalFactura = 0.0;
    
    // variables para guardar los objetos encontrados
    private String clienteSeleccionadoId = null;
    private String productoSeleccionadoId = null;
    private double productoSeleccionadoPrecio = 0.0;
    private String productoSeleccionadoNombre = "";


    public NuevaFacturaView() {
        setTitle("Nueva Factura");
        setSize(800, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // --- el diseño de la interfaz se mantiene igual ---
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(new Color(240, 240, 240));
        add(mainPanel);

        JLabel titleLabel = new JLabel("Nueva Factura");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBounds(300, 10, 200, 30);
        mainPanel.add(titleLabel);

        JPanel dataPanel = new JPanel();
        dataPanel.setLayout(null);
        dataPanel.setBounds(20, 60, 740, 150);
        dataPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY), "Selección de Datos",
            TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
            new Font("Arial", Font.BOLD, 14), Color.BLACK));
        mainPanel.add(dataPanel);
        
        JLabel clienteLabel = new JLabel("ID Cliente:");
        clienteLabel.setBounds(20, 30, 100, 30);
        dataPanel.add(clienteLabel);

        JTextField clienteField = new JTextField();
        clienteField.setBounds(120, 30, 200, 30);
        dataPanel.add(clienteField);
        
        JButton buscarClienteBtn = new JButton("Buscar");
        buscarClienteBtn.setBounds(330, 30, 100, 30);
        dataPanel.add(buscarClienteBtn);
        
        // etiqueta para mostrar el nombre del cliente encontrado
        JLabel nombreClienteLabel = new JLabel("Cliente no encontrado.");
        nombreClienteLabel.setBounds(440, 30, 280, 30);
        dataPanel.add(nombreClienteLabel);

        JLabel productoLabel = new JLabel("ID Producto:");
        productoLabel.setBounds(20, 80, 100, 30);
        dataPanel.add(productoLabel);

        JTextField productoField = new JTextField();
        productoField.setBounds(120, 80, 200, 30);
        dataPanel.add(productoField);

        JButton buscarProductoBtn = new JButton("Buscar");
        buscarProductoBtn.setBounds(330, 80, 100, 30);
        dataPanel.add(buscarProductoBtn);

        JLabel cantidadLabel = new JLabel("Cantidad:");
        cantidadLabel.setBounds(450, 80, 70, 30);
        dataPanel.add(cantidadLabel);

        JTextField cantidadField = new JTextField("1");
        cantidadField.setBounds(520, 80, 80, 30);
        dataPanel.add(cantidadField);

        JButton agregarBtn = new JButton("Agregar");
        agregarBtn.setBounds(620, 80, 100, 30);
        dataPanel.add(agregarBtn);

        String[] columnNames = {"ID", "Producto", "Cantidad", "Precio Unitario", "Subtotal"};
        tableModel = new DefaultTableModel(columnNames, 0);
        JTable detalleTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(detalleTable);
        scrollPane.setBounds(20, 230, 740, 300);
        mainPanel.add(scrollPane);

        totalLabel = new JLabel("TOTAL: $0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 20));
        totalLabel.setForeground(new Color(0, 128, 0));
        totalLabel.setBounds(580, 540, 200, 30);
        mainPanel.add(totalLabel);

        JButton guardarBtn = new JButton("Guardar Factura");
        guardarBtn.setBounds(20, 590, 200, 40);
        mainPanel.add(guardarBtn);

        JButton generarBtn = new JButton("Generar Archivo (.txt)");
        generarBtn.setBounds(240, 590, 200, 40);
        mainPanel.add(generarBtn);
        
        // --- lógica de los botones ---

        buscarClienteBtn.addActionListener(e -> {
            String idCliente = clienteField.getText();
            if (idCliente.isEmpty()) return;
            try {
                String peticion = "BUSCAR_CLIENTE;" + idCliente;
                String respuesta = ServidorConnector.getInstance().enviarPeticion(peticion);
                if (respuesta.startsWith("OK:")) {
                    String[] datos = respuesta.substring(3).split(";");
                    clienteSeleccionadoId = idCliente;
                    nombreClienteLabel.setText(datos[0]); // muestra el nombre del cliente
                } else {
                    clienteSeleccionadoId = null;
                    nombreClienteLabel.setText("Cliente no encontrado.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error de conexión: " + ex.getMessage());
            }
        });

        buscarProductoBtn.addActionListener(e -> {
            String idProducto = productoField.getText();
            if (idProducto.isEmpty()) return;
            try {
                String peticion = "BUSCAR_PRODUCTO;" + idProducto;
                String respuesta = ServidorConnector.getInstance().enviarPeticion(peticion);
                if (respuesta.startsWith("OK:")) {
                    String[] datos = respuesta.substring(3).split(";");
                    productoSeleccionadoId = idProducto;
                    productoSeleccionadoNombre = datos[0];
                    productoSeleccionadoPrecio = Double.parseDouble(datos[1]);
                    // coloca el nombre del producto en el campo para que el usuario lo vea
                    productoField.setText(productoSeleccionadoNombre);
                } else {
                    productoSeleccionadoId = null;
                    JOptionPane.showMessageDialog(this, "Producto no encontrado.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error de conexión: " + ex.getMessage());
            }
        });

        agregarBtn.addActionListener(e -> {
            if (productoSeleccionadoId == null) {
                JOptionPane.showMessageDialog(this, "Debe buscar y seleccionar un producto primero.");
                return;
            }
            try {
                int cantidad = Integer.parseInt(cantidadField.getText());
                if (cantidad <= 0) {
                    JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor a cero.");
                    return;
                }
                double subtotal = productoSeleccionadoPrecio * cantidad;
                
                // agregamos la fila a la tabla
                tableModel.addRow(new Object[]{
                    productoSeleccionadoId,
                    productoSeleccionadoNombre,
                    cantidad,
                    String.format("%.2f", productoSeleccionadoPrecio),
                    String.format("%.2f", subtotal)
                });
                
                actualizarTotal();
                
                // limpiamos los campos para el siguiente producto
                productoField.setText("");
                cantidadField.setText("1");
                productoSeleccionadoId = null;

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "La cantidad debe ser un número válido.");
            }
        });
        
        guardarBtn.addActionListener(e -> {
            if (clienteSeleccionadoId == null) {
                JOptionPane.showMessageDialog(this, "Debe seleccionar un cliente para la factura.");
                return;
            }
            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Debe agregar al menos un producto a la factura.");
                return;
            }

            try {
                // se construye la parte del detalle de la petición
                List<String> lineasDetalle = new ArrayList<>();
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    String idProd = tableModel.getValueAt(i, 0).toString();
                    String cant = tableModel.getValueAt(i, 2).toString();
                    lineasDetalle.add(idProd + "," + cant);
                }
                String detalleString = String.join("|", lineasDetalle);
                
                String peticion = "GUARDAR_FACTURA;" + clienteSeleccionadoId + ";" + detalleString;
                
                String respuesta = ServidorConnector.getInstance().enviarPeticion(peticion);
                
                if (respuesta.startsWith("OK:")) {
                    JOptionPane.showMessageDialog(this, "Factura guardada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    this.dispose(); // cierra la ventana al guardar
                } else {
                    JOptionPane.showMessageDialog(this, respuesta, "Error al Guardar", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error de conexión: " + ex.getMessage());
            }
        });
        
        generarBtn.addActionListener(e -> {
            generarArchivoTxt();
        });
    }

    private void actualizarTotal() {
        totalFactura = 0.0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            totalFactura += Double.parseDouble(tableModel.getValueAt(i, 4).toString().replace(",", "."));
        }
        totalLabel.setText(String.format("TOTAL: $%.2f", totalFactura));
    }
    
    private void generarArchivoTxt() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay productos en la factura para generar un archivo.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nombreArchivo = "Factura_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".txt";

        try (PrintWriter writer = new PrintWriter(new FileWriter(nombreArchivo))) {
            writer.println("======= FACTURA FIDECOMPRO =======");
            writer.println("Fecha: " + new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()));
            writer.println("Cliente ID: " + (clienteSeleccionadoId != null ? clienteSeleccionadoId : "N/A"));
            writer.println("------------------------------------");
            writer.println(String.format("%-10s %-25s %-10s %-15s %-15s", "ID", "Producto", "Cant.", "Precio Uni.", "Subtotal"));
            writer.println("------------------------------------");

            for (int i = 0; i < tableModel.getRowCount(); i++) {
                writer.println(String.format("%-10s %-25s %-10s %-15s %-15s",
                        tableModel.getValueAt(i, 0),
                        tableModel.getValueAt(i, 1),
                        tableModel.getValueAt(i, 2),
                        "$" + tableModel.getValueAt(i, 3),
                        "$" + tableModel.getValueAt(i, 4)
                ));
            }

            writer.println("------------------------------------");
            writer.println(String.format("TOTAL: $%.2f", totalFactura));
            writer.println("====================================");
            
            JOptionPane.showMessageDialog(this, "Archivo '" + nombreArchivo + "' generado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al generar el archivo: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
