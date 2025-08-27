
package view;

import client.ServidorConnector; // importamos nuestro nuevo conector
import javax.swing.*;
import java.awt.*;

public class LoginView extends JFrame {

    public LoginView() {
        setTitle("Fidecompro - Iniciar Sesión");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(45, 45, 45));
        add(panel);

        // el diseño de la interfaz se mantiene igual al que ya tenías
        JLabel titleLabel = new JLabel("Fidecompro");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBounds(0, 40, 400, 40);
        panel.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Iniciar Sesión");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitleLabel.setForeground(Color.LIGHT_GRAY);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        subtitleLabel.setBounds(0, 90, 400, 30);
        panel.add(subtitleLabel);

        JTextField userField = new JTextField();
        userField.setBounds(50, 150, 300, 40);
        userField.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(userField);

        JPasswordField passField = new JPasswordField();
        passField.setBounds(50, 210, 300, 40);
        passField.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(passField);

        JButton loginButton = new JButton("Ingresar");
        loginButton.setBounds(50, 280, 300, 50);
        loginButton.setBackground(Color.WHITE);
        loginButton.setForeground(Color.BLACK);
        panel.add(loginButton);

        // --- nueva lógica de la acción ---
        loginButton.addActionListener(e -> {
            String user = userField.getText();
            String pass = new String(passField.getPassword());

            try {
                // construimos la petición según el protocolo que definimos
                String peticion = "VERIFICAR_USUARIO;" + user + ";" + pass;
                
                // enviamos la petición usando nuestro conector y recibimos la respuesta
                String respuesta = ServidorConnector.getInstance().enviarPeticion(peticion);

                if (respuesta != null && respuesta.startsWith("OK")) {
                    MainMenuView menu = new MainMenuView();
                    menu.setVisible(true);
                    this.dispose(); // cierra la ventana de login
                } else {
                    // si hay un error, mostramos el mensaje que nos envió el servidor
                    String mensajeError = respuesta != null ? respuesta.substring(respuesta.indexOf(":") + 1) : "Respuesta nula del servidor.";
                    JOptionPane.showMessageDialog(this, mensajeError, "Error de Autenticación", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error de conexión con el servidor: " + ex.getMessage(), "Error Crítico", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public static void main(String[] args) {
        // es importante intentar conectar con el servidor ANTES de mostrar la ventana
        try {
            ServidorConnector.getInstance().conectar();
        } catch (Exception e) {
            // si el servidor no está corriendo, mostramos un error y cerramos
            JOptionPane.showMessageDialog(null, "No se pudo conectar con el servidor. Asegúrese de que esté en ejecución.", "Error de Conexión", JOptionPane.ERROR_MESSAGE);
            System.exit(1); // termina la aplicación
        }
        
        // si la conexión es exitosa, mostramos la ventana de login
        SwingUtilities.invokeLater(() -> {
            new LoginView().setVisible(true);
        });
    }
}
