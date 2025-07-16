
package controller;

import data.DataManager;
import model.Cliente;
import java.util.ArrayList;
import java.util.List;

public class ClienteController {
    private final DataManager<Cliente> dataManager;
    private final List<Cliente> clientes;

    public ClienteController() {
        this.dataManager = new DataManager<>("clientes.dat");
        this.clientes = dataManager.load();
    }

    public List<Cliente> getClientes() {
        return new ArrayList<>(clientes);
    }

    public void agregarCliente(String id, String nombre, String telefono, String direccion) throws Exception {
        if (id == null || id.trim().isEmpty() || nombre == null || nombre.trim().isEmpty()) {
            throw new Exception("El ID y el nombre son obligatorios.");
        }
        if (buscarClientePorId(id) != null) {
            throw new Exception("Ya existe un cliente con ese ID.");
        }
        Cliente nuevoCliente = new Cliente(id, nombre, telefono, direccion);
        clientes.add(nuevoCliente);
        dataManager.save(clientes);
    }

    public void modificarCliente(String idOriginal, String nuevoNombre, String nuevoTelefono, String nuevaDireccion) throws Exception {
        Cliente clienteAModificar = buscarClientePorId(idOriginal);
        if (clienteAModificar == null) {
            throw new Exception("No se encontró el cliente a modificar.");
        }
        if (nuevoNombre == null || nuevoNombre.trim().isEmpty()) {
            throw new Exception("El nombre no puede quedar vacío.");
        }
        clienteAModificar.setNombreCompleto(nuevoNombre);
        clienteAModificar.setTelefono(nuevoTelefono);
        clienteAModificar.setDireccion(nuevaDireccion);
        dataManager.save(clientes);
    }

    public void eliminarCliente(String id) throws Exception {
        Cliente clienteAEliminar = buscarClientePorId(id);
        if (clienteAEliminar == null) {
            throw new Exception("No se encontró el cliente a eliminar.");
        }
        clientes.remove(clienteAEliminar);
        dataManager.save(clientes);
    }

    private Cliente buscarClientePorId(String id) {
        for (Cliente cliente : clientes) {
            if (cliente.getId().equalsIgnoreCase(id)) {
                return cliente;
            }
        }
        return null;
    }
}
