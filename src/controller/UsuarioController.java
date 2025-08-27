
package controller;

import data.ConexionDB;

public class UsuarioController {

    // el controlador ahora obtiene la instancia única de la conexión
    private final ConexionDB db = ConexionDB.getInstance();

    /**
     * Verifica las credenciales delegando la consulta a la capa de datos.
     * @param username El nombre de usuario a verificar.
     * @param password La contraseña a verificar.
     * @return true si las credenciales son válidas, false en caso contrario.
     * @throws Exception Si ocurre un error de base de datos.
     */
    public boolean verificarCredenciales(String username, String password) throws Exception {
        // la lógica sql ya no está aquí, ahora está centralizada en conexiondb
        return db.verificarCredenciales(username, password);
    }
}