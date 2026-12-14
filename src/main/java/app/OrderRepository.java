/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderRepository {

    private final Connection conn;

    public OrderRepository(Connect db) {
        this.conn = db.getConnection();
    }

    public int addOrder(Order order) throws SQLException {
        String sql = "INSERT INTO Orders (UserId, BouquetName, Quantity, TotalPrice, RecipientName, Phone, Email, DeliveryAddress, Status, OrderDate) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, order.getUserId());
            stmt.setString(2, order.getBouquetName());
            stmt.setInt(3, order.getQuantity());
            stmt.setDouble(4, order.getTotalPrice());
            stmt.setString(5, order.getRecipientName());
            stmt.setString(6, order.getPhone());
            stmt.setString(7, order.getEmail());
            stmt.setString(8, order.getDeliveryAddress());
            stmt.setString(9, order.getStatus());
            stmt.setString(10, order.getOrderDate());
            return stmt.executeUpdate();
        }
    }

    public List<Order> getOrdersByUser(int userId) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT OrderId, UserId, BouquetName, Quantity, TotalPrice, RecipientName, Phone, Email, DeliveryAddress, Status, OrderDate "
                + "FROM Orders WHERE UserId = ? ORDER BY OrderId DESC";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    orders.add(new Order(
                            rs.getInt("OrderId"),
                            rs.getInt("UserId"),
                            rs.getString("BouquetName"),
                            rs.getInt("Quantity"),
                            rs.getDouble("TotalPrice"),
                            rs.getString("RecipientName"),
                            rs.getString("Phone"),
                            rs.getString("Email"),
                            rs.getString("DeliveryAddress"),
                            rs.getString("Status"),
                            rs.getString("OrderDate")
                    ));
                }
            }
        }
        return orders;
    }

    public int updateOrderStatus(int orderId, String newStatus) throws SQLException {
        String sql = "UPDATE Orders SET Status = ? WHERE OrderId = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, orderId);
            return stmt.executeUpdate();
        }
    }
}
