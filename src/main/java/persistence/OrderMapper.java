package persistence;

import entities.Order;
import exceptions.DatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class OrderMapper {

    // Saves a new order and returns its id.
    public static int createOrder(Order order, ConnectionPool connectionPool) throws DatabaseException {
        // RETURNING id gives us the id the database created for the new order
        String sql = "INSERT INTO orders (width, length, customer_name, customer_email, customer_phone) " +
                "VALUES (?, ?, ?, ?, ?) " +
                "RETURNING id";

        // try-with-resources closes the connection, so it always goes back to the pool
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            // The ? are filled in by PreparedStatement, which protects against SQL injection
            ps.setInt(1, order.getWidth());
            ps.setInt(2, order.getLength());
            ps.setString(3, order.getCustomerName());
            ps.setString(4, order.getCustomerEmail());
            ps.setString(5, order.getCustomerPhone());

            // executeQuery (not executeUpdate), because RETURNING sends a row back
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("id");
            }

        } catch (SQLException e) {
            // Keeps the SQLException as the cause, so the real error can still be found
            throw new DatabaseException("Forespørgslen kunne ikke gemmes", e);
        }

        // Only reached if the database did not send an id back
        throw new DatabaseException("Forespørgslen fik intet ordrenummer", null);
    }
}
