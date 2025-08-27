
package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Factura implements Serializable {

    private int numeroFactura;
    private final Date fecha;
    private final Cliente cliente;
    private final List<DetalleFactura> lineasDeDetalle;
    private double total;

    public Factura(Cliente cliente) {
        this.cliente = cliente;
        this.fecha = new Date(); // la fecha se asigna automáticamente al crear la factura
        this.lineasDeDetalle = new ArrayList<>();
        this.total = 0.0;
    }

    // método para agregar productos a la factura
    public void agregarLinea(Producto producto, int cantidad) {
        DetalleFactura nuevaLinea = new DetalleFactura(producto, cantidad);
        this.lineasDeDetalle.add(nuevaLinea);
        this.total = calcularTotal(); // recalcula el total cada vez que se agrega una línea
    }

    // método que suma los subtotales de todas las líneas
    public double calcularTotal() {
        double sumaTotal = 0.0;
        for (DetalleFactura linea : this.lineasDeDetalle) {
            sumaTotal += linea.getSubtotal();
        }
        return sumaTotal;
    }

    // getters y setters
    public int getNumeroFactura() {
        return numeroFactura;
    }

    public void setNumeroFactura(int numeroFactura) {
        this.numeroFactura = numeroFactura;
    }

    public Date getFecha() {
        return fecha;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public List<DetalleFactura> getLineasDeDetalle() {
        return lineasDeDetalle;
    }

    public double getTotal() {
        return total;
    }
}

