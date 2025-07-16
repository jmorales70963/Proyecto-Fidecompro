
package model;

public class Cliente extends BaseModel {
    private String nombreCompleto;
    private String telefono;
    private String direccion;

    public Cliente(String idCliente, String nombreCompleto, String telefono, String direccion) {
        super(idCliente); // llama al constructor de la clase padre
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        this.direccion = direccion;
    }

    // getters y setters
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    @Override
    public String getDisplayText() {
        return "Cliente: " + nombreCompleto + " (ID: " + id + ")";
    }
}
