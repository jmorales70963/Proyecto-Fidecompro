
package controller;

import data.ConexionDB;
import model.Cliente;
import java.util.List;

public class ClienteController {
    
    private final ConexionDB db = ConexionDB.getInstance();
    
    public ClienteController() {
    }

    public List<Cliente> getClientes() throws Exception {
        return db.obtenerTodosLosClientes();
    }

    public Cliente buscarClientePorId(String id) throws Exception {
        return db.obtenerClientePorId(id);
    }

    public void agregarCliente(String id, String nombre, String telefono, String direccion) throws Exception {
        if (id == null || id.trim().isEmpty() || nombre == null || nombre.trim().isEmpty()) {
            throw new Exception("El ID y el nombre son obligatorios.");
        }
        if (buscarClientePorId(id.trim()) != null) {
            throw new Exception("Ya existe un cliente con ese ID.");
        }

        Cliente nuevoCliente = new Cliente(id.trim(), nombre.trim(), telefono.trim(), direccion.trim());
        
        db.insertarCliente(nuevoCliente);
    }

    public void modificarCliente(String idOriginal, String nuevoNombre, String nuevoTelefono, String nuevaDireccion) throws Exception {
        Cliente clienteAModificar = buscarClientePorId(idOriginal);
        if (clienteAModificar == null) {
            throw new Exception("No se encontró el cliente a modificar.");
        }

        if (nuevoNombre == null || nuevoNombre.trim().isEmpty()) {
            throw new Exception("El nombre no puede quedar vacío.");
        }

        clienteAModificar.setNombreCompleto(nuevoNombre.trim());
        clienteAModificar.setTelefono(nuevoTelefono.trim());
        clienteAModificar.setDireccion(nuevaDireccion.trim());
        
        db.actualizarCliente(clienteAModificar);
    }

    public void eliminarCliente(String id) throws Exception {
        Cliente clienteAEliminar = buscarClientePorId(id);
        if (clienteAEliminar == null) {
            throw new Exception("No se encontró el cliente a eliminar.");
        }
        
        db.eliminarCliente(id);
    }
}
