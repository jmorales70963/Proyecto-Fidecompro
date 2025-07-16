
package main;

import view.LoginView;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // crea y muestra la primera ventana de la aplicación, que es el login.
            LoginView login = new LoginView();
            login.setVisible(true);
        });
    }
}
