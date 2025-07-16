
package model;

import java.io.Serializable;

public class Usuario implements Serializable {
    private final String username;
    private final String password;

    public Usuario(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // verificación de inicio de sesión simple
    public boolean login(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }
}
