
package view;

import javax.swing.*;
import java.awt.*;

public class LoginView extends JFrame {

    public LoginView() {
        setTitle("Fidecompro - Iniciar Sesión");
        setSize(500, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(25, 25, 112));

        JLabel titleLabel = new JLabel("Fidecompro", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(100, 30, 300, 40);
        panel.add(titleLabel);
        
        JLabel subtitleLabel = new JLabel("Iniciar Sesión", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitleLabel.setForeground(Color.LIGHT_GRAY);
        subtitleLabel.setBounds(150, 80, 200, 30);
        panel.add(subtitleLabel);

        JTextField userField = new JTextField("Usuario");
        userField.setBounds(125, 140, 250, 35);
        userField.setHorizontalAlignment(JTextField.CENTER);
        panel.add(userField);

        JPasswordField passField = new JPasswordField("Contraseña");
        passField.setBounds(125, 185, 250, 35);
        passField.setHorizontalAlignment(JTextField.CENTER);
        panel.add(passField);

        JButton loginButton = new JButton("Ingresar");
        loginButton.setBounds(175, 240, 150, 40);
        loginButton.setBackground(new Color(255, 215, 0));
        loginButton.setForeground(Color.BLACK);
        panel.add(loginButton);

        // --- acción del botón ---
        loginButton.addActionListener(e -> {
            // para este avance, usaremos un usuario fijo
            String user = userField.getText();
            String pass = new String(passField.getPassword());

            if (user.equals("vendedor") && pass.equals("123")) {
                // si es correcto, abre el menú principal
                MainMenuView menu = new MainMenuView();
                menu.setVisible(true);
                this.dispose(); // cierra la ventana de login
            } else {
                JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.", "Error de Autenticación", JOptionPane.ERROR_MESSAGE);
            }
        });

        add(panel);
    }
}
