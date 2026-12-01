package persistence;

import entities.Customer;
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

    // The customer that all orders in the tests belong to
    private Customer customer;

    // Runs once before all tests: creates a connection pool to the test schema
    @BeforeAll
    static void setUpClass() {
        connectionPool = ConnectionPool.getInstance(USER, PASSWORD, URL, DB);
    }

    // Runs before each test: empties the tables and inserts one known customer,
    // so every test starts with the same data
    @BeforeEach
    void setUp() {
        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {

            // Orders are deleted first, because they point to a customer
            stmt.execute("DELETE FROM orders");
            stmt.execute("DELETE FROM customer");

            ResultSet rs = stmt.executeQuery("INSERT INTO customer (name, email, phone) "
                    + "VALUES ('Anna Jensen', 'anna@mail.dk', '12345678') "
                    + "RETURNING id");

            rs.next();
            customer = new Customer(rs.getInt("id"), "Anna Jensen", "anna@mail.dk", "12345678");

        } catch (SQLException e) {
            fail("Could not prepare the test database: " + e.getMessage());
        }
    }

    // Creates a new order and checks that it is saved with the customer and the status 'forespoergsel'
    @Test
    void createOrderSavesOrder() throws Exception {
        // Arrange
        Order order = new Order(390, 510, customer);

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
            assertEquals(customer.getId(), rs.getInt("customer_id"));
            assertEquals("forespoergsel", rs.getString("status"));
        }
    }

    // A customer that is not saved in the database should give a DatabaseException (foreign key)
    @Test
    void createOrderThrowsWhenCustomerDoesNotExist() {
        // Arrange
        Customer unknownCustomer = new Customer(-1, "Bo Hansen", "bo@mail.dk", "87654321");
        Order order = new Order(390, 510, unknownCustomer);

        // Act + Assert
        assertThrows(DatabaseException.class, () -> OrderMapper.createOrder(order, connectionPool));
    }

    // Creates an order, reads it again by id and checks that the order and its customer match
    @Test
    void getOrderByIdReturnsOrderWithCustomer() throws Exception {
        // Arrange
        int id = OrderMapper.createOrder(new Order(420, 600, customer), connectionPool);

        // Act
        Order order = OrderMapper.getOrderById(id, connectionPool);

        // Assert
        assertEquals(id, order.getId());
        assertEquals(420, order.getWidth());
        assertEquals(600, order.getLength());
        assertEquals("forespoergsel", order.getStatus());
        assertEquals(customer.getId(), order.getCustomer().getId());
        assertEquals("Anna Jensen", order.getCustomer().getName());
        assertEquals("anna@mail.dk", order.getCustomer().getEmail());
        assertEquals("12345678", order.getCustomer().getPhone());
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
        int id = OrderMapper.createOrder(new Order(300, 480, customer), connectionPool);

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
        int id = OrderMapper.createOrder(new Order(360, 540, customer), connectionPool);

        // Act
        OrderMapper.deleteOrder(id, connectionPool);

        // Assert
        assertThrows(DatabaseException.class, () -> OrderMapper.getOrderById(id, connectionPool));
    }
}