
package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import javax.swing.JOptionPane;

// usamos el patrón singleton para asegurar una única conexión en toda la app
public class ServidorConnector {

    private static ServidorConnector instancia; // la única instancia de la clase

    private Socket socket;
    private PrintWriter salida;
    private BufferedReader entrada;

    private static final String HOST = "localhost";
    private static final int PUERTO = 12345;

    // el constructor es privado para que nadie más pueda crear instancias
    private ServidorConnector() {}

    // método público para obtener la única instancia de esta clase
    public static synchronized ServidorConnector getInstance() {
        if (instancia == null) {
            instancia = new ServidorConnector();
        }
        return instancia;
    }

    public void conectar() throws IOException {
        if (socket == null || socket.isClosed()) {
            socket = new Socket(HOST, PUERTO);
            salida = new PrintWriter(socket.getOutputStream(), true);
            entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            System.out.println("Conectado al servidor en " + HOST + ":" + PUERTO);
        }
    }

    public void desconectar() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
                System.out.println("Desconectado del servidor.");
            }
        } catch (IOException e) {
            System.err.println("Error al desconectar: " + e.getMessage());
        }
    }

    public String enviarPeticion(String peticion) throws IOException {
        if (socket == null || socket.isClosed()) {
            throw new IOException("No hay conexión con el servidor.");
        }
        System.out.println("Enviando -> " + peticion);
        salida.println(peticion); // envía la petición al servidor
        String respuesta = entrada.readLine(); // espera y lee la respuesta del servidor
        System.out.println("Recibido <- " + respuesta);
        return respuesta;
    }
}
