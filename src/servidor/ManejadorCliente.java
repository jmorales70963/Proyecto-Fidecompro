
package servidor;

import controller.ClienteController;
import controller.FacturaController;
import controller.ProductoController;
import controller.UsuarioController;
import model.Cliente;
import model.Producto;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ManejadorCliente implements Runnable {

    private final Socket socketCliente;
    private final ClienteController clienteController;
    private final ProductoController productoController;
    private final UsuarioController usuarioController;
    private final FacturaController facturaController;

    public ManejadorCliente(Socket socket) {
        this.socketCliente = socket;
        this.clienteController = new ClienteController();
        this.productoController = new ProductoController();
        this.usuarioController = new UsuarioController();
        this.facturaController = new FacturaController();
    }

    @Override
    public void run() {
        try (
             BufferedReader entrada = new BufferedReader(new InputStreamReader(socketCliente.getInputStream()));
             PrintWriter salida = new PrintWriter(socketCliente.getOutputStream(), true)
        ) {
            String peticionCliente;
            while ((peticionCliente = entrada.readLine()) != null) {
                System.out.println("Recibido del cliente: " + peticionCliente);
                String respuesta = procesarPeticion(peticionCliente);
                salida.println(respuesta);
            }
        } catch (IOException e) {
            System.err.println("Error de comunicación con el cliente: " + e.getMessage());
        } finally {
            System.out.println("Cliente desconectado: " + socketCliente.getInetAddress().getHostAddress());
        }
    }

    private String procesarPeticion(String peticion) {
        String[] partes = peticion.split(";", -1);
        String comando = partes[0];

        try {
            switch (comando) {
                case "VERIFICAR_USUARIO":
                    boolean esValido = usuarioController.verificarCredenciales(partes[1], partes[2]);
                    return esValido ? "OK:Autenticación exitosa." : "ERROR:Usuario o contraseña incorrectos.";

                case "LISTAR_PRODUCTOS":
                    List<Producto> productos = productoController.getProductos();
                    System.out.println("[ManejadorCliente] Productos recibidos del controlador: " + productos.size());
                    return "OK:" + productos.stream()
                            .map(p -> p.getId() + ";" + p.getDescripcion() + ";" + p.getPrecio() + ";" + p.getCantidadEnStock())
                            .collect(Collectors.joining("|"));

                case "AGREGAR_PRODUCTO":
                    productoController.agregarProducto(partes[1], partes[2], partes[3], partes[4]);
                    return "OK:Producto agregado exitosamente.";

                case "BUSCAR_PRODUCTO":
                    Producto p = productoController.buscarProductoPorId(partes[1]);
                    return (p != null) ? "OK:" + p.getDescripcion() + ";" + p.getPrecio() + ";" + p.getCantidadEnStock() : "ERROR:Producto no encontrado.";
                
                case "MODIFICAR_PRODUCTO":
                    productoController.modificarProducto(partes[1], partes[2], partes[3], partes[4]);
                    return "OK:Producto modificado exitosamente.";

                case "ELIMINAR_PRODUCTO":
                    productoController.eliminarProducto(partes[1]);
                    return "OK:Producto eliminado exitosamente.";
                
                case "LISTAR_CLIENTES":
                    List<Cliente> clientes = clienteController.getClientes();
                    System.out.println("[ManejadorCliente] Clientes recibidos del controlador: " + clientes.size());
                    return "OK:" + clientes.stream()
                            .map(c -> c.getId() + ";" + c.getNombreCompleto() + ";" + c.getTelefono() + ";" + c.getDireccion())
                            .collect(Collectors.joining("|"));

                case "AGREGAR_CLIENTE":
                    clienteController.agregarCliente(partes[1], partes[2], partes[3], partes[4]);
                    return "OK:Cliente agregado exitosamente.";

                case "BUSCAR_CLIENTE":
                    Cliente c = clienteController.buscarClientePorId(partes[1]);
                    return (c != null) ? "OK:" + c.getNombreCompleto() + ";" + c.getTelefono() + ";" + c.getDireccion() : "ERROR:Cliente no encontrado.";
                
                case "MODIFICAR_CLIENTE":
                    clienteController.modificarCliente(partes[1], partes[2], partes[3], partes[4]);
                    return "OK:Cliente modificado exitosamente.";

                case "ELIMINAR_CLIENTE":
                    clienteController.eliminarCliente(partes[1]);
                    return "OK:Cliente eliminado exitosamente.";

                case "GUARDAR_FACTURA":
                    String idCliente = partes[1];
                    List<String> lineasDetalle = Arrays.asList(partes[2].split("\\|"));
                    facturaController.crearYGuardarFactura(idCliente, lineasDetalle);
                    return "OK:Factura guardada exitosamente.";

                default:
                    return "ERROR:Comando no reconocido.";
            }
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }
}