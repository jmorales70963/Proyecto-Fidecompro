
package model;

import java.io.Serializable;

public final class DetalleFactura implements Serializable {

    private final Producto producto;
    private final int cantidad;
    private final double subtotal;

    public DetalleFactura(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.subtotal = calcularSubtotal();
    }

    // este método calcula el subtotal de la línea
    public double calcularSubtotal() {
        return this.producto.getPrecio() * this.cantidad;
    }

    // getters
    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getSubtotal() {
        return subtotal;
    }
}
