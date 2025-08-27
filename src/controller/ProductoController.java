
package controller;

import data.ConexionDB;
import model.Producto;
import java.util.List;

public class ProductoController {

    private final ConexionDB db = ConexionDB.getInstance();

    // el constructor ahora queda vacío
    public ProductoController() {
    }

    public List<Producto> getProductos() throws Exception {
        return db.obtenerTodosLosProductos();
    }

    public Producto buscarProductoPorId(String id) throws Exception {
        return db.obtenerProductoPorId(id);
    }

    public void agregarProducto(String id, String descripcion, String precioStr, String stockStr) throws Exception {
        if (id == null || id.trim().isEmpty() || descripcion == null || descripcion.trim().isEmpty()) {
            throw new Exception("El ID y la descripción son obligatorios.");
        }
        if (buscarProductoPorId(id.trim()) != null) {
            throw new Exception("Ya existe un producto con ese ID.");
        }

        double precio;
        int stock;
        try {
            precio = Double.parseDouble(precioStr);
            stock = Integer.parseInt(stockStr);
        } catch (NumberFormatException e) {
            throw new Exception("El precio y el stock deben ser números válidos.");
        }

        if (precio < 0 || stock < 0) {
            throw new Exception("El precio y el stock no pueden ser negativos.");
        }

        Producto nuevoProducto = new Producto(id.trim(), descripcion.trim(), precio, stock);
        
        db.insertarProducto(nuevoProducto);
    }

    public void modificarProducto(String idOriginal, String nuevaDescripcion, String nuevoPrecioStr, String nuevoStockStr) throws Exception {
        Producto productoAModificar = buscarProductoPorId(idOriginal);
        if (productoAModificar == null) {
            throw new Exception("No se encontró el producto que se desea modificar.");
        }

        if (nuevaDescripcion == null || nuevaDescripcion.trim().isEmpty()) {
            throw new Exception("La descripción no puede quedar vacía.");
        }
        
        double nuevoPrecio;
        int nuevoStock;
        try {
            nuevoPrecio = Double.parseDouble(nuevoPrecioStr);
            nuevoStock = Integer.parseInt(nuevoStockStr);
        } catch (NumberFormatException e) {
            throw new Exception("El precio y el stock deben ser números válidos.");
        }

        if (nuevoPrecio < 0 || nuevoStock < 0) {
            throw new Exception("El precio y el stock no pueden ser negativos.");
        }

        productoAModificar.setDescripcion(nuevaDescripcion.trim());
        productoAModificar.setPrecio(nuevoPrecio);
        productoAModificar.setCantidadEnStock(nuevoStock);

        db.actualizarProducto(productoAModificar);
    }

    public void eliminarProducto(String id) throws Exception {
        Producto productoAEliminar = buscarProductoPorId(id);
        if (productoAEliminar == null) {
            throw new Exception("No se encontró el producto que se desea eliminar.");
        }
        
        db.eliminarProducto(id);
    
    }
    
    public void actualizarStock(String idProducto, int nuevoStock) throws Exception {
        db.actualizarStockProducto(idProducto, nuevoStock);
    
    }
}

