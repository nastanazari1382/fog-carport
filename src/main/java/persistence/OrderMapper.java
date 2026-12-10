package persistence;

import entities.Customer;
import entities.Order;
import exceptions.DatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderMapper {

    // Saves a new order and returns its id.
    public static int createOrder(Order order, ConnectionPool connectionPool) throws DatabaseException {
        // RETURNING id gives us the id the database created for the new order
        String sql = "INSERT INTO orders (width, length, customer_id) " +
                "VALUES (?, ?, ?) " +
                "RETURNING id";

        // try-with-resources closes the connection, so it always goes back to the pool
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            // The ? are filled in by PreparedStatement, which protects against SQL injection
            ps.setInt(1, order.getWidth());
            ps.setInt(2, order.getLength());
            ps.setInt(3, order.getCustomer().getId());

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

    // Gets one order with its customer. Throws DatabaseException if it does not exist.
    public static Order getOrderById(int id, ConnectionPool connectionPool) throws DatabaseException {
        String sql = "SELECT orders.id, orders.width, orders.length, orders.status, orders.created_at, orders.sales_price, "
                + "orders.customer_id, customer.name, customer.email, customer.phone "
                + "FROM orders "
                + "JOIN customer ON orders.customer_id = customer.id "
                + "WHERE orders.id = ?";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // The customer is created first, because the order needs it
                Customer customer = new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone")
                );

                Order order = new Order(
                        rs.getInt("id"),
                        rs.getInt("width"),
                        rs.getInt("length"),
                        customer,
                        rs.getString("status"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                );

                double salesPrice = rs.getDouble("sales_price");
                if (!rs.wasNull()) {
                    order.setSalesPrice(salesPrice);
                }
                return order;
            }

            throw new DatabaseException("Ordren med id " + id + " findes ikke", null);

        } catch (SQLException e) {
            throw new DatabaseException("Ordren kunne ikke hentes", e);
        }
    }

    // Reads all orders with their customer, newest first, so the seller can see all requests
    public static List<Order> getAllOrders(ConnectionPool connectionPool) throws DatabaseException {
        String sql = "SELECT orders.id, orders.width, orders.length, orders.status, orders.created_at, "
                + "orders.customer_id, customer.name, customer.email, customer.phone "
                + "FROM orders "
                + "JOIN customer ON orders.customer_id = customer.id "
                + "ORDER BY orders.created_at DESC";

        List<Order> orders = new ArrayList<>();

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Customer customer = new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone")
                );

                Order order = new Order(
                        rs.getInt("id"),
                        rs.getInt("width"),
                        rs.getInt("length"),
                        customer,
                        rs.getString("status"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                );

                orders.add(order);
            }

        } catch (SQLException e) {
            throw new DatabaseException("Forespørgslerne kunne ikke hentes", e);
        }

        return orders;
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

    // Saves the sales price the seller has chosen for an order
    public static void updateSalesPrice(int id, double salesPrice, ConnectionPool connectionPool) throws DatabaseException {
        String sql = "UPDATE orders SET sales_price = ? WHERE id = ?";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setDouble(1, salesPrice);
            ps.setInt(2, id);

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected == 0) {
                throw new DatabaseException("Ordren med id " + id + " findes ikke", null);
            }

        } catch (SQLException e) {
            throw new DatabaseException("Salgsprisen kunne ikke gemmes", e);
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

    // Finds an order by its id, but only if the email belongs to the order's customer.
    // Returns null if the id and email do not match.
    public static Order getOrderByIdAndEmail(int id, String email, ConnectionPool connectionPool) throws DatabaseException {
        String sql = "SELECT orders.id, orders.width, orders.length,orders.created_at, orders.status, orders.sales_price, "
                + "orders.customer_id, customer.name, customer.email, customer.phone "
                + "FROM orders "
                + "JOIN customer ON orders.customer_id = customer.id "
                + "WHERE orders.id = ? AND LOWER(customer.email) = LOWER(?)";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setString(2, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // The customer is created first, because the order needs it
                Customer customer = new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone")
                );

                Order order = new Order(
                        rs.getInt("id"),
                        rs.getInt("width"),
                        rs.getInt("length"),
                        customer,
                        rs.getString("status"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                );
                double salesPrice = rs.getDouble("sales_price");
                if (!rs.wasNull()) {
                    order.setSalesPrice(salesPrice);
                }
                return order;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Ordren kunne ikke hentes", e);
        }

        // No order with this id and email: the customer typed something wrong, so we return null
        return null;
    }

    // Gets the orders of one customer, newest first. Returns an empty list if there are none
    public static List<Order> getOrdersByCustomerId(int customerId, ConnectionPool connectionPool) throws DatabaseException {
        String sql = "SELECT orders.id, orders.width, orders.length, orders.status, orders.created_at, orders.sales_price, "
                + "orders.customer_id, customer.name, customer.email, customer.phone "
                + "FROM orders "
                + "JOIN customer ON orders.customer_id = customer.id "
                + "WHERE orders.customer_id = ? "
                + "ORDER BY orders.created_at DESC";

        List<Order> orders = new ArrayList<>();

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Customer customer = new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone")
                );

                Order order = new Order(
                        rs.getInt("id"),
                        rs.getInt("width"),
                        rs.getInt("length"),
                        customer,
                        rs.getString("status"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                );

                double salesPrice = rs.getDouble("sales_price");
                if (!rs.wasNull()) {
                    order.setSalesPrice(salesPrice);
                }

                orders.add(order);
            }

        } catch (SQLException e) {
            throw new DatabaseException("Ordrerne kunne ikke hentes", e);
        }

        return orders;
    }
}
