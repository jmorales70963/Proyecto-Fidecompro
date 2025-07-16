
package model;

public class Producto extends BaseModel {
    private String descripcion;
    private double precio;
    private int cantidadEnStock;

    public Producto(String idProducto, String descripcion, double precio, int cantidadEnStock) {
        super(idProducto);
        this.descripcion = descripcion;
        this.precio = precio;
        this.cantidadEnStock = cantidadEnStock;
    }

    // getters y setters
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
    public int getCantidadEnStock() { return cantidadEnStock; }
    public void setCantidadEnStock(int cantidadEnStock) { this.cantidadEnStock = cantidadEnStock; }
    
    @Override
    public String getDisplayText() {
        return "Producto: " + descripcion + " - Stock: " + cantidadEnStock;
    }
}
