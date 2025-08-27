
package model;

import java.io.Serializable;

// esta clase no necesita heredar de basemodel si solo se usa para login
public class Usuario implements Serializable {

    private final String username;
    private final String password;

    public Usuario(String username, String password) {
        this.username = username;
        this.password = password;
    }
    
    // la lógica de login puede estar aquí para simplificar
    public boolean login(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }
}
