
package servidor;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {

    private static final int PUERTO = 12345; // puedes usar el puerto que prefieras

    public static void main(String[] args) {
        // usamos try-with-resources para asegurar que el serversocket se cierre
        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
            System.out.println("Servidor Fidecompro iniciado, escuchando en el puerto " + PUERTO);

            // bucle infinito para aceptar clientes de forma continua
            while (true) {
                Socket socketCliente = serverSocket.accept();
                System.out.println("Nuevo cliente conectado desde: " + socketCliente.getInetAddress().getHostAddress());

                // por cada cliente, creamos y ejecutamos un nuevo hilo manejador
                Thread manejador = new Thread(new ManejadorCliente(socketCliente));
                manejador.start();
            }
        } catch (IOException e) {
            System.err.println("Error grave en el servidor: " + e.getMessage());
        }
    }
}