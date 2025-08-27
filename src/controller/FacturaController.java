
package controller;

import data.ConexionDB;
import model.Cliente;
import model.DetalleFactura;
import model.Factura;
import model.Producto;
import java.util.List;

public class FacturaController {

    private final ConexionDB db = ConexionDB.getInstance();
    private final ClienteController clienteController = new ClienteController();
    private final ProductoController productoController = new ProductoController();

    public void crearYGuardarFactura(String idCliente, List<String> lineasDetalle) throws Exception {
        Cliente cliente = clienteController.buscarClientePorId(idCliente);
        if (cliente == null) {
            throw new Exception("El cliente con ID " + idCliente + " no existe.");
        }

        if (lineasDetalle == null || lineasDetalle.isEmpty()) {
            throw new Exception("La factura debe tener al menos un producto.");
        }

        Factura nuevaFactura = new Factura(cliente);

        for (String linea : lineasDetalle) {
            String[] partes = linea.split(",");
            if (partes.length != 2) continue; // ignora líneas malformadas
            
            String idProducto = partes[0];
            int cantidad = Integer.parseInt(partes[1]);

            Producto producto = productoController.buscarProductoPorId(idProducto);
            if (producto == null) {
                throw new Exception("El producto con ID " + idProducto + " no existe.");
            }

            if (producto.getCantidadEnStock() < cantidad) {
                throw new Exception("No hay stock suficiente para el producto: " + producto.getDescripcion() + ". Stock actual: " + producto.getCantidadEnStock());
            }

            nuevaFactura.agregarLinea(producto, cantidad);
        }

        db.guardarFactura(nuevaFactura);

        for (DetalleFactura detalle : nuevaFactura.getLineasDeDetalle()) {
            Producto productoVendido = detalle.getProducto();
            int nuevaCantidad = productoVendido.getCantidadEnStock() - detalle.getCantidad();
            productoController.actualizarStock(productoVendido.getId(), nuevaCantidad);
        }
    }
}
