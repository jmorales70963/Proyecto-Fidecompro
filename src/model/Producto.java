
package model;

public class Producto extends BaseModel {

    private String descripcion;
    private double precio;
    private int cantidadEnStock;

    public Producto(String id, String descripcion, double precio, int cantidadEnStock) {
        // llamamos al constructor de la clase padre (basemodel)
        super(id);
        this.descripcion = descripcion;
        this.precio = precio;
        this.cantidadEnStock = cantidadEnStock;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getCantidadEnStock() {
        return cantidadEnStock;
    }

    public void setCantidadEnStock(int cantidadEnStock) {
        this.cantidadEnStock = cantidadEnStock;
    }

    @Override
    public String getDisplayText() {
        return "Producto: " + descripcion + " - Stock: " + cantidadEnStock;
    }
}
