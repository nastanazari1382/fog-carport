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

    // Reads one order by its id. Throws DatabaseException if the order does not exist.
    public static Order getOrderById(int id, ConnectionPool connectionPool) throws DatabaseException {
        String sql = "SELECT id, width, length, customer_name, customer_email, customer_phone, status "
                + "FROM orders WHERE id = ?";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                return new Order(
                        rs.getInt("id"),
                        rs.getInt("width"),
                        rs.getInt("length"),
                        rs.getString("customer_name"),
                        rs.getString("customer_email"),
                        rs.getString("customer_phone"),
                        rs.getString("status")
                );
            }

        } catch (SQLException e) {
            throw new DatabaseException("Ordren kunne ikke hentes", e);
        }

        throw new DatabaseException("Ordren med id " + id + " findes ikke", null);
    }

    // Changes the status of an order, when the seller sends an offer
    public static void updateOrderStatus(int id, String status, ConnectionPool connectionPool) throws DatabaseException {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, id);


            int rowsAffected = ps.executeUpdate();

            if (rowsAffected == 0) {
                throw new DatabaseException("Ordren med id " + id + " findes ikke", null);
            }

        } catch (SQLException e) {
            throw new DatabaseException("Status kunne ikke opdateres", e);
        }
    }

    // Deletes an order by its id
    public static void deleteOrder(int id, ConnectionPool connectionPool) throws DatabaseException {
        String sql = "DELETE FROM orders WHERE id = ?";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected == 0) {
                throw new DatabaseException("Ordren med id " + id + " findes ikke", null);
            }

        } catch (SQLException e) {
            throw new DatabaseException("Ordren kunne ikke slettes", e);
        }
    }

}
