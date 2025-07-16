
package controller;

import data.DataManager;
import model.Producto;
import java.util.ArrayList;
import java.util.List;


public class ProductoController {
    private final DataManager<Producto> dataManager;
    private final List<Producto> productos;

    public ProductoController() {
        this.dataManager = new DataManager<>("productos.dat");
        this.productos = dataManager.load();
    }

    public List<Producto> getProductos() {
        return new ArrayList<>(productos); // devuelve una copia para proteger la lista original
    }

    public void agregarProducto(String id, String descripcion, String precioStr, String stockStr) throws Exception {
        if (id == null || id.trim().isEmpty() || descripcion == null || descripcion.trim().isEmpty()) {
            throw new Exception("El ID y la descripción son obligatorios.");
        }

        if (buscarProductoPorId(id) != null) {
            throw new Exception("Ya existe un producto con ese ID.");
        }

        try {
            double precio = Double.parseDouble(precioStr);
            int stock = Integer.parseInt(stockStr);

            if (precio < 0 || stock < 0) {
                throw new Exception("El precio y el stock no pueden ser negativos.");
            }

            Producto nuevoProducto = new Producto(id, descripcion, precio, stock);
            productos.add(nuevoProducto);
            dataManager.save(productos);

        } catch (NumberFormatException e) {
            throw new Exception("El precio y el stock deben ser números válidos.");
        }
    }
    
    // --- métodos nuevos ---

    /**
     * modifica los datos de un producto existente.el id no se puede modificar, ya que es el identificador único.
     * @param idOriginal
     * @param nuevaDescripcion
     * @param nuevoPrecioStr
     * @param nuevoStockStr
     * @throws java.lang.Exception
     */
    public void modificarProducto(String idOriginal, String nuevaDescripcion, String nuevoPrecioStr, String nuevoStockStr) throws Exception {
        Producto productoAModificar = buscarProductoPorId(idOriginal);
        
        if (productoAModificar == null) {
            throw new Exception("No se encontró el producto que se desea modificar.");
        }
        
        if (nuevaDescripcion == null || nuevaDescripcion.trim().isEmpty()) {
            throw new Exception("La descripción no puede quedar vacía.");
        }

        try {
            double nuevoPrecio = Double.parseDouble(nuevoPrecioStr);
            int nuevoStock = Integer.parseInt(nuevoStockStr);

            if (nuevoPrecio < 0 || nuevoStock < 0) {
                throw new Exception("El precio y el stock no pueden ser negativos.");
            }
            
            // actualiza los datos del objeto encontrado
            productoAModificar.setDescripcion(nuevaDescripcion);
            productoAModificar.setPrecio(nuevoPrecio);
            productoAModificar.setCantidadEnStock(nuevoStock);
            
            // guarda la lista completa con el objeto ya modificado
            dataManager.save(productos);

        } catch (NumberFormatException e) {
            throw new Exception("El precio y el stock deben ser números válidos.");
        }
    }

    /**
     * elimina un producto de la lista usando su id.
     * @param id
     * @throws java.lang.Exception
     */
    public void eliminarProducto(String id) throws Exception {
        Producto productoAEliminar = buscarProductoPorId(id);

        if (productoAEliminar == null) {
            throw new Exception("No se encontró el producto que se desea eliminar.");
        }

        productos.remove(productoAEliminar);
        dataManager.save(productos);
    }

    private Producto buscarProductoPorId(String id) {
        for (Producto producto : productos) {
            if (producto.getId().equalsIgnoreCase(id)) {
                return producto;
            }
        }
        return null; // devuelve null si no lo encuentra
    }
}