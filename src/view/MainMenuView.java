
package view;

import javax.swing.*;
import java.awt.*;

public class MainMenuView extends JFrame {

    public MainMenuView() {
        setTitle("Menú Principal");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(45, 45, 45));
        add(panel);

        JLabel titleLabel = new JLabel("Menú Principal");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 30));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBounds(0, 40, 500, 40);
        panel.add(titleLabel);

        JButton btnClientes = new JButton("Gestionar Clientes");
        btnClientes.setBounds(100, 120, 300, 60);
        panel.add(btnClientes);

        JButton btnProductos = new JButton("Gestionar Productos");
        btnProductos.setBounds(100, 200, 300, 60);
        panel.add(btnProductos);

        JButton btnFactura = new JButton("Crear Nueva Factura");
        btnFactura.setBounds(100, 280, 300, 60);
        panel.add(btnFactura);

        JButton btnSalir = new JButton("Salir");
        btnSalir.setBounds(100, 400, 300, 50);
        btnSalir.setBackground(Color.DARK_GRAY);
        btnSalir.setForeground(Color.WHITE);
        panel.add(btnSalir);

        // --- acciones de los botones ---
        btnClientes.addActionListener(e -> {
            new GestionClientesView().setVisible(true);
        });

        btnProductos.addActionListener(e -> {
            new GestionProductosView().setVisible(true);
        });

        btnFactura.addActionListener(e -> {
            new NuevaFacturaView().setVisible(true);
        });

        btnSalir.addActionListener(e -> {
            System.exit(0);
        });
    }
}
