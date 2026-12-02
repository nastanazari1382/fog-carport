package persistence;

import entities.Seller;
import exceptions.DatabaseException;
import services.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SellerMapper {

    // Finds the seller by email and checks the password.
    // Returns the seller if the login is correct, or null if the email or password is wrong.
    public static Seller login(String email, String password, ConnectionPool connectionPool) throws DatabaseException {
        String sql = "SELECT id, email, password_hash FROM seller WHERE email = ?";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next() && PasswordUtil.checkPassword(password, rs.getString("password_hash"))) {
                return new Seller(rs.getInt("id"), rs.getString("email"));
            }
            return null;

        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke logge ind", e);
        }
    }
}