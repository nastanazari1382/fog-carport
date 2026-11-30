package persistence;

import entities.Order;
import exceptions.DatabaseException;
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

    // Creates an order, reads it again by id and checks that all fields match
    @Test
    void getOrderByIdReturnsOrder() throws Exception {
        // Arrange
        int id = OrderMapper.createOrder(new Order(420, 600, "Dorte Lund", "dorte@mail.dk", "22334455"), connectionPool);

        // Act
        Order order = OrderMapper.getOrderById(id, connectionPool);

        // Assert
        assertEquals(id, order.getId());
        assertEquals(420, order.getWidth());
        assertEquals(600, order.getLength());
        assertEquals("Dorte Lund", order.getCustomerName());
        assertEquals("dorte@mail.dk", order.getCustomerEmail());
        assertEquals("22334455", order.getCustomerPhone());
        assertEquals("forespoergsel", order.getStatus());
    }

    // An id that does not exist should give a DatabaseException
    @Test
    void getOrderByIdThrowsWhenNotFound() {
        assertThrows(DatabaseException.class, () -> OrderMapper.getOrderById(-1, connectionPool));
    }

    // Changes the status of an order and checks that the new status is saved
    @Test
    void updateOrderStatusChangesStatus() throws Exception {
        // Arrange
        int id = OrderMapper.createOrder(new Order(300, 480, "Emil Berg", "emil@mail.dk", "33445566"), connectionPool);

        // Act
        OrderMapper.updateOrderStatus(id, "tilbud_sendt", connectionPool);

        // Assert
        Order order = OrderMapper.getOrderById(id, connectionPool);
        assertEquals("tilbud_sendt", order.getStatus());
    }

    // Deletes an order and checks that it can no longer be found
    @Test
    void deleteOrderRemovesOrder() throws Exception {
        // Arrange
        int id = OrderMapper.createOrder(new Order(360, 540, "Freja Holm", "freja@mail.dk", "44556677"), connectionPool);

        // Act
        OrderMapper.deleteOrder(id, connectionPool);

        // Assert
        assertThrows(DatabaseException.class, () -> OrderMapper.getOrderById(id, connectionPool));
    }
}