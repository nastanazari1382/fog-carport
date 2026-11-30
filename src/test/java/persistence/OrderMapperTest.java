package persistence;

import entities.Order;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;

// Integration test of OrderMapper against the test schema in the carport database
class OrderMapperTest {

    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";
    private static final String URL = "jdbc:postgresql://localhost:5432/%s?currentSchema=test";
    private static final String DB = "carport";

    private static ConnectionPool connectionPool;

    // Runs once before all tests: creates a connection pool to the test schema
    @BeforeAll
    static void setUpClass() {
        connectionPool = ConnectionPool.getInstance(USER, PASSWORD, URL, DB);
    }

    // Runs before each test: empties the table and inserts two known orders,
// so every test starts with the same data
    @BeforeEach
    void setUp() {
        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {

            stmt.execute("DELETE FROM orders");

            stmt.execute("INSERT INTO orders (width, length, customer_name, customer_email, customer_phone) VALUES "
                    + "(300, 480, 'Anna Jensen', 'anna@mail.dk', '12345678'), "
                    + "(600, 780, 'Bo Hansen', 'bo@mail.dk', '87654321')");

        } catch (SQLException e) {
            fail("Could not prepare the test database: " + e.getMessage());
        }
    }


    // Creates a new order and checks that it is saved with an id and the status 'forespoergsel'
    @Test
    void createOrderSavesOrder() throws Exception {
        // Arrange
        Order order = new Order(390, 510, "Carl Nielsen", "carl@mail.dk", "11223344");

        // Act
        int id = OrderMapper.createOrder(order, connectionPool);

        // Assert: read the row directly from the database
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM orders WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            assertTrue(rs.next());
            assertEquals(390, rs.getInt("width"));
            assertEquals(510, rs.getInt("length"));
            assertEquals("Carl Nielsen", rs.getString("customer_name"));
            assertEquals("forespoergsel", rs.getString("status"));
        }
    }

}