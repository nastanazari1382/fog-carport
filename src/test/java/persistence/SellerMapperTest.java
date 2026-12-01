package persistence;

import entities.Seller;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import services.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

// Integration test of SellerMapper against the test schema in the carport database
class SellerMapperTest {

    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";
    private static final String URL = "jdbc:postgresql://localhost:5432/%s?currentSchema=test";
    private static final String DB = "carport";

    private static ConnectionPool connectionPool;

    @BeforeAll
    static void setUpClass() {
        connectionPool = ConnectionPool.getInstance(USER, PASSWORD, URL, DB);
    }

    // Starts every test with one seller with the password "fog123"
    @BeforeEach
    void setUp() throws Exception {
        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {
            // Orders first, because they can point to a seller
            stmt.execute("DELETE FROM orders");
            stmt.execute("DELETE FROM seller");
        }

        String sql = "INSERT INTO seller (email, password_hash) VALUES (?, ?)";
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "saelger@fog.dk");
            ps.setString(2, PasswordUtil.hashPassword("fog123"));
            ps.executeUpdate();
        }
    }

    @Test
    void loginWithCorrectPassword() throws Exception {
        Seller seller = SellerMapper.login("saelger@fog.dk", "fog123", connectionPool);

        assertNotNull(seller);
        assertEquals("saelger@fog.dk", seller.getEmail());
    }

    @Test
    void loginWithWrongPassword() throws Exception {
        Seller seller = SellerMapper.login("saelger@fog.dk", "forkert", connectionPool);

        assertNull(seller);
    }

    @Test
    void loginWithUnknownEmail() throws Exception {
        Seller seller = SellerMapper.login("ukendt@fog.dk", "fog123", connectionPool);

        assertNull(seller);
    }
}