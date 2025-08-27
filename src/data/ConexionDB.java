
package data;

import model.Cliente;
import model.Factura;
import model.DetalleFactura;
import model.Producto;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ConexionDB {

    private static ConexionDB instancia;

    private static final String URL = "jdbc:mysql://localhost:3306/fidecompro_db";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = ""; // por defecto, xampp no tiene contraseña

    private Connection conexion;

    // el constructor es privado para implementar el patrón singleton
    private ConexionDB() {}

    // método público para obtener la única instancia de la clase
    public static synchronized ConexionDB getInstance() {
        if (instancia == null) {
            instancia = new ConexionDB();
        }
        return instancia;
    }

    private Connection conectar() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            conexion = DriverManager.getConnection(URL, USUARIO, CONTRASENA);
        }
        return conexion;
    }

    // --- Método para Usuarios ---
    public boolean verificarCredenciales(String username, String password) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE username = ? AND password = ?";
        try (Connection conn = conectar(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // limpiamos los espacios en blanco antes de enviar la consulta
            pstmt.setString(1, username.trim());
            pstmt.setString(2, password.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // --- Método para Facturas ---
    public void guardarFactura(Factura factura) throws SQLException {
        Connection conn = null;
        String sqlFactura = "INSERT INTO facturas (fecha, total, id_cliente) VALUES (?, ?, ?)";
        String sqlDetalle = "INSERT INTO detalle_factura (numero_factura, id_producto, cantidad, subtotal) VALUES (?, ?, ?, ?)";

        try {
            conn = conectar();
            // iniciamos la transacción para asegurar la integridad de los datos
            conn.setAutoCommit(false);

            try (PreparedStatement pstmtFactura = conn.prepareStatement(sqlFactura, Statement.RETURN_GENERATED_KEYS)) {
                pstmtFactura.setTimestamp(1, new java.sql.Timestamp(factura.getFecha().getTime()));
                pstmtFactura.setDouble(2, factura.getTotal());
                pstmtFactura.setString(3, factura.getCliente().getId());
                pstmtFactura.executeUpdate();

                int numeroFacturaGenerado;
                try (ResultSet generatedKeys = pstmtFactura.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        numeroFacturaGenerado = generatedKeys.getInt(1);
                    } else {
                        throw new SQLException("No se pudo obtener el ID de la factura.");
                    }
                }
                factura.setNumeroFactura(numeroFacturaGenerado);

                try (PreparedStatement pstmtDetalle = conn.prepareStatement(sqlDetalle)) {
                    for (DetalleFactura detalle : factura.getLineasDeDetalle()) {
                        pstmtDetalle.setInt(1, numeroFacturaGenerado);
                        pstmtDetalle.setString(2, detalle.getProducto().getId());
                        pstmtDetalle.setInt(3, detalle.getCantidad());
                        pstmtDetalle.setDouble(4, detalle.getSubtotal());
                        pstmtDetalle.addBatch();
                    }
                    pstmtDetalle.executeBatch();
                }
            }

            // si todo salió bien, confirmamos los cambios en la base de datos
            conn.commit();
            System.out.println("Transacción de factura exitosa.");

        } catch (SQLException e) {
            if (conn != null) {
                System.err.println("Error en la transacción, revirtiendo cambios.");
                conn.rollback(); // si algo falla, revertimos todos los cambios
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true); // devolvemos la conexión a su estado normal
            }
        }
    }

    // --- Métodos para Productos ---
    public List<Producto> obtenerTodosLosProductos() throws SQLException {
        List<Producto> productos = new ArrayList<>();
        String sql = "SELECT * FROM productos";
        try (Connection conn = conectar(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                productos.add(new Producto(
                    rs.getString("id"),
                    rs.getString("descripcion"),
                    rs.getDouble("precio"),
                    rs.getInt("cantidad_stock")
                ));
            }
        }
        System.out.println("[ConexionDB] Productos encontrados en la BD: " + productos.size());
        return productos;
    }
    
    public void insertarProducto(Producto producto) throws SQLException {
        String sql = "INSERT INTO productos (id, descripcion, precio, cantidad_stock) VALUES (?, ?, ?, ?)";
        try (Connection conn = conectar(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, producto.getId());
            pstmt.setString(2, producto.getDescripcion());
            pstmt.setDouble(3, producto.getPrecio());
            pstmt.setInt(4, producto.getCantidadEnStock());
            pstmt.executeUpdate();
        }
    }

    public Producto obtenerProductoPorId(String id) throws SQLException {
        String sql = "SELECT * FROM productos WHERE id = ?";
        try (Connection conn = conectar(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Producto(
                        rs.getString("id"),
                        rs.getString("descripcion"),
                        rs.getDouble("precio"),
                        rs.getInt("cantidad_stock")
                    );
                }
            }
        }
        return null;
    }
    
    public void actualizarProducto(Producto producto) throws SQLException {
        String sql = "UPDATE productos SET descripcion = ?, precio = ?, cantidad_stock = ? WHERE id = ?";
        try (Connection conn = conectar(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, producto.getDescripcion());
            pstmt.setDouble(2, producto.getPrecio());
            pstmt.setInt(3, producto.getCantidadEnStock());
            pstmt.setString(4, producto.getId());
            pstmt.executeUpdate();
        }
    }

    public void eliminarProducto(String id) throws SQLException {
        String sql = "DELETE FROM productos WHERE id = ?";
        try (Connection conn = conectar(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        }
    }
    
    public void actualizarStockProducto(String id, int nuevoStock) throws SQLException {
        String sql = "UPDATE productos SET cantidad_stock = ? WHERE id = ?";
        try (Connection conn = conectar(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, nuevoStock);
            pstmt.setString(2, id);
            pstmt.executeUpdate();
        }
    }

    // --- Métodos para Clientes ---
    public List<Cliente> obtenerTodosLosClientes() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT * FROM clientes";
        try (Connection conn = conectar(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                clientes.add(new Cliente(
                    rs.getString("id"),
                    rs.getString("nombre_completo"),
                    rs.getString("telefono"),
                    rs.getString("direccion")
                ));
            }
        }
        return clientes;
    }
    
    public void insertarCliente(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO clientes (id, nombre_completo, telefono, direccion) VALUES (?, ?, ?, ?)";
        try (Connection conn = conectar(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cliente.getId());
            pstmt.setString(2, cliente.getNombreCompleto());
            pstmt.setString(3, cliente.getTelefono());
            pstmt.setString(4, cliente.getDireccion());
            pstmt.executeUpdate();
        }
    }
    
    public Cliente obtenerClientePorId(String id) throws SQLException {
        String sql = "SELECT * FROM clientes WHERE id = ?";
        try (Connection conn = conectar(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                        rs.getString("id"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("direccion")
                    );
                }
            }
        }
        return null;
    }
    
    public void actualizarCliente(Cliente cliente) throws SQLException {
        String sql = "UPDATE clientes SET nombre_completo = ?, telefono = ?, direccion = ? WHERE id = ?";
        try (Connection conn = conectar(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cliente.getNombreCompleto());
            pstmt.setString(2, cliente.getTelefono());
            pstmt.setString(3, cliente.getDireccion());
            pstmt.setString(4, cliente.getId());
            pstmt.executeUpdate();
        }
    }

    public void eliminarCliente(String id) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id = ?";
        try (Connection conn = conectar(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        }
    }
}
