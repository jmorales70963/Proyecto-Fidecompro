
package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class NuevaFacturaView extends JFrame {

    public NuevaFacturaView() {
        setTitle("Nueva Factura");
        setSize(850, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(new Color(25, 25, 112));

        JLabel titleLabel = new JLabel("Nueva Factura", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(275, 20, 300, 40);
        mainPanel.add(titleLabel);

        // *sección de selección de datos*
        JPanel dataPanel = new JPanel(null);
        dataPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.WHITE), "Selección de Datos", 0, 0,
            new Font("Arial", Font.BOLD, 14), Color.WHITE));
        dataPanel.setBounds(30, 80, 770, 150);
        dataPanel.setOpaque(false);
        mainPanel.add(dataPanel);
        
        JLabel clienteLabel = new JLabel("Cliente:");
        clienteLabel.setForeground(Color.WHITE);
        clienteLabel.setBounds(30, 40, 100, 25);
        dataPanel.add(clienteLabel);

        JTextField clienteField = new JTextField();
        clienteField.setBounds(100, 40, 500, 25);
        dataPanel.add(clienteField);

        JButton buscarClienteBtn = new JButton("Buscar");
        buscarClienteBtn.setBounds(620, 40, 120, 25);
        dataPanel.add(buscarClienteBtn);
        
        JLabel productoLabel = new JLabel("Producto:");
        productoLabel.setForeground(Color.WHITE);
        productoLabel.setBounds(30, 90, 100, 25);
        dataPanel.add(productoLabel);

        JTextField productoField = new JTextField();
        productoField.setBounds(100, 90, 350, 25);
        dataPanel.add(productoField);

        JButton buscarProductoBtn = new JButton("Buscar");
        buscarProductoBtn.setBounds(470, 90, 100, 25);
        dataPanel.add(buscarProductoBtn);
        
        JLabel cantidadLabel = new JLabel("Cantidad:");
        cantidadLabel.setForeground(Color.WHITE);
        cantidadLabel.setBounds(580, 90, 70, 25);
        dataPanel.add(cantidadLabel);
        
        JTextField cantidadField = new JTextField();
        cantidadField.setBounds(650, 90, 50, 25);
        dataPanel.add(cantidadField);

        JButton agregarBtn = new JButton("Agregar");
        agregarBtn.setBounds(710, 90, 90, 25);
        agregarBtn.setBackground(new Color(0, 150, 0));
        agregarBtn.setForeground(Color.WHITE);
        dataPanel.add(agregarBtn);

        // *sección de detalle de factura*
        String[] columnNames = {"Producto", "Cantidad", "Precio Unitario", "Subtotal"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        JTable detalleTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(detalleTable);
        scrollPane.setBounds(30, 250, 770, 250);
        mainPanel.add(scrollPane);
        
        JLabel totalLabel = new JLabel("TOTAL: $0.00", SwingConstants.RIGHT);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 24));
        totalLabel.setForeground(Color.GREEN);
        totalLabel.setBounds(500, 520, 300, 30);
        mainPanel.add(totalLabel);
        
        // *botones finales*
        JButton guardarBtn = new JButton("Guardar Factura");
        guardarBtn.setBounds(250, 580, 180, 40);
        guardarBtn.setBackground(new Color(255, 215, 0));
        
        JButton generarBtn = new JButton("Generar Archivo (.txt)");
        generarBtn.setBounds(450, 580, 180, 40);
        generarBtn.setBackground(new Color(255, 215, 0));
        
        mainPanel.add(guardarBtn);
        mainPanel.add(generarBtn);
        
        // funcionalidad para implementar luego
        agregarBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Lógica para agregar producto a la factura pendiente.");
        });

        add(mainPanel);
    }
}
