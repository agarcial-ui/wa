package datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import modelo.Pedido;

public class PedidoDAO {
    private Connection conexion;

    public PedidoDAO() {
        this.conexion = ConexionSQL.conectar();
    }

    public void insertarPedido(Pedido pedido) {
        String sql = "INSERT INTO pedidos (mesa, tipo_pedido, estado, total) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setInt(1, pedido.getMesa());
            pstmt.setString(2, pedido.getTipoPedido());
            pstmt.setString(3, pedido.getEstado());
            pstmt.setDouble(4, pedido.getTotal());
            pstmt.executeUpdate();
            System.out.println("[DAO] Pedido guardado en la base de datos.");
        } catch (SQLException e) {
            System.out.println("[DAO ERROR] " + e.getMessage());
        }
    }

    public void actualizarEstado(int idPedido, String nuevoEstado) {
        String sql = "UPDATE pedidos SET estado = ? WHERE id = ?";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, nuevoEstado);
            pstmt.setInt(2, idPedido);
            pstmt.executeUpdate();
            System.out.println("[DAO] Estado actualizado en BD.");
        } catch (SQLException e) {
            System.out.println("[DAO ERROR] " + e.getMessage());
        }
    }
}