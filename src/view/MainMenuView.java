
package view;

import javax.swing.*;
import java.awt.*;

public class MainMenuView extends JFrame {

    public MainMenuView() {
        setTitle("Menú Principal");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(25, 25, 112));

        JLabel titleLabel = new JLabel("Menú Principal", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 30));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(100, 40, 300, 40);
        panel.add(titleLabel);

        // --- botones del menú ---
        JButton btnClientes = new JButton("Gestionar Clientes");
        btnClientes.setBounds(125, 120, 250, 45);
        btnClientes.setBackground(new Color(255, 215, 0));

        JButton btnProductos = new JButton("Gestionar Productos");
        btnProductos.setBounds(125, 180, 250, 45);
        btnProductos.setBackground(new Color(255, 215, 0));

        JButton btnFactura = new JButton("Crear Nueva Factura");
        btnFactura.setBounds(125, 240, 250, 45);
        btnFactura.setBackground(new Color(255, 215, 0));

        JButton btnSalir = new JButton("Salir");
        btnSalir.setBounds(125, 320, 250, 45);
        btnSalir.setBackground(Color.DARK_GRAY);
        btnSalir.setForeground(Color.WHITE);

        panel.add(btnClientes);
        panel.add(btnProductos);
        panel.add(btnFactura);
        panel.add(btnSalir);

        // *acciones de los botones*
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

        add(panel);
    }
}
