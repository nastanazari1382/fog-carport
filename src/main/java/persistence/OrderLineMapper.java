package persistence;

import entities.MaterialVariant;
import entities.OrderLine;
import exceptions.DatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderLineMapper {

    // Saves all lines in the bill of materials on one order.
    public static void createOrderLines(int orderId, List<OrderLine> orderLines, ConnectionPool connectionPool)
            throws DatabaseException {
        String sql = "INSERT INTO order_line (order_id, variant_id, quantity, description, unit_price) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            for (OrderLine orderLine : orderLines) {
                ps.setInt(1, orderId);
                ps.setInt(2, orderLine.getVariant().getId());
                ps.setInt(3, orderLine.getQuantity());
                ps.setString(4, orderLine.getDescription());
                ps.setDouble(5, orderLine.getUnitPrice());
                ps.executeUpdate();
            }

        } catch (SQLException e) {
            throw new DatabaseException("Styklisten kunne ikke gemmes", e);
        }
    }

    // Gets the bill of materials for one order, with the material's name, unit, type and length.
    // The price is the one saved on the order line, not today's price in material_variant.
    public static List<OrderLine> getOrderLines(int orderId, ConnectionPool connectionPool)
            throws DatabaseException {
        String sql = "SELECT material_variant.id, material.name, material.unit, material.type, "
                + "material_variant.length, material_variant.item_number, material_variant.price, "
                + "order_line.quantity, order_line.description, order_line.unit_price "
                + "FROM order_line "
                + "JOIN material_variant ON order_line.variant_id = material_variant.id "
                + "JOIN material ON material_variant.material_id = material.id "
                + "WHERE order_line.order_id = ? "
                + "ORDER BY order_line.id";

        List<OrderLine> orderLines = new ArrayList<>();

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                MaterialVariant variant = new MaterialVariant(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("unit"),
                        rs.getString("type"),
                        rs.getObject("length", Integer.class),
                        rs.getString("item_number"),
                        rs.getDouble("price")
                );
                orderLines.add(new OrderLine(
                        variant,
                        rs.getInt("quantity"),
                        rs.getString("description"),
                        rs.getDouble("unit_price")
                ));
            }

        } catch (SQLException e) {
            throw new DatabaseException("Styklisten kunne ikke hentes", e);
        }

        return orderLines;
    }
}
