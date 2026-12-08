package persistence;

import entities.Customer;
import exceptions.DatabaseException;
import services.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerMapper {

    // Saves a new customer without a password and returns the new id
    public static int createCustomer(Customer customer, ConnectionPool connectionPool) throws DatabaseException {
        String sql = "INSERT INTO customer (name, email, phone) VALUES (?, ?, ?) RETURNING id";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, customer.getName());
            ps.setString(2, customer.getEmail());
            ps.setString(3, customer.getPhone());

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }

        } catch (SQLException e) {
            throw new DatabaseException("Kunden kunne ikke gemmes", e);
        }

        throw new DatabaseException("Kunden fik intet id", null);
    }

    // Finds a customer by email. Returns null if no customer has that email
    public static Customer getCustomerByEmail(String email, ConnectionPool connectionPool) throws DatabaseException {
        String sql = "SELECT id, name, email, phone FROM customer WHERE email = ?";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Customer(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"));
            }
            return null;

        } catch (SQLException e) {
            throw new DatabaseException("Kunden kunne ikke hentes", e);
        }
    }

    // Saves a hashed password, but only if the customer does not have one yet.
    // Returns false if the customer already has a password.
    public static boolean setPassword(int customerId, String password, ConnectionPool connectionPool) throws DatabaseException {
        String sql = "UPDATE customer SET password_hash = ? WHERE id = ? AND password_hash IS NULL";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, PasswordUtil.hashPassword(password));
            ps.setInt(2, customerId);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected == 1;

        } catch (SQLException e) {
            throw new DatabaseException("Kodeordet kunne ikke gemmes", e);
        }
    }

    // Checks email and password. Returns the customer, or null if the login is wrong
    public static Customer login(String email, String password, ConnectionPool connectionPool) throws DatabaseException {
        String sql = "SELECT id, name, email, phone, password_hash FROM customer WHERE email = ?";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String hash = rs.getString("password_hash");

                if (hash != null && PasswordUtil.checkPassword(password, hash)) {
                    return new Customer(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("phone"));
                }
            }
            return null;

        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke logge ind", e);
        }
    }
}